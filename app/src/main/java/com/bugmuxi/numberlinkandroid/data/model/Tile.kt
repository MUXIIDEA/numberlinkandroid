package com.bugmuxi.numberlinkandroid.data.model

/**
 * 游戏方块实体类
 * @property id 方块唯一标识符
 * @property num 方块上的数字
 * @property isSelected 是否被选中
 * @property isHighlighted 是否被高亮显示（用于路径显示）
 */
data class Tile(
    val id: Int,
    var num: Int,
    var isSelected: Boolean = false,
    var isHighlighted: Boolean = false
)