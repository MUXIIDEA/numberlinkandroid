package com.bugmuxi.numberlinkandroid.data.util

import com.bugmuxi.numberlinkandroid.data.model.Tile

/**
 * 连线求解器，用于检测和处理数字连线逻辑
 */
object LinkSolver {
    private const val ROW_COUNT = 5
    private const val COL_COUNT = 5

    /**
     * 查找指定起始位置的所有可能连线路径
     * @param board 游戏棋盘数据
     * @param startIndex 起始位置索引
     * @return 找到的所有有效路径（长度≥3）
     */
    fun findPath(board: List<Tile>, startIndex: Int): List<List<Int>> {
        val result = mutableListOf<List<Int>>()
        val visited = BooleanArray(board.size) { false }
        val startNum = board[startIndex].num
        
        // 深度优先搜索查找路径
        fun dfs(currentIndex: Int, path: MutableList<Int>) {
            // 如果当前数字与起始数字不同，返回
            if (board[currentIndex].num != startNum) return
            
            // 如果当前位置已访问，返回
            if (visited[currentIndex]) return
            
            // 添加当前位置到路径
            path.add(currentIndex)
            visited[currentIndex] = true
            
            // 如果路径长度≥3，保存该路径
            if (path.size >= 3) {
                result.add(ArrayList(path))
            }
            
            // 检查上下左右四个方向
            val directions = listOf(-COL_COUNT, COL_COUNT, -1, 1)
            for (direction in directions) {
                val nextIndex = currentIndex + direction
                
                // 检查边界条件
                if (nextIndex < 0 || nextIndex >= board.size) continue
                
                // 检查是否在同一行（左右移动时）
                if (direction == -1 && currentIndex % COL_COUNT == 0) continue
                if (direction == 1 && (currentIndex + 1) % COL_COUNT == 0) continue
                
                dfs(nextIndex, path)
            }
            
            // 回溯
            path.removeAt(path.size - 1)
            visited[currentIndex] = false
        }
        
        dfs(startIndex, mutableListOf())
        return result
    }

    /**
     * 检查棋盘上是否存在可消除的连线
     * @param board 游戏棋盘数据
     * @return 是否存在可消除的连线
     */
    fun hasValidMoves(board: List<Tile>): Boolean {
        for (i in board.indices) {
            val paths = findPath(board, i)
            if (paths.isNotEmpty()) {
                return true
            }
        }
        return false
    }

    /**
     * 计算消除得分
     * @param path 消除的路径
     * @param board 游戏棋盘数据
     * @return 消除得分
     */
    fun calculateScore(path: List<Int>, board: List<Tile>): Int {
        if (path.size < 3) return 0
        val num = board[path.first()].num
        return path.size * num
    }
}