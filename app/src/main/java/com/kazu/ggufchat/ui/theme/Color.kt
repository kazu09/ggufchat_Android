package com.kazu.ggufchat.ui.theme

import androidx.compose.ui.graphics.Color

// メインブランドカラー (アクセント・プライマリ・主軸ボタン)
val BrandBlueLight = Color(0xFF2563EB)      // ライトモード用ブランドブルー
val BrandBlueDark = Color(0xFF3B82F6)       // ダークモード用ブライトブルー

// 画面基調・背景色 (Background & Surface)
val SlateBackgroundLight = Color(0xFFFFFFFF) // ライト用 完全な純白
val SlateBackgroundDark = Color(0xFF0F172A)  // ダーク用 深みのあるディープスレート

// AI吹き出し・カード背景色 (しっかり視認できるコントラストに強化)
val CardSurfaceLight = Color(0xFFF1F5F9)     // ライト用 視認性の高いソフトスレートグレー
val CardSurfaceDark = Color(0xFF1E293B)      // ダーク用 上質なスレートグレー

// テキストカラー (Text / Content)
val TextPrimaryLight = Color(0xFF0F172A)     // ライト用 読みやすい極暗スレート
val TextSecondaryLight = Color(0xFF64748B)   // ライト用 サブテキストグレー
val TextPrimaryDark = Color(0xFFF8FAFC)      // ダーク用 読みやすい明るいホワイト
val TextSecondaryDark = Color(0xFF94A3B8)    // ダーク用 サブテキストグレー

// コードブロックエディタ用カラー
val CodeEditorBg = Color(0xFF020617)         // ディープコード背景
val CodeEditorText = Color(0xFFE2E8F0)       // エディタテキスト色

// バッジ・ステータス用カラー
val StatusRed = Color(0xFFEF4444)            // アセットタグ・警告用レッド
val StatusGreen = Color(0xFF10B981)          // 成功・同期完了グリーン
