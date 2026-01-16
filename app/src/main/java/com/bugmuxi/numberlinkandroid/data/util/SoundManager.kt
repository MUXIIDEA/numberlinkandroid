package com.bugmuxi.numberlinkandroid.data.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * 音效管理器，用于加载和播放游戏音效
 * @param context 上下文
 */
class SoundManager(private val context: Context) {
    private val soundPool: SoundPool
    private var addOneSound: Int = -1
    private var removeSound: Int = -1
    private var gameOverSound: Int = -1

    init {
        // 配置SoundPool
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()

        // 加载音效资源
        // 注意：这里需要添加实际的音效文件到res/raw目录
        // addOneSound = soundPool.load(context, R.raw.add_one, 1)
        // removeSound = soundPool.load(context, R.raw.remove, 1)
        // gameOverSound = soundPool.load(context, R.raw.game_over, 1)
    }

    /**
     * 播放点我加一音效
     */
    fun playAddOneSound() {
        if (addOneSound != -1) {
            soundPool.play(addOneSound, 1.0f, 1.0f, 1, 0, 1.0f)
        }
    }

    /**
     * 播放消除音效
     */
    fun playRemoveSound() {
        if (removeSound != -1) {
            soundPool.play(removeSound, 1.0f, 1.0f, 1, 0, 1.0f)
        }
    }

    /**
     * 播放游戏结束音效
     */
    fun playGameOverSound() {
        if (gameOverSound != -1) {
            soundPool.play(gameOverSound, 1.0f, 1.0f, 1, 0, 1.0f)
        }
    }

    /**
     * 释放SoundPool资源
     */
    fun release() {
        soundPool.release()
    }
}