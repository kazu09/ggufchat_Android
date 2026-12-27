package com.kazu.ggufchat.domain.model

/**
 * テキスト生成の設定。トークン数と表示文字数は一致しない。
 *
 * @property temperature 候補の確率分布を調整する温度。低いほど高確率の候補に偏る。
 * @property topP 候補を確率の高い順に残すときの累積確率のしきい値。
 * @property topK 確率の高い順に残すトークン候補の数。
 * @property maxOutputTokens 1 回の応答で生成するトークン数の上限。
 * @property contextSizeTokens 入力と出力を合わせたトークン数の設定値。テンプレートも入力に含む。
 * @property inferenceThreadCount CPU 推論用のスレッド数の設定値。入力処理と生成の両方に適用する。
 */
data class InferenceParams(
    val temperature: Float = 0.7f,
    val topP: Float = 0.9f,
    val topK: Int = 40,
    val maxOutputTokens: Int = 512,
    val contextSizeTokens: Int = 2048,
    val inferenceThreadCount: Int = 4
)
