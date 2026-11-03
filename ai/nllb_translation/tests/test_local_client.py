from contextlib import nullcontext

import pytest

from config import Settings
from exceptions import LocalModelInferenceFailed, LocalModelLoadFailed, LocalModelNotFound
from local_client import LocalNLLBTranslationClient


class FakeTensor:
    def __init__(self) -> None:
        self.devices = []

    def to(self, device: str):
        self.devices.append(device)
        return self


class FakeTorch:
    def __init__(self) -> None:
        self.thread_counts = []
        self.inference_mode_calls = 0

    def set_num_threads(self, value: int) -> None:
        self.thread_counts.append(value)

    def inference_mode(self):
        self.inference_mode_calls += 1
        return nullcontext()


class FakeTokenizer:
    unk_token_id = -1

    def __init__(self) -> None:
        self.source_texts = []
        self.decode_calls = []

    def __call__(self, text: str, return_tensors: str):
        self.source_texts.append((text, return_tensors))
        return {"input_ids": FakeTensor()}

    def convert_tokens_to_ids(self, language: str) -> int:
        return {"ind_Latn": 271}.get(language, self.unk_token_id)

    def batch_decode(self, generated, skip_special_tokens: bool):
        self.decode_calls.append((generated, skip_special_tokens))
        return ["buku"]


class FakeModel:
    def __init__(self) -> None:
        self.devices = []
        self.eval_calls = 0
        self.generations = []

    def to(self, device: str):
        self.devices.append(device)
        return self

    def eval(self) -> None:
        self.eval_calls += 1

    def generate(self, **kwargs):
        self.generations.append(kwargs)
        return [[1, 2, 3]]


def _settings(tmp_path, **overrides) -> Settings:
    values = {
        "nllb_backend": "local",
        "nllb_model_path": str(tmp_path),
        "nllb_cpu_threads": 2,
        "nllb_max_new_tokens": 24,
    }
    values.update(overrides)
    return Settings(**values)


def test_local_model_loads_once_and_forces_indonesian_token(tmp_path) -> None:
    tokenizer, model, torch = FakeTokenizer(), FakeModel(), FakeTorch()
    tokenizer_calls, model_calls = [], []
    client = LocalNLLBTranslationClient(
        _settings(tmp_path),
        tokenizer_factory=lambda *args, **kwargs: tokenizer_calls.append((args, kwargs)) or tokenizer,
        model_factory=lambda *args, **kwargs: model_calls.append((args, kwargs)) or model,
        torch_module=torch,
    )

    client.initialize()
    client.initialize()
    assert len(tokenizer_calls) == len(model_calls) == 1
    assert tokenizer_calls[0][1] == {"src_lang": "arb_Arab", "local_files_only": True}
    assert model.devices == ["cpu"]
    assert model.eval_calls == 1
    assert torch.thread_counts == [2]

    assert client.translate("كِتَابٌ", "arb_Arab", "ind_Latn") == "buku"
    assert client.translate("قلم", "arb_Arab", "ind_Latn") == "buku"
    assert len(model.generations) == 2
    assert model.generations[0]["forced_bos_token_id"] == 271
    assert model.generations[0]["max_new_tokens"] == 24
    assert model.generations[0]["do_sample"] is False
    assert torch.inference_mode_calls == 2


def test_local_client_reports_missing_model_without_loading_dependencies(tmp_path) -> None:
    missing_path = tmp_path / "does-not-exist"
    client = LocalNLLBTranslationClient(
        _settings(missing_path),
        tokenizer_factory=lambda **_kwargs: pytest.fail("tokenizer must not load"),
        model_factory=lambda **_kwargs: pytest.fail("model must not load"),
        torch_module=FakeTorch(),
    )
    with pytest.raises(LocalModelNotFound):
        client.initialize()
    with pytest.raises(LocalModelNotFound):
        client.readiness()


def test_local_client_maps_load_and_inference_errors(tmp_path) -> None:
    load_failure = LocalNLLBTranslationClient(
        _settings(tmp_path),
        tokenizer_factory=lambda *_args, **_kwargs: (_ for _ in ()).throw(RuntimeError("broken files")),
        model_factory=lambda *_args, **_kwargs: FakeModel(),
        torch_module=FakeTorch(),
    )
    with pytest.raises(LocalModelLoadFailed):
        load_failure.initialize()

    class BrokenModel(FakeModel):
        def generate(self, **kwargs):
            raise RuntimeError("generation failed")

    inference_failure = LocalNLLBTranslationClient(
        _settings(tmp_path),
        tokenizer_factory=lambda *_args, **_kwargs: FakeTokenizer(),
        model_factory=lambda *_args, **_kwargs: BrokenModel(),
        torch_module=FakeTorch(),
    )
    with pytest.raises(LocalModelInferenceFailed):
        inference_failure.translate("كتاب", "arb_Arab", "ind_Latn")
