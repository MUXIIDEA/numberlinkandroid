package com.bugmuxi.numberlinkandroid.data.util

import android.content.Context
import android.content.SharedPreferences

/**
 * 游戏数据存储类，使用SharedPreferences保存游戏数据
 * @param context 上下文
 */
class GameDataStore(private val context: Context) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("game_data", Context.MODE_PRIVATE)
    private val EDITOR: SharedPreferences.Editor = sharedPreferences.edit()

    companion object {
        private const val KEY_HIGH_SCORE = "high_score"
        private const val DEFAULT_HIGH_SCORE = 0
    }

    /**
     * 获取当前最高分
     * @return 最高分
     */
    fun getHighScore(): Int {
        return sharedPreferences.getInt(KEY_HIGH_SCORE, DEFAULT_HIGH_SCORE)
    }

    /**
     * 更新最高分
     * @param score 新的最高分
     */
    fun updateHighScore(score: Int) {
        EDITOR.putInt(KEY_HIGH_SCORE, score)
        EDITOR.apply()
    }
}