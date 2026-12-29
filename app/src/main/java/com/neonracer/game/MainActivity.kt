package com.neonracer.game

import android.app.Activity
import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import kotlin.math.*
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(GameView(this))
    }
}

class GameView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var running = false
    private var gameOver = false
    private var score = 0
    private var lives = 3
    private var playerX = 0f
    private var speed = 7f
    private var frame = 0
    private var touchDir = 0
    private data class Item(var lane: Int, var z: Float, val coin: Boolean)
    private val items = mutableListOf<Item>()

    init { isFocusable = true }

    private fun reset() {
        score = 0; lives = 3; playerX = 0f; speed = 7f; frame = 0
        items.clear(); running = true; gameOver = false
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                if (!running) { reset(); invalidate(); return true }
                touchDir = if (event.x < width / 2f) -1 else 1
            }
            MotionEvent.ACTION_MOVE -> touchDir = if (event.x < width / 2f) -1 else 1
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> touchDir = 0
        }
        return true
    }

    private fun update() {
        if (!running) return
        frame++
        playerX = (playerX + touchDir * 0.045f).coerceIn(-1f, 1f)
        speed = min(18f, speed + 0.01f)
        score += (speed / 3).toInt()
        if (frame % 42 == 0) items.add(Item(Random.nextInt(3) - 1, 0f, false))
        if (frame % 30 == 0) items.add(Item(Random.nextInt(3) - 1, 0f, true))
        val it = items.iterator()
        while (it.hasNext()) {
            val o = it.next(); o.z += speed / 900f
            if (o.z in 0.93f..1.02f && abs(o.lane - playerX) < 0.45f) {
                if (o.coin) score += 250 else {
                    lives--
                    if (lives <= 0) { running = false; gameOver = true }
                }
                it.remove()
            } else if (o.z > 1.15f) it.remove()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        update()
        val w = width.toFloat(); val h = height.toFloat()
        paint.shader = LinearGradient(0f, 0f, 0f, h,
            intArrayOf(0xFF12002E.toInt(), 0xFF2B0057.toInt(), 0xFF050010.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
        // stars
        paint.color = Color.WHITE
        for (i in 0 until 70) {
            paint.alpha = 90 + (i * 37) % 150
            canvas.drawRect(((i * 173) % max(1, width)).toFloat(),
                ((i * 97 + frame * (1 + i % 3)) % max(1, height)).toFloat(), 3f, 3f, paint)
        }
        paint.alpha = 255
        val horizon = h * 0.42f; val road = w * 0.78f
        // sun
        paint.color = 0xFFFFEA00.toInt()
        paint.setShadowLayer(50f, 0f, 0f, 0xFFFFEA00.toInt())
        canvas.drawCircle(w / 2, horizon - 90f, 64f, paint)
        paint.clearShadowLayer()
        // road
        for (i in 22 downTo 0) {
            val z = i / 22f
            val y = horizon + (1 - z).pow(2) * (h - horizon)
            val rw = road * (1 - z * 0.93f)
            paint.color = if (i % 2 == 0) 0xFF160033.toInt() else 0xFF1D0045.toInt()
            canvas.drawRect(w / 2 - rw / 2, y, w / 2 + rw / 2, y + h / 22 + 2, paint)
            paint.color = 0xFF00E5FF.toInt(); paint.setShadowLayer(14f, 0f, 0f, 0xFF00E5FF.toInt())
            canvas.drawRect(w / 2 - rw / 2 - 3, y, w / 2 - rw / 2 + 2, y + h / 22, paint)
            canvas.drawRect(w / 2 + rw / 2 - 2, y, w / 2 + rw / 2 + 3, y + h / 22, paint)
            paint.clearShadowLayer()
            if ((i + frame / 4) % 2 == 0) {
                paint.color = 0xFFFF00E5.toInt()
                canvas.drawRect(w / 2 - 3, y, w / 2 + 3, y + h / 44, paint)
            }
        }
        // items
        for (o in items) {
            val y = horizon + o.z.pow(2) * (h - horizon)
            val x = w / 2 + o.lane * road * 0.31f * (1 - o.z * 0.75f)
            val s = 0.25f + o.z * 1.5f
            if (o.coin) {
                paint.color = 0xFFFFEA00.toInt(); paint.setShadowLayer(24f, 0f, 0f, 0xFFFFEA00.toInt())
                canvas.drawCircle(x, y - 40f * s, 18f * s, paint); paint.clearShadowLayer()
                paint.color = 0xFF7A5C00.toInt(); paint.textAlign = Paint.Align.CENTER
                paint.textSize = 22f * s; paint.typeface = Typeface.DEFAULT_BOLD
                canvas.drawText("N", x, y - 32f * s, paint)
            } else {
                paint.color = 0xFFFF1744.toInt(); paint.setShadowLayer(26f, 0f, 0f, 0xFFFF1744.toInt())
                canvas.drawRect(x - 40f * s, y - 74f * s, x + 40f * s, y, paint); paint.clearShadowLayer()
                paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER
                paint.textSize = 38f * s; paint.typeface = Typeface.DEFAULT_BOLD
                canvas.drawText("!", x, y - 24f * s, paint)
            }
        }
        // player bike
        val bx = w / 2 + playerX * road * 0.31f; val by = h - 110f
        canvas.save(); canvas.translate(bx, by); canvas.rotate(touchDir * 0.20f)
        paint.color = 0x5500E5FF; canvas.drawOval(RectF(-70f, 34f, 70f, 58f), paint)
        paint.color = 0xFF111111.toInt()
        canvas.drawCircle(-44f, 34f, 28f, paint); canvas.drawCircle(48f, 34f, 28f, paint)
        paint.shader = LinearGradient(-60f, 0f, 70f, 0f,
            intArrayOf(0xFF00E5FF.toInt(), 0xFF7C4DFF.toInt(), 0xFFFF00E5.toInt()), null, Shader.TileMode.CLAMP)
        paint.setShadowLayer(28f, 0f, 0f, 0xFFFF00E5.toInt())
        val body = Path().apply {
            moveTo(-62f, 24f); lineTo(-16f, -30f); lineTo(40f, -24f)
            lineTo(72f, 14f); lineTo(50f, 34f); lineTo(-36f, 36f); close()
        }
        canvas.drawPath(body, paint); paint.clearShadowLayer(); paint.shader = null
        paint.color = 0xFF00E5FF.toInt(); paint.strokeWidth = 9f; paint.style = Paint.Style.STROKE
        canvas.drawLine(-12f, -24f, 20f, -60f, paint); paint.style = Paint.Style.FILL
        paint.color = 0xFF1B1B2F.toInt(); canvas.drawCircle(26f, -72f, 22f, paint)
        paint.color = 0xFF00E5FF.toInt(); canvas.drawRect(32f, -79f, 52f, -70f, paint)
        canvas.restore()
        // HUD
        paint.color = Color.WHITE; paint.textSize = 44f; paint.typeface = Typeface.DEFAULT_BOLD
        paint.setShadowLayer(12f, 0f, 0f, 0xFFFF00E5.toInt())
        paint.textAlign = Paint.Align.LEFT; canvas.drawText("SKOR $score", 28f, 64f, paint)
        paint.textAlign = Paint.Align.RIGHT; canvas.drawText("NYAWA ${max(lives, 0)}", w - 28f, 64f, paint)
        paint.clearShadowLayer()
        if (!running) {
            paint.color = 0xAA050014.toInt(); canvas.drawRect(0f, 0f, w, h, paint)
            paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER
            paint.setShadowLayer(20f, 0f, 0f, 0xFF00E5FF.toInt())
            paint.textSize = 92f
            canvas.drawText(if (gameOver) "GAME OVER" else "NEON", w / 2, h * 0.38f, paint)
            canvas.drawText(if (gameOver) "SKOR $score" else "RACER", w / 2, h * 0.38f + 104f, paint)
            paint.clearShadowLayer(); paint.textSize = 40f
            canvas.drawText("Hindari rintangan, ambil koin!", w / 2, h * 0.58f, paint)
            paint.color = 0xFFFF00E5.toInt(); paint.setShadowLayer(26f, 0f, 0f, 0xFFFF00E5.toInt())
            canvas.drawRoundRect(RectF(w / 2 - 190f, h * 0.64f, w / 2 + 190f, h * 0.64f + 104f), 52f, 52f, paint)
            paint.clearShadowLayer(); paint.color = Color.WHITE; paint.textSize = 50f
            canvas.drawText(if (gameOver) "MAIN LAGI" else "MAIN", w / 2, h * 0.64f + 68f, paint)
        }
        postInvalidateOnAnimation()
    }
}
