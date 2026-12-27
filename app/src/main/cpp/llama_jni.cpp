#include <jni.h>
#include <atomic>
#include <memory>
#include <mutex>
#include <sys/resource.h>
#include <string>
#include <vector>
#include <android/log.h>
#include "llama.h"
#include "ggml-backend.h"

#define LOG_TAG "GgufChatJni"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static llama_model* g_model = nullptr;
// モデルの差し替えは生成の終了を待つ。停止要求だけは別スレッドから受け付ける。
static std::mutex model_mutex;
static std::atomic_bool g_is_generation_cancelled{false};
static bool g_is_backend_initialized = false;

static void llama_log_callback(enum ggml_log_level level, const char* text, void* user_data) {
    (void)level;
    (void)user_data;
    __android_log_print(ANDROID_LOG_INFO, "LlamaCppNative", "%s", text);
}

// モデル固有のチャットテンプレートでユーザー発言を整形する
static std::string apply_chat_template(const std::string& user_text) {
    const char* chat_template = llama_model_chat_template(g_model, nullptr);
    llama_chat_message messages[] = { { "user", user_text.c_str() } };

    std::vector<char> buffer(user_text.size() * 2 + 1024);
    int32_t len = llama_chat_apply_template(chat_template, messages, 1, true, buffer.data(), (int32_t)buffer.size());
    if (len < 0 && chat_template != nullptr) {
        LOGE("Unsupported chat template in model, falling back to chatml");
        chat_template = "chatml";
        len = llama_chat_apply_template(chat_template, messages, 1, true, buffer.data(), (int32_t)buffer.size());
    }
    if (len > (int32_t)buffer.size()) {
        buffer.resize(len + 1);
        len = llama_chat_apply_template(chat_template, messages, 1, true, buffer.data(), (int32_t)buffer.size());
    }
    if (len < 0) {
        LOGE("Failed to apply chat template, using raw text");
        return user_text;
    }
    return std::string(buffer.data(), len);
}

// UTF-8 のバイト長チェック（先頭バイトから文字のバイト数を判定）
static size_t utf8_sequence_length(unsigned char c) {
    if ((c & 0x80) == 0) return 1;
    if ((c & 0xE0) == 0xC0) return 2;
    if ((c & 0xF0) == 0xE0) return 3;
    if ((c & 0xF8) == 0xF0) return 4;
    return 1;
}

// トークンの境界で分割された末尾の文字を次回に持ち越すため、送信できるバイト数を返す
static size_t complete_utf8_prefix_length(const std::string& str) {
    size_t valid_len = 0;
    size_t i = 0;
    while (i < str.length()) {
        unsigned char c = (unsigned char)str[i];
        size_t char_len = utf8_sequence_length(c);

        // 後続バイトが正しいか検証
        if (i + char_len <= str.length()) {
            bool valid = true;
            for (size_t j = 1; j < char_len; ++j) {
                if (((unsigned char)str[i + j] & 0xC0) != 0x80) {
                    valid = false;
                    break;
                }
            }
            if (valid) {
                i += char_len;
                valid_len = i;
            } else {
                // 不正バイトの場合はスキップして前進
                i++;
            }
        } else {
            // 文字の途中でデータが途切れている場合はここで終了
            break;
        }
    }
    return valid_len;
}

extern "C" {

JNIEXPORT void JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_nativeInitializeBackend(
        JNIEnv* env,
        jobject /* this */,
        jstring native_lib_dir) {

    std::lock_guard<std::mutex> lock(model_mutex);
    llama_log_set(llama_log_callback, nullptr);

    if (!g_is_backend_initialized) {
        const char* path_to_backend = env->GetStringUTFChars(native_lib_dir, nullptr);
        LOGI("=== Loading llama.cpp backends from nativeLibDir: %s ===", path_to_backend);

        ggml_backend_load_all_from_path(path_to_backend);
        env->ReleaseStringUTFChars(native_lib_dir, path_to_backend);

        llama_backend_init();
        g_is_backend_initialized = true;
        LOGI("=== llama.cpp backend inited successfully! ===");
    }
}

JNIEXPORT jstring JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_getNativeSystemInfo(
        JNIEnv* env,
        jobject /* this */) {
    std::string sys_info = llama_print_system_info();
    std::string message = "llama.cpp JNI Connected!\nSystem Info: " + sys_info;
    return env->NewStringUTF(message.c_str());
}

JNIEXPORT jboolean JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_nativeLoadModel(
        JNIEnv* env,
        jobject /* this */,
        jstring model_path) {

    std::lock_guard<std::mutex> lock(model_mutex);
    llama_log_set(llama_log_callback, nullptr);

    if (g_model != nullptr) {
        llama_model_free(g_model);
        g_model = nullptr;
    }

    const char* path_chars = env->GetStringUTFChars(model_path, nullptr);
    LOGI("Attempting to load model from path: %s", path_chars);

    llama_model_params params = llama_model_default_params();
    g_model = llama_model_load_from_file(path_chars, params);

    env->ReleaseStringUTFChars(model_path, path_chars);

    if (g_model == nullptr) {
        LOGE("Model Load Failed! g_model is NULL.");
        return JNI_FALSE;
    }

    LOGI("Model Loaded Successfully!");
    return JNI_TRUE;
}

JNIEXPORT void JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_nativeUnloadModel(
        JNIEnv* env,
        jobject /* this */) {

    std::lock_guard<std::mutex> lock(model_mutex);
    if (g_model != nullptr) {
        llama_model_free(g_model);
        g_model = nullptr;
        LOGI("Model Unloaded Successfully!");
    }
}

JNIEXPORT void JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_nativeStopGeneration(
        JNIEnv* env,
        jobject /* this */) {
    g_is_generation_cancelled = true;
    LOGI("Stop generation requested!");
}

JNIEXPORT jlong JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_peakResidentMemoryKiB(JNIEnv*, jobject) {
    struct rusage usage{};
    return getrusage(RUSAGE_SELF, &usage) == 0 ? usage.ru_maxrss : 0;
}

JNIEXPORT void JNICALL
Java_com_kazu_ggufchat_domain_runner_LlamaNativeBridge_nativeGenerate(
        JNIEnv* env,
        jobject /* this */,
        jstring prompt,
        jfloat temperature,
        jfloat top_p,
        jint top_k,
        jint max_output_tokens,
        jint context_size_tokens,
        jint inference_thread_count,
        jobject listener_callback) {

    std::lock_guard<std::mutex> lock(model_mutex);
    auto fail = [env](const char* message) {
        env->ThrowNew(env->FindClass("java/lang/IllegalStateException"), message);
    };

    if (g_model == nullptr) {
        fail("モデルを読み込んでください。");
        return;
    }

    g_is_generation_cancelled = false;

    jclass listener_class = env->GetObjectClass(listener_callback);
    jmethodID on_token = env->GetMethodID(listener_class, "onToken", "(Ljava/lang/String;)V");

    const struct llama_vocab* vocab = llama_model_get_vocab(g_model);
    if (vocab == nullptr) {
        fail("モデルの語彙を取得できませんでした。");
        return;
    }

    llama_context_params ctx_params = llama_context_default_params();
    ctx_params.n_ctx = context_size_tokens;
    ctx_params.n_threads = inference_thread_count;
    ctx_params.n_threads_batch = inference_thread_count;
    std::unique_ptr<llama_context, decltype(&llama_free)> context(
            llama_init_from_model(g_model, ctx_params), llama_free);

    if (!context) {
        fail("推論の準備に失敗しました。コンテキスト長を小さくしてください。");
        return;
    }

    // 各リクエストは独立しており、画面上の過去の発言は含まない。
    const char* prompt_chars = env->GetStringUTFChars(prompt, nullptr);
    std::string user_text = prompt_chars;
    env->ReleaseStringUTFChars(prompt, prompt_chars);

    // GGUF に埋め込まれたモデル固有のチャットテンプレートを適用 (無ければ chatml)
    std::string prompt_str = apply_chat_template(user_text);

    LOGI("=== Starting C++ Text Generation ===");
    LOGI("Prompt: '%s'", prompt_str.c_str());

    int prompt_token_count = -llama_tokenize(vocab, prompt_str.c_str(), prompt_str.length(), NULL, 0, true, true);
    if (prompt_token_count <= 0 || prompt_token_count >= context_size_tokens) {
        fail("入力がコンテキスト長に収まりません。文章を短くするか、設定でコンテキスト長を増やしてください。");
        return;
    }
    std::vector<llama_token> tokens(prompt_token_count);
    llama_tokenize(vocab, prompt_str.c_str(), prompt_str.length(), tokens.data(), tokens.size(), true, true);

    llama_sampler_chain_params sampler_params = llama_sampler_chain_default_params();
    std::unique_ptr<llama_sampler, decltype(&llama_sampler_free)> sampler(
            llama_sampler_chain_init(sampler_params), llama_sampler_free);
    llama_sampler_chain_add(sampler.get(), llama_sampler_init_penalties(llama_vocab_n_tokens(vocab), 64, 1.1f, 0.0f, 0.0f));
    llama_sampler_chain_add(sampler.get(), llama_sampler_init_top_k(top_k));
    llama_sampler_chain_add(sampler.get(), llama_sampler_init_top_p(top_p, 1));
    llama_sampler_chain_add(sampler.get(), llama_sampler_init_temp(temperature));
    llama_sampler_chain_add(sampler.get(), llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    // 入力の最後の位置から、応答の最初のトークンを予測する。
    std::unique_ptr<llama_batch_ext, decltype(&llama_batch_ext_free)> batch(
            llama_batch_ext_init(context.get()), llama_batch_ext_free);
    const auto batch_limit = llama_n_batch(context.get());
    for (size_t i = 0; i < tokens.size(); ++i) {
        if (g_is_generation_cancelled) return;
        int32_t idx = llama_batch_ext_add_token(batch.get(), 0, tokens[i]);
        llama_pos pos = (llama_pos)i;
        llama_batch_ext_set_pos(batch.get(), idx, &pos);
        const bool last = i + 1 == tokens.size();
        llama_batch_ext_set_output_logits(batch.get(), idx, last);
        if (last || (i + 1) % batch_limit == 0) {
            if (llama_process(context.get(), LLAMA_PROCESS_TYPE_DECODE, batch.get()) != 0) {
                fail("入力の処理に失敗しました。");
                return;
            }
            llama_batch_ext_clear(batch.get());
        }
    }

    int current_position = tokens.size();
    int generated_token_count = 0;
    std::string utf8_buffer = "";

    while (current_position < ctx_params.n_ctx && generated_token_count < max_output_tokens) {
        if (g_is_generation_cancelled) break;

        llama_token new_token_id = llama_sampler_sample(sampler.get(), context.get(), -1);

        if (llama_vocab_is_eog(vocab, new_token_id)) break;

        char buffer[256];
        int piece_byte_count = llama_token_to_piece(vocab, new_token_id, buffer, sizeof(buffer), 0, true);
        if (piece_byte_count < 0) {
            std::vector<char> piece(-piece_byte_count);
            piece_byte_count = llama_token_to_piece(vocab, new_token_id, piece.data(), piece.size(), 0, true);
            if (piece_byte_count < 0) {
                fail("トークンを文字列に変換できませんでした。");
                return;
            }
            utf8_buffer.append(piece.data(), piece_byte_count);
        } else {
            utf8_buffer.append(buffer, piece_byte_count);
        }

        // 文字が未完成でもトークン数と初回生成時間を正確に測るため、毎回通知する。
        size_t valid_len = complete_utf8_prefix_length(utf8_buffer);
        jstring text_chunk = env->NewStringUTF(utf8_buffer.substr(0, valid_len).c_str());
        if (!text_chunk) return;
        utf8_buffer.erase(0, valid_len);
        env->CallVoidMethod(listener_callback, on_token, text_chunk);
        env->DeleteLocalRef(text_chunk);
        if (env->ExceptionCheck()) return;

        current_position++;
        generated_token_count++;
        if (current_position >= context_size_tokens || generated_token_count >= max_output_tokens) break;

        llama_batch_ext_clear(batch.get());
        int32_t idx = llama_batch_ext_add_token(batch.get(), 0, new_token_id);
        llama_pos pos = current_position - 1;
        llama_batch_ext_set_pos(batch.get(), idx, &pos);
        llama_batch_ext_set_output_logits(batch.get(), idx, true);
        if (llama_process(context.get(), LLAMA_PROCESS_TYPE_DECODE, batch.get()) != 0) {
            fail("応答の生成に失敗しました。");
            return;
        }
    }
}

}
