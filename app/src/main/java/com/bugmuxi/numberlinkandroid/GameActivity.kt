package com.bugmuxi.numberlinkandroid

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bugmuxi.numberlinkandroid.data.util.GameDataStore
import com.bugmuxi.numberlinkandroid.data.util.SoundManager
import com.bugmuxi.numberlinkandroid.data.viewmodel.GameViewModel
import com.bugmuxi.numberlinkandroid.databinding.ActivityGameBinding

/**
 * 游戏主界面Activity
 */
class GameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGameBinding
    private lateinit var viewModel: GameViewModel
    private lateinit var soundManager: SoundManager
    private lateinit var gameDataStore: GameDataStore
    private var currentHighScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化视图绑定
        binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        // 初始化音效管理器
        soundManager = SoundManager(this)

        // 初始化游戏数据存储
        gameDataStore = GameDataStore(this)
        
        // 加载并显示当前最高分
        loadHighScore()

        // 设置游戏棋盘视图的回调
        setupGameBoardCallbacks()

        // 设置按钮点击事件
        setupButtonListeners()

        // 观察ViewModel的LiveData变化
        observeViewModel()
    }

    /**
     * 设置游戏棋盘视图的回调
     */
    private fun setupGameBoardCallbacks() {
        // 方块点击回调
        binding.gameBoardView.setOnTileClickListener {
            // 触感反馈
            binding.gameBoardView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            // 音效
            soundManager.playAddOneSound()
            
            viewModel.onTileClick(it)
            // 触发点我加一动画
            binding.gameBoardView.animateTileAddOne(it)
        }

        // 路径选择回调
        binding.gameBoardView.setOnPathSelectedListener {
            // 触感反馈
            binding.gameBoardView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            // 音效
            soundManager.playRemoveSound()
            
            // 触发消除动画
            binding.gameBoardView.animatePathRemoval(it)
            viewModel.onPathSelected(it)
        }

        // 路径高亮回调
        binding.gameBoardView.setOnPathHighlightedListener {
            viewModel.onPathHighlighted(it)
        }
    }

    /**
     * 设置按钮点击事件
     */
    private fun setupButtonListeners() {
        // 重新开始按钮
        binding.btnRestart.setOnClickListener {
            // 触感反馈
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            viewModel.newGame()
        }

        // 游戏结束时的重新开始按钮
        binding.btnRestartGameOver.setOnClickListener {
            // 触感反馈
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            viewModel.newGame()
        }
    }

    /**
     * 观察ViewModel的LiveData变化
     */
    private fun observeViewModel() {
        // 观察方块数据变化
        viewModel.tiles.observe(this) {
            binding.gameBoardView.setTiles(it)
        }

        // 观察积分变化
        viewModel.score.observe(this) {
            binding.tvScore.text = "积分: $it"
            
            // 检查是否超过最高分
            if (it > currentHighScore) {
                currentHighScore = it
                gameDataStore.updateHighScore(it)
                binding.tvHighScore.text = "最高分: $currentHighScore"
            }
        }

        // 观察行动点变化
        viewModel.actionPoints.observe(this) {
            binding.tvActionPoints.text = "行动点: $it"
        }

        // 观察游戏结束状态
        viewModel.gameOver.observe(this) {
            binding.clGameOver.visibility = if (it) android.view.View.VISIBLE else android.view.View.GONE
            if (it) {
                // 播放游戏结束音效
                soundManager.playGameOverSound()
                // 触感反馈
                binding.clGameOver.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        }

        // 观察选中路径变化
        viewModel.selectedPath.observe(this) {
            binding.gameBoardView.setSelectedPath(it)
        }
    }

    /**
     * 加载并显示当前最高分
     */
    private fun loadHighScore() {
        currentHighScore = gameDataStore.getHighScore()
        binding.tvHighScore.text = "最高分: $currentHighScore"
    }

    override fun onDestroy() {
        super.onDestroy()
        // 释放音效管理器资源
        soundManager.release()
    }
}