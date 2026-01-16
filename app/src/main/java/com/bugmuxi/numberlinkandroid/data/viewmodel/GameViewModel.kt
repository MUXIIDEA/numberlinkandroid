package com.bugmuxi.numberlinkandroid.data.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.bugmuxi.numberlinkandroid.data.model.Tile
import com.bugmuxi.numberlinkandroid.data.util.LinkSolver

/**
 * 游戏ViewModel，负责管理游戏状态和业务逻辑
 * @param savedStateHandle 用于保存和恢复状态
 */
class GameViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    private val ROW_COUNT = 5
    private val COL_COUNT = 5
    private val TOTAL_TILES = ROW_COUNT * COL_COUNT
    private val MIN_NUMBER = 2
    private val MAX_NUMBER = 10
    private val INITIAL_ACTION_POINTS = 5

    // 游戏状态LiveData
    private val _tiles = MutableLiveData<List<Tile>>()
    val tiles: LiveData<List<Tile>> = _tiles

    private val _score = MutableLiveData<Int>(0)
    val score: LiveData<Int> = _score

    private val _actionPoints = MutableLiveData<Int>(INITIAL_ACTION_POINTS)
    val actionPoints: LiveData<Int> = _actionPoints

    private val _gameOver = MutableLiveData<Boolean>(false)
    val gameOver: LiveData<Boolean> = _gameOver

    private val _selectedPath = MutableLiveData<List<Int>>(emptyList())
    val selectedPath: LiveData<List<Int>> = _selectedPath

    // 保存状态的键
    private companion object {
        const val KEY_TILES = "tiles"
        const val KEY_SCORE = "score"
        const val KEY_ACTION_POINTS = "actionPoints"
        const val KEY_GAME_OVER = "gameOver"
    }

    init {
        // 从SavedStateHandle恢复状态或初始化新游戏
        loadGameState()
    }

    /**
     * 加载游戏状态
     */
    private fun loadGameState() {
        val savedTiles = savedStateHandle.get<List<Tile>>(KEY_TILES)
        val savedScore = savedStateHandle.get<Int>(KEY_SCORE)
        val savedActionPoints = savedStateHandle.get<Int>(KEY_ACTION_POINTS)
        val savedGameOver = savedStateHandle.get<Boolean>(KEY_GAME_OVER)

        if (savedTiles != null && savedScore != null && savedActionPoints != null && savedGameOver != null) {
            _tiles.value = savedTiles
            _score.value = savedScore
            _actionPoints.value = savedActionPoints
            _gameOver.value = savedGameOver
        } else {
            newGame()
        }
    }

    /**
     * 保存游戏状态
     */
    private fun saveGameState() {
        savedStateHandle[KEY_TILES] = _tiles.value
        savedStateHandle[KEY_SCORE] = _score.value
        savedStateHandle[KEY_ACTION_POINTS] = _actionPoints.value
        savedStateHandle[KEY_GAME_OVER] = _gameOver.value
    }

    /**
     * 开始新游戏
     */
    fun newGame() {
        // 生成新的棋盘
        val newTiles = generateBoard()
        _tiles.value = newTiles
        
        // 重置游戏状态
        _score.value = 0
        _actionPoints.value = INITIAL_ACTION_POINTS
        _gameOver.value = false
        _selectedPath.value = emptyList()
        
        // 保存状态
        saveGameState()
    }

    /**
     * 生成游戏棋盘
     * @return 生成的Tile列表
     */
    private fun generateBoard(): List<Tile> {
        val tiles = mutableListOf<Tile>()
        val random = java.util.Random()
        
        for (i in 0 until TOTAL_TILES) {
            val num = MIN_NUMBER + random.nextInt(MAX_NUMBER - MIN_NUMBER + 1)
            tiles.add(Tile(i, num))
        }
        
        return tiles
    }

    /**
     * 处理方块点击事件（点我加一功能）
     * @param tileIndex 被点击的方块索引
     */
    fun onTileClick(tileIndex: Int) {
        if (_gameOver.value == true) return
        if (_actionPoints.value == 0) return
        
        val currentTiles = _tiles.value?.toMutableList() ?: return
        val currentActionPoints = _actionPoints.value ?: 0
        
        // 更新方块数字
        currentTiles[tileIndex].num += 1
        
        // 消耗行动点
        _actionPoints.value = currentActionPoints - 1
        
        // 更新状态
        _tiles.value = currentTiles
        
        // 检查游戏是否结束
        checkGameOver()
        
        // 保存状态
        saveGameState()
    }

    /**
     * 处理路径选择事件
     * @param path 选择的路径索引列表
     */
    fun onPathSelected(path: List<Int>) {
        if (_gameOver.value == true) return
        if (path.size < 3) return
        
        val currentTiles = _tiles.value?.toMutableList() ?: return
        val currentScore = _score.value ?: 0
        val currentActionPoints = _actionPoints.value ?: 0
        
        // 计算得分
        val pointsEarned = LinkSolver.calculateScore(path, currentTiles)
        
        // 更新积分
        _score.value = currentScore + pointsEarned
        
        // 增加行动点
        _actionPoints.value = currentActionPoints + 1
        
        // 重新生成被消除的方块
        val random = java.util.Random()
        for (index in path) {
            currentTiles[index].num = MIN_NUMBER + random.nextInt(MAX_NUMBER - MIN_NUMBER + 1)
            currentTiles[index].isHighlighted = false
            currentTiles[index].isSelected = false
        }
        
        // 更新状态
        _tiles.value = currentTiles
        _selectedPath.value = emptyList()
        
        // 检查游戏是否结束
        checkGameOver()
        
        // 保存状态
        saveGameState()
    }

    /**
     * 处理路径高亮事件
     * @param path 高亮的路径索引列表
     */
    fun onPathHighlighted(path: List<Int>) {
        if (_gameOver.value == true) return
        
        val currentTiles = _tiles.value?.toMutableList() ?: return
        
        // 清除之前的高亮
        currentTiles.forEach { it.isHighlighted = false }
        
        // 高亮当前路径
        path.forEach { index ->
            currentTiles[index].isHighlighted = true
        }
        
        // 更新状态
        _tiles.value = currentTiles
        _selectedPath.value = path
    }

    /**
     * 清除路径高亮
     */
    fun clearPathHighlight() {
        val currentTiles = _tiles.value?.toMutableList() ?: return
        
        currentTiles.forEach { it.isHighlighted = false }
        _tiles.value = currentTiles
        _selectedPath.value = emptyList()
    }

    /**
     * 检查游戏是否结束
     */
    private fun checkGameOver() {
        val currentActionPoints = _actionPoints.value ?: 0
        val currentTiles = _tiles.value ?: return
        
        // 检查行动点是否为0且没有可消除的连线
        if (currentActionPoints == 0 && !LinkSolver.hasValidMoves(currentTiles)) {
            _gameOver.value = true
        }
    }
}