"""Direct, opt-in experiment runner that keeps production inference untouched."""

from __future__ import annotations

from contextlib import nullcontext
from pathlib import Path
from threading import RLock
from collections.abc import Callable
from typing import Any


class LocalExperimentRunner:
    """Loads one local model for controlled offline experiments only."""

    def __init__(
        self,
        model_path: Path,
        *,
        src_lang: str = "arb_Arab",
        tgt_lang: str = "ind_Latn",
        device: str = "cpu",
        tokenizer_factory: Callable[..., Any] | None = None,
        model_factory: Callable[..., Any] | None = None,
        torch_module: Any | None = None,
    ):
        self.model_path = model_path.expanduser().resolve()
        self.src_lang = src_lang
        self.tgt_lang = tgt_lang
        self.device = device
        self._tokenizer: Any | None = None
        self._model: Any | None = None
        self._torch: Any | None = torch_module
        self._tokenizer_factory = tokenizer_factory
        self._model_factory = model_factory
        self._lock = RLock()

    @property
    def is_loaded(self) -> bool:
        return self._tokenizer is not None and self._model is not None and self._torch is not None

    def load(self) -> None:
        if not self.model_path.is_dir():
            raise FileNotFoundError(f"Local model directory was not found: {self.model_path}")
        with self._lock:
            if self.is_loaded:
                return
            if self._tokenizer_factory is None or self._model_factory is None or self._torch is None:
                import torch
                from transformers import AutoModelForSeq2SeqLM, AutoTokenizer

                torch_module = self._torch or torch
                tokenizer_factory = self._tokenizer_factory or AutoTokenizer.from_pretrained
                model_factory = self._model_factory or AutoModelForSeq2SeqLM.from_pretrained
            else:
                torch_module = self._torch
                tokenizer_factory = self._tokenizer_factory
                model_factory = self._model_factory

            tokenizer = tokenizer_factory(str(self.model_path), src_lang=self.src_lang, local_files_only=True)
            model = model_factory(str(self.model_path), local_files_only=True)
            model.to(self.device)
            model.eval()
            self._torch, self._tokenizer, self._model = torch_module, tokenizer, model

    def translate(self, text: str, *, num_beams: int, max_new_tokens: int) -> str:
        self.load()
        assert self._torch is not None and self._tokenizer is not None and self._model is not None
        with self._lock:
            encoded = {
                key: value.to(self.device) if hasattr(value, "to") else value
                for key, value in self._tokenizer(text, return_tensors="pt").items()
            }
            target_token_id = self._tokenizer.convert_tokens_to_ids(self.tgt_lang)
            if not isinstance(target_token_id, int) or target_token_id == getattr(self._tokenizer, "unk_token_id", None):
                raise ValueError(f"Target language token is unavailable: {self.tgt_lang}")
            inference_mode = getattr(self._torch, "inference_mode", None)
            context = inference_mode() if inference_mode is not None else nullcontext()
            with context:
                generated = self._model.generate(
                    **encoded,
                    forced_bos_token_id=target_token_id,
                    max_new_tokens=max_new_tokens,
                    num_beams=num_beams,
                    do_sample=False,
                )
            decoded = self._tokenizer.batch_decode(generated, skip_special_tokens=True)
            if not decoded or not isinstance(decoded[0], str):
                raise ValueError("Model returned no translation text.")
            return decoded[0]
