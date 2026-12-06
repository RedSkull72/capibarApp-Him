package com.capibaram.panel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import kotlin.random.Random

class AnimationOverlayView(context: Context) : View(context) {

    private data class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var size: Float,
        var alpha: Int,
        val emoji: String
    )

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var startTime = 0L
    private var running = false

    fun trigger(type: String) {
        val emojiSet = when (type) {
            "hearts" -> listOf("💖", "❤️", "💕", "💗")
            "capybara" -> listOf("🦫", "🍊", "🌿", "💛")
            "sparkles" -> listOf("✨", "⭐", "💫", "🌟")
            "envelope" -> listOf("💌", "💝", "🌸", "💖")
            else -> return
        }

        val w = if (width > 0) width else resources.displayMetrics.widthPixels
        val h = if (height > 0) height else resources.displayMetrics.heightPixels

        particles.clear()
        repeat(28) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * w,
                    y = h + Random.nextFloat() * 350f,
                    vx = (Random.nextFloat() - 0.5f) * 5f,
                    vy = -(Random.nextFloat() * 14f + 10f),
                    size = Random.nextFloat() * 44f + 44f,
                    alpha = 255,
                    emoji = emojiSet.random()
                )
            )
        }
        startTime = System.currentTimeMillis()
        running = true
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!running) return

        val elapsed = System.currentTimeMillis() - startTime
        if (elapsed > 2600L) {
            running = false
            particles.clear()
            return
        }

        val fadeRatio = if (elapsed > 1800L) (2600L - elapsed) / 800f else 1f
        for (p in particles) {
            p.x += p.vx
            p.y += p.vy
            paint.textSize = p.size
            paint.alpha = (255 * fadeRatio).toInt().coerceIn(0, 255)
            canvas.drawText(p.emoji, p.x, p.y, paint)
        }
        postInvalidateOnAnimation()
    }
}