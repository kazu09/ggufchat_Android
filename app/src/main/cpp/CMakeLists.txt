cmake_minimum_required(VERSION 3.22.1)
project("ggufchat_native")

set(GGML_NATIVE OFF CACHE BOOL "" FORCE)

# llama.cpp をサブディレクトリとして追加
add_subdirectory(llama.cpp)

# JNIバインディング用の共有ライブラリ (libggufchat_native.so)
add_library(
    ggufchat_native
    SHARED
    llama_jni.cpp
)

target_include_directories(
    ggufchat_native PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp/include
    ${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp/ggml/include
    ${CMAKE_CURRENT_SOURCE_DIR}/llama.cpp/ggml/src
)

target_link_libraries(
    ggufchat_native
    llama
    ggml
    log
)
