# ggfuchat_Android

ggufchat is an Android app that runs GGUF language models on your device using [llama.cpp](https://github.com/ggml-org/llama.cpp).

## Third-party models and licenses

This repository does not include model weights. To try a model, find its provider repository (`hfRepo`) and expected file name (`fileName`) in the [model catalog](app/src/main/java/com/kazu/ggufchat/domain/model/ModelInfo.kt). Review the license and terms for that specific model, then obtain the GGUF file separately.

For a local build, place the GGUF file in `app/src/main/assets/` using the exact file name listed in the catalog.

## Dependencies

[llama.cpp](https://github.com/ggml-org/llama.cpp) is included as a Git submodule under its own [MIT license](https://github.com/ggml-org/llama.cpp/blob/master/LICENSE).

## License

The original source code of this project is available under the [MIT License](LICENSE). Third-party dependencies and model weights remain subject to their respective licenses.
