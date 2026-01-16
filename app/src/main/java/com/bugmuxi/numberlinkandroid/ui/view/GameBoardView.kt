package com.bugmuxi.numberlinkandroid.ui.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import com.bugmuxi.numberlinkandroid.data.model.Tile

/**
 * 游戏棋盘自定义视图
 * @param context 上下文
 * @param attrs 属性集
 * @param defStyleAttr 默认样式属性
 */
class GameBoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // 棋盘参数
    private val ROW_COUNT = 5
    private val COL_COUNT = 5
    private val CELL_PADDING = 8f
    private val BORDER_WIDTH = 2f
    private val HIGHLIGHT_WIDTH = 4f

    // 画笔
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 游戏数据
    private var tiles: List<Tile> = emptyList()
    private var selectedPath: List<Int> = emptyList()

    // 触摸状态
    private var isTouching = false
    private var currentPath = mutableListOf<Int>()
    private var lastCellIndex = -1

    // 动画状态
    private val scaleAnimations = mutableMapOf<Int, Float>() // 方块索引到缩放比例的映射
    private val particleAnimations = mutableListOf<ParticleExplosion>() // 粒子爆炸动画列表

    // 回调接口
    private var onTileClickListener: ((Int) -> Unit)? = null
    private var onPathSelectedListener: ((List<Int>) -> Unit)? = null
    private var onPathHighlightedListener: ((List<Int>) -> Unit)? = null

    init {
        // 初始化画笔
        initPaints()

        // 设置可点击
        isClickable = true
        isFocusable = true
    }

    /**
     * 初始化画笔
     */
    private fun initPaints() {
        // 方块画笔
        cellPaint.style = Paint.Style.FILL

        // 文字画笔
        textPaint.color = Color.WHITE
        textPaint.textSize = 40f
        textPaint.textAlign = Paint.Align.CENTER

        // 边框画笔
        borderPaint.color = Color.BLACK
        borderPaint.style = Paint.Style.STROKE
        borderPaint.strokeWidth = BORDER_WIDTH

        // 高亮画笔
        highlightPaint.color = Color.YELLOW
        highlightPaint.style = Paint.Style.STROKE
        highlightPaint.strokeWidth = HIGHLIGHT_WIDTH

        // 路径画笔
        pathPaint.color = Color.WHITE
        pathPaint.style = Paint.Style.STROKE
        pathPaint.strokeWidth = HIGHLIGHT_WIDTH
        pathPaint.strokeCap = Paint.Cap.ROUND
        pathPaint.strokeJoin = Paint.Join.ROUND
    }

    /**
     * 设置棋盘数据
     * @param tiles 方块数据列表
     */
    fun setTiles(tiles: List<Tile>) {
        this.tiles = tiles
        invalidate()
    }

    /**
     * 设置选中路径
     * @param path 选中的路径索引列表
     */
    fun setSelectedPath(path: List<Int>) {
        this.selectedPath = path
        invalidate()
    }

    /**
     * 设置方块点击监听器
     * @param listener 点击监听器
     */
    fun setOnTileClickListener(listener: (Int) -> Unit) {
        this.onTileClickListener = listener
    }

    /**
     * 设置路径选择监听器
     * @param listener 路径选择监听器
     */
    fun setOnPathSelectedListener(listener: (List<Int>) -> Unit) {
        this.onPathSelectedListener = listener
    }

    /**
     * 设置路径高亮监听器
     * @param listener 路径高亮监听器
     */
    fun setOnPathHighlightedListener(listener: (List<Int>) -> Unit) {
        this.onPathHighlightedListener = listener
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // 计算视图大小，确保是正方形
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        val size = minOf(width, height)
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // 计算每个方块的大小
        val cellSize = (width - 2 * CELL_PADDING) / COL_COUNT

        // 绘制棋盘背景
        canvas.drawColor(Color.DKGRAY)

        // 绘制方块
        for (i in 0 until ROW_COUNT) {
            for (j in 0 until COL_COUNT) {
                val index = i * COL_COUNT + j
                if (index >= tiles.size) continue

                val tile = tiles[index]
                val left = j * cellSize + CELL_PADDING
                val top = i * cellSize + CELL_PADDING
                val right = left + cellSize - 2 * CELL_PADDING
                val bottom = top + cellSize - 2 * CELL_PADDING

                // 设置方块颜色
                cellPaint.color = getCellColor(tile.num)

                // 应用缩放动画
                val scale = scaleAnimations.getOrDefault(index, 1.0f)
                val centerX = left + (right - left) / 2f
                val centerY = top + (bottom - top) / 2f

                // 保存画布状态
                canvas.save()
                
                // 应用缩放变换
                canvas.scale(scale, scale, centerX, centerY)
                
                // 绘制方块
                canvas.drawRect(left, top, right, bottom, cellPaint)
                
                // 绘制边框
                canvas.drawRect(left, top, right, bottom, borderPaint)

                // 绘制高亮（如果被选中或高亮）
                if (tile.isSelected || tile.isHighlighted || selectedPath.contains(index)) {
                    highlightPaint.color = if (selectedPath.contains(index)) Color.GREEN else Color.YELLOW
                    canvas.drawRect(left, top, right, bottom, highlightPaint)
                }

                // 绘制数字
                val textX = left + (right - left) / 2f
                val textY = top + (bottom - top) / 2f + textPaint.textSize / 3f
                canvas.drawText(tile.num.toString(), textX, textY, textPaint)
                
                // 恢复画布状态
                canvas.restore()
            }
        }

        // 绘制选中路径
        if (currentPath.size >= 2) {
            drawPath(canvas, currentPath, cellSize)
        }

        // 绘制粒子爆炸动画
        drawParticleAnimations(canvas)
    }

    /**
     * 绘制路径
     * @param canvas 画布
     * @param pathIndices 路径索引列表
     * @param cellSize 方块大小
     */
    private fun drawPath(canvas: Canvas, pathIndices: List<Int>, cellSize: Float) {
        val path = Path()

        for (i in pathIndices.indices) {
            val index = pathIndices[i]
            val row = index / COL_COUNT
            val col = index % COL_COUNT
            val centerX = col * cellSize + cellSize / 2f
            val centerY = row * cellSize + cellSize / 2f

            if (i == 0) {
                path.moveTo(centerX, centerY)
            } else {
                path.lineTo(centerX, centerY)
            }
        }

        canvas.drawPath(path, pathPaint)
    }

    /**
     * 根据数字获取方块颜色
     * @param num 数字
     * @return 对应的颜色
     */
    private fun getCellColor(num: Int): Int {
        return when (num) {
            2 -> Color.rgb(33, 150, 243)   // 蓝色
            3 -> Color.rgb(76, 175, 80)    // 绿色
            4 -> Color.rgb(255, 152, 0)    // 橙色
            5 -> Color.rgb(244, 67, 54)    // 红色
            6 -> Color.rgb(156, 39, 176)   // 紫色
            7 -> Color.rgb(233, 30, 99)    // 粉色
            8 -> Color.rgb(0, 188, 212)    // 青色
            9 -> Color.rgb(121, 85, 72)    // 棕色
            10 -> Color.rgb(255, 235, 59)  // 黄色
            else -> Color.GRAY
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                isTouching = true
                currentPath.clear()
                lastCellIndex = -1
                handleTouch(event)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (isTouching) {
                    handleTouch(event)
                    return true
                }
            }
            MotionEvent.ACTION_UP -> {
                isTouching = false
                handleTouchUp()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                isTouching = false
                currentPath.clear()
                lastCellIndex = -1
                onPathHighlightedListener?.invoke(emptyList())
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    /**
     * 处理触摸事件
     * @param event 触摸事件
     */
    private fun handleTouch(event: MotionEvent) {
        val cellSize = (width - 2 * CELL_PADDING) / COL_COUNT
        val x = event.x
        val y = event.y

        // 计算触摸的单元格索引
        val col = (x / cellSize).toInt().coerceIn(0, COL_COUNT - 1)
        val row = (y / cellSize).toInt().coerceIn(0, ROW_COUNT - 1)
        val cellIndex = row * COL_COUNT + col

        // 如果触摸的是同一个单元格，返回
        if (cellIndex == lastCellIndex) return

        // 如果是新的单元格
        if (currentPath.isEmpty()) {
            // 第一次触摸，检查是否是有效方块
            if (cellIndex < tiles.size) {
                currentPath.add(cellIndex)
                lastCellIndex = cellIndex
            }
        } else {
            // 检查是否相邻
            if (isAdjacent(lastCellIndex, cellIndex)) {
                // 检查数字是否相同
                if (tiles.getOrNull(lastCellIndex)?.num == tiles.getOrNull(cellIndex)?.num) {
                    // 检查是否已经在路径中（防止回溯）
                    if (!currentPath.contains(cellIndex) || currentPath.last() == cellIndex) {
                        // 如果已经在路径中但不是最后一个，修剪路径到该点
                        val existingIndex = currentPath.indexOf(cellIndex)
                        if (existingIndex != -1 && existingIndex != currentPath.lastIndex - 1) {
                            currentPath = currentPath.subList(0, existingIndex + 1)
                        } else {
                            currentPath.add(cellIndex)
                        }
                        lastCellIndex = cellIndex
                    }
                }
            }
        }

        // 更新高亮路径
        onPathHighlightedListener?.invoke(currentPath)
        invalidate()
    }

    /**
     * 处理触摸抬起事件
     */
    private fun handleTouchUp() {
        if (currentPath.size == 1) {
            // 单击事件
            onTileClickListener?.invoke(currentPath[0])
        } else if (currentPath.size >= 3) {
            // 路径选择事件
            onPathSelectedListener?.invoke(currentPath)
        } else {
            // 清除高亮
            onPathHighlightedListener?.invoke(emptyList())
        }

        // 重置触摸状态
        currentPath.clear()
        lastCellIndex = -1
        invalidate()
    }

    /**
     * 检查两个单元格是否相邻
     * @param index1 第一个单元格索引
     * @param index2 第二个单元格索引
     * @return 是否相邻
     */
    private fun isAdjacent(index1: Int, index2: Int): Boolean {
        val row1 = index1 / COL_COUNT
        val col1 = index1 % COL_COUNT
        val row2 = index2 / COL_COUNT
        val col2 = index2 % COL_COUNT

        val rowDiff = Math.abs(row1 - row2)
        val colDiff = Math.abs(col1 - col2)

        // 相邻条件：行或列相差1，且不同时相差1
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1)
    }

    /**
     * 触发点我加一动画
     * @param tileIndex 方块索引
     */
    fun animateTileAddOne(tileIndex: Int) {
        val animator = ValueAnimator.ofFloat(0.9f, 1.1f, 1.0f)
        animator.duration = 200
        animator.interpolator = AccelerateDecelerateInterpolator()

        animator.addUpdateListener {
            val scale = it.animatedValue as Float
            scaleAnimations[tileIndex] = scale
            invalidate()
        }

        animator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                scaleAnimations.remove(tileIndex)
                invalidate()
            }
        })

        animator.start()
    }

    /**
     * 触发消除动画
     * @param path 消除的路径索引列表
     */
    fun animatePathRemoval(path: List<Int>) {
        val cellSize = (width - 2 * CELL_PADDING) / COL_COUNT

        for (index in path) {
            val row = index / COL_COUNT
            val col = index % COL_COUNT
            val centerX = col * cellSize + cellSize / 2f
            val centerY = row * cellSize + cellSize / 2f

            // 创建粒子爆炸动画
            val explosion = ParticleExplosion(centerX, centerY, cellSize / 2f)
            particleAnimations.add(explosion)
            explosion.start()
        }
    }

    /**
     * 粒子爆炸动画类
     */
    private inner class ParticleExplosion(private val centerX: Float, private val centerY: Float, private val radius: Float) {
        private val particles = mutableListOf<Particle>()
        private val animator = ValueAnimator.ofFloat(0f, 1f)
        private val random = java.util.Random()

        init {
            // 创建10个粒子
            for (i in 0 until 10) {
                val angle = random.nextDouble() * 2 * Math.PI
                val speed = random.nextFloat() * 300 + 100
                val vx = Math.cos(angle) * speed
                val vy = Math.sin(angle) * speed
                val color = Color.argb(255, random.nextInt(256), random.nextInt(256), random.nextInt(256))
                val particleSize = random.nextFloat() * 8 + 4
                particles.add(Particle(centerX, centerY, vx.toFloat(), vy.toFloat(), color, particleSize))
            }

            animator.duration = 500
            animator.interpolator = AccelerateDecelerateInterpolator()

            animator.addUpdateListener {
                val progress = it.animatedValue as Float
                updateParticles(progress)
                invalidate()
            }

            animator.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    particleAnimations.remove(this@ParticleExplosion)
                }
            })
        }

        fun start() {
            animator.start()
        }

        private fun updateParticles(progress: Float) {
            for (particle in particles) {
                particle.update(progress)
            }
        }

        fun draw(canvas: Canvas) {
            for (particle in particles) {
                particle.draw(canvas)
            }
        }
    }

    /**
     * 粒子类
     */
    private inner class Particle(
        private var x: Float,
        private var y: Float,
        private val vx: Float,
        private val vy: Float,
        private val color: Int,
        private val size: Float
    ) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        init {
            paint.color = color
        }

        fun update(progress: Float) {
            val time = progress
            x += vx * time
            y += vy * time
            // 重力效果
            y += 500 * time * time
        }

        fun draw(canvas: Canvas) {
            canvas.drawCircle(x, y, size, paint)
        }
    }

    /**
     * 绘制粒子动画
     */
    private fun drawParticleAnimations(canvas: Canvas) {
        for (explosion in particleAnimations) {
            explosion.draw(canvas)
        }
    }
}