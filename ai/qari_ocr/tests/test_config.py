from config import MODULE_DIR, get_settings


def test_configuration_loads_environment_override(monkeypatch) -> None:
    monkeypatch.setenv("QARI_GPU_LAYERS", "12")
    get_settings.cache_clear()
    settings = get_settings()
    assert settings.qari_gpu_layers == 12
    assert settings.model_path() == MODULE_DIR / "models/Qwen3-VL-4B-Instruct.Q4_K_M.gguf"
    get_settings.cache_clear()
