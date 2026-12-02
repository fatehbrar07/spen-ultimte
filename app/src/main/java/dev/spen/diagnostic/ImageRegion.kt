package dev.spen.diagnostic

import kotlin.math.ceil
import kotlin.math.floor

data class PixelRegion(val left: Int, val top: Int, val right: Int, val bottom: Int)

data class ImageRegion(val x1: Float, val y1: Float, val x2: Float, val y2: Float) {
    fun pixels(width: Int, height: Int): PixelRegion? {
        if (width <= 0 || height <= 0 || !listOf(x1, y1, x2, y2).all { it.isFinite() }) return null
        val left = minOf(x1, x2).coerceIn(0f, 1f)
        val right = maxOf(x1, x2).coerceIn(0f, 1f)
        val top = minOf(y1, y2).coerceIn(0f, 1f)
        val bottom = maxOf(y1, y2).coerceIn(0f, 1f)
        if (left >= right || top >= bottom) return null
        return PixelRegion(floor(left * width).toInt(), floor(top * height).toInt(),
            ceil(right * width).toInt(), ceil(bottom * height).toInt())
    }
}
