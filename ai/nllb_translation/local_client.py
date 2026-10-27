"""Persistent, local CPU-capable NLLB-200 inference adapter.

This module deliberately imports PyTorch and Transformers only while initialising the
local backend. Importing the FastAPI application therefore never downloads or loads a
model.
"""

from __future__ import annotations

from collections.abc import Callable
from contextlib import nullcontext
from pathlib import Path
from threading import RLock
from typing import Any

from config import Settings
from exceptions import (
    InvalidProviderResponse,
    LocalModelInferenceFailed,
    LocalModelLoadFailed,
    LocalModelNotFound,
    TranslationServiceError,
)


class LocalNLLBTranslationClient:
    """Load one tokenizer/model pair and serialize CPU generation requests safely."""

    backend_name = "local"

    def __init__(
        self,
        settings: Settings,
        *,
        tokenizer_factory: Callable[..., Any] | None = None,
        model_factory: Callable[..., Any] | None = None,
        torch_module: Any | None = None,
    ) -> None:
        self._settings = settings
        self._tokenizer_factory = tokenizer_factory
        self._model_factory = model_factory
        self._torch = torch_module
        self._tokenizer: Any | None = None
        self._model: Any | None = None
        self._load_error: TranslationServiceError | None = None
        self._lifecycle_lock = RLock()
        self._inference_lock = RLock()

    @property
    def is_loaded(self) -> bool:
        return self._tokenizer is not None and self._model is not None and self._load_error is None

    def _load_dependencies(self) -> tuple[Any, Callable[..., Any], Callable[..., Any]]:
        if self._torch is not None and self._tokenizer_factory is not None and self._model_factory is not None:
            return self._torch, self._tokenizer_factory, self._model_factory
        try:
            import torch
            from transformers import AutoModelForSeq2SeqLM, AutoTokenizer
        except ImportError as error:
            raise LocalModelLoadFailed("PyTorch and Transformers must be installed for local inference.") from error
        return (
            self._torch or torch,
            self._tokenizer_factory or AutoTokenizer.from_pretrained,
            self._model_factory or AutoModelForSeq2SeqLM.from_pretrained,
        )

    def _model_path(self) -> Path:
        path = self._settings.resolved_model_path
        if not path.is_dir():
            raise LocalModelNotFound(
                f"Local model directory does not exist: {path}. Run scripts/download_model.py explicitly first."
            )
        return path

    def initialize(self) -> None:
        """Load model artifacts once, from the configured local directory only."""
        with self._lifecycle_lock:
            if self.is_loaded:
                return
            if self._load_error is not None:
                raise self._load_error
            try:
                model_path = self._model_path()
                torch_module, tokenizer_factory, model_factory = self._load_dependencies()
                if self._settings.nllb_cpu_threads:
                    torch_module.set_num_threads(self._settings.nllb_cpu_threads)
                tokenizer = tokenizer_factory(
                    str(model_path),
                    src_lang=self._settings.nllb_src_lang,
                    local_files_only=True,
                )
                model = model_factory(str(model_path), local_files_only=True)
                model.to(self._settings.nllb_device)
                model.eval()
                self._torch = torch_module
                self._tokenizer = tokenizer
                self._model = model
            except TranslationServiceError as error:
                self._load_error = error
                raise
            except Exception as error:
                self._load_error = LocalModelLoadFailed(str(error))
                raise self._load_error from error

    def readiness(self) -> dict[str, str | bool | None]:
        if self._load_error is not None:
            raise self._load_error
        if not self.is_loaded:
            raise LocalModelLoadFailed("Local model initialisation has not completed.")
        return {
            "status": "ready",
            "provider_status": "local",
            "provider": "local",
            "backend": self.backend_name,
            "model": self._settings.nllb_model_id,
            "endpoint_configured": False,
            "model_loaded": True,
            "device": self._settings.nllb_device,
        }

    def _target_token_id(self) -> int:
        assert self._tokenizer is not None
        target_token_id = self._tokenizer.convert_tokens_to_ids(self._settings.nllb_tgt_lang)
        unknown_token_id = getattr(self._tokenizer, "unk_token_id", None)
        if not isinstance(target_token_id, int) or target_token_id == unknown_token_id:
            raise LocalModelLoadFailed("The configured NLLB target language token is not available.")
        return target_token_id

    def _move_to_device(self, encoded: dict[str, Any]) -> dict[str, Any]:
        return {
            name: value.to(self._settings.nllb_device) if hasattr(value, "to") else value
            for name, value in encoded.items()
        }

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> str:
        if src_lang != self._settings.nllb_src_lang or tgt_lang != self._settings.nllb_tgt_lang:
            raise LocalModelInferenceFailed("Requested language direction differs from local model configuration.")
        self.initialize()
        assert self._model is not None and self._tokenizer is not None and self._torch is not None

        with self._inference_lock:
            try:
                encoded = self._move_to_device(self._tokenizer(text, return_tensors="pt"))
                inference_mode = getattr(self._torch, "inference_mode", None)
                context = inference_mode() if inference_mode is not None else nullcontext()
                with context:
                    generated = self._model.generate(
                        **encoded,
                        forced_bos_token_id=self._target_token_id(),
                        max_new_tokens=self._settings.nllb_max_new_tokens,
                        num_beams=1,
                        do_sample=False,
                    )
                decoded = self._tokenizer.batch_decode(generated, skip_special_tokens=True)
                translated_text = decoded[0] if decoded else ""
                if not isinstance(translated_text, str) or not translated_text.strip():
                    raise InvalidProviderResponse("Local model returned an empty translation.")
                return translated_text
            except TranslationServiceError:
                raise
            except Exception as error:
                raise LocalModelInferenceFailed(str(error)) from error

    def shutdown(self) -> None:
        """Release references when the FastAPI process shuts down."""
        with self._lifecycle_lock:
            self._model = None
            self._tokenizer = None
