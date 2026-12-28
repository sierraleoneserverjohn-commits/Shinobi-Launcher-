package com.shinobi.launcher.wallpaper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.shinobi.launcher.core.data.AssetPresenceChecker
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Character-specific visual effect families rendered by [ShinobiLiveWallpaperService].
 * Each theme uses its own restrained palette, motion rhythm, and atmospheric motif.
 */
enum class LiveWallpaperEffect {
    SAGE_PARTICLES,
    KURAMA_EMBERS,
    ITACHI_CROWS,
    MINATO_FLASH,
    SASUKE_CHIDORI,
    JIRAIYA_MIST,
    KAKASHI_RAIKIRI
}

/**
 * Declarative spec for a genuine Android [WallpaperService] live wallpaper.
 */
data class LiveWallpaperSpec(
    val wallpaperId: String,
    val title: String,
    val assetPath: String,
    val primaryHex: Int,
    val secondaryHex: Int,
    val hazeHex: Int,
    val effect: LiveWallpaperEffect
)

/**
 * Reusable, battery-conscious native Android [WallpaperService] base class.
 *
 * Guarantees:
 * - Zero network calls; decodes only the bundled asset for its character theme.
 * - Immediately stops scheduling frames when hidden (`onVisibilityChanged(false)`),
 *   when surface is destroyed, or when the engine is destroyed.
 * - Observes [PowerManager.isPowerSaveMode] via broadcast receiver and automatically
 *   throttles frame rate (~30 FPS normal → ~12 FPS Battery Saver) and trims particles.
 * - Safely recycles decoded bitmaps on destroy to avoid memory leaks.
 */
abstract class ShinobiLiveWallpaperService(
    private val spec: LiveWallpaperSpec
) : WallpaperService() {

    override fun onCreateEngine(): Engine = ShinobiCanvasEngine(spec)

    private inner class ShinobiCanvasEngine(
        private val spec: LiveWallpaperSpec
    ) : Engine() {

        companion object {
            private const val FRAME_INTERVAL_NORMAL_MS = 33L   // ~30 FPS
            private const val FRAME_INTERVAL_SAVER_MS = 84L    // ~12 FPS
            private const val MAX_PARTICLES = 28
            private const val SAVER_PARTICLES = 10
            private const val MAX_BITMAP_SIDE_PX = 1800
        }

        private data class Particle(
            var x: Float,
            var y: Float,
            var speedY: Float,
            var speedX: Float,
            var radius: Float,
            var alpha: Float,
            var phase: Float
        )

        private data class Streak(
            var x: Float,
            var y: Float,
            var length: Float,
            var angleRad: Float,
            var speed: Float,
            var life: Float
        )

        private val handler = Handler(Looper.getMainLooper())
        private val random = Random(spec.wallpaperId.hashCode())
        private val powerManager = this@ShinobiLiveWallpaperService.getSystemService(Context.POWER_SERVICE) as? PowerManager

        private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val effectPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val path = Path()
        private val destRect = RectF()

        private var baseBitmap: Bitmap? = null
        private var surfaceWidth = 0
        private var surfaceHeight = 0
        private var isVisibleEngine = false
        private var isDestroyed = false
        private var isPowerSave = powerManager?.isPowerSaveMode == true
        private var startTimeMs = System.currentTimeMillis()
        private var lastFrameTimeMs = startTimeMs

        private val particles = mutableListOf<Particle>()
        private val streaks = mutableListOf<Streak>()

        private val drawRunnable = Runnable { renderFrame() }

        private val powerSaveReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                isPowerSave = powerManager?.isPowerSaveMode == true
            }
        }

        private var receiverRegistered = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(false)
            loadArtwork()
            initParticles()
            initStreaks()
            registerPowerSaveReceiver()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            if (isVisibleEngine && !isDestroyed) {
                renderFrame()
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisibleEngine = visible
            if (visible && !isDestroyed) {
                isPowerSave = powerManager?.isPowerSaveMode == true
                lastFrameTimeMs = System.currentTimeMillis()
                handler.removeCallbacks(drawRunnable)
                handler.post(drawRunnable)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            isVisibleEngine = false
            handler.removeCallbacks(drawRunnable)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            isDestroyed = true
            isVisibleEngine = false
            handler.removeCallbacks(drawRunnable)
            if (receiverRegistered) {
                runCatching { this@ShinobiLiveWallpaperService.unregisterReceiver(powerSaveReceiver) }
                receiverRegistered = false
            }
            val bmp = baseBitmap
            baseBitmap = null
            if (bmp != null && !bmp.isRecycled) {
                bmp.recycle()
            }
            super.onDestroy()
        }

        private fun registerPowerSaveReceiver() {
            if (receiverRegistered) return
            val filter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    this@ShinobiLiveWallpaperService.registerReceiver(powerSaveReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                } else {
                    this@ShinobiLiveWallpaperService.registerReceiver(powerSaveReceiver, filter)
                }
                receiverRegistered = true
            }
        }

        private fun loadArtwork() {
            runCatching {
                val resolved = AssetPresenceChecker.resolveAssetOrWebp(this@ShinobiLiveWallpaperService, spec.assetPath)
                    ?: spec.assetPath
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                this@ShinobiLiveWallpaperService.assets.open(resolved).use { BitmapFactory.decodeStream(it, null, bounds) }
                val largest = maxOf(bounds.outWidth, bounds.outHeight)
                if (largest <= 0) return@runCatching
                var sample = 1
                while ((largest / sample) > MAX_BITMAP_SIDE_PX) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                baseBitmap = this@ShinobiLiveWallpaperService.assets.open(resolved).use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            }
        }

        private fun initParticles() {
            particles.clear()
            for (i in 0 until MAX_PARTICLES) {
                particles.add(
                    Particle(
                        x = random.nextFloat(),
                        y = random.nextFloat(),
                        speedY = 0.015f + random.nextFloat() * 0.045f,
                        speedX = (random.nextFloat() - 0.5f) * 0.025f,
                        radius = 2f + random.nextFloat() * 4.5f,
                        alpha = 0.28f + random.nextFloat() * 0.52f,
                        phase = random.nextFloat() * (2f * PI.toFloat())
                    )
                )
            }
        }

        private fun initStreaks() {
            streaks.clear()
            for (i in 0 until 6) {
                streaks.add(
                    Streak(
                        x = random.nextFloat(),
                        y = random.nextFloat(),
                        length = 0.14f + random.nextFloat() * 0.22f,
                        angleRad = (-0.55f + random.nextFloat() * 1.1f),
                        speed = 0.18f + random.nextFloat() * 0.35f,
                        life = random.nextFloat()
                    )
                )
            }
        }

        private fun renderFrame() {
            if (!isVisibleEngine || isDestroyed) return
            val holder = surfaceHolder ?: return
            val now = System.currentTimeMillis()
            val dtSec = ((now - lastFrameTimeMs).coerceIn(1L, 120L)) / 1000f
            val elapsedSec = (now - startTimeMs) / 1000f
            lastFrameTimeMs = now

            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val w = canvas.width.toFloat()
                    val h = canvas.height.toFloat()
                    if (w > 0f && h > 0f) {
                        drawBackdrop(canvas, w, h, elapsedSec)
                        drawAtmosphericHaze(canvas, w, h, elapsedSec)
                        drawCharacterEffect(canvas, w, h, elapsedSec, dtSec)
                    }
                }
            } catch (_: Throwable) {
                // Swallow transient surface errors so the system wallpaper never crashes.
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }

            if (isVisibleEngine && !isDestroyed) {
                val interval = if (isPowerSave) FRAME_INTERVAL_SAVER_MS else FRAME_INTERVAL_NORMAL_MS
                handler.removeCallbacks(drawRunnable)
                handler.postDelayed(drawRunnable, interval)
            }
        }

        private fun drawBackdrop(canvas: Canvas, w: Float, h: Float, t: Float) {
            canvas.drawColor(Color.rgb(8, 8, 12))
            val bmp = baseBitmap ?: return

            val bw = bmp.width.toFloat()
            val bh = bmp.height.toFloat()
            val baseScale = maxOf(w / bw, h / bh)
            // Subtle breathing zoom (disabled in Battery Saver).
            val breath = if (isPowerSave) 1.01f else 1.025f + 0.015f * sin(t * 0.45f)
            val drawW = bw * baseScale * breath
            val drawH = bh * baseScale * breath
            val driftX = if (isPowerSave) 0f else sin(t * 0.28f) * (w * 0.012f)
            val driftY = if (isPowerSave) 0f else cos(t * 0.21f) * (h * 0.008f)

            val left = (w - drawW) / 2f + driftX
            val top = (h - drawH) / 2f + driftY
            destRect.set(left, top, left + drawW, top + drawH)
            canvas.drawBitmap(bmp, null, destRect, bitmapPaint)

            // Subtle dark vignette for icon readability and depth.
            effectPaint.shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.argb(92, 5, 5, 9),
                    Color.argb(18, 5, 5, 9),
                    Color.argb(46, 5, 5, 9),
                    Color.argb(165, 5, 5, 9)
                ),
                floatArrayOf(0f, 0.25f, 0.68f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, effectPaint)
            effectPaint.shader = null
        }

        private fun drawAtmosphericHaze(canvas: Canvas, w: Float, h: Float, t: Float) {
            val pulse = 0.22f + 0.12f * (0.5f + 0.5f * sin(t * 0.9f))
            val alpha = (pulse * 255f).toInt().coerceIn(0, 95)
            val centerX = w * (0.5f + 0.06f * sin(t * 0.35f))
            val centerY = h * when (spec.effect) {
                LiveWallpaperEffect.KURAMA_EMBERS -> 0.72f
                LiveWallpaperEffect.ITACHI_CROWS -> 0.34f
                LiveWallpaperEffect.MINATO_FLASH -> 0.38f
                else -> 0.56f
            }
            val colorWithAlpha = Color.argb(
                alpha,
                Color.red(spec.hazeHex),
                Color.green(spec.hazeHex),
                Color.blue(spec.hazeHex)
            )
            effectPaint.shader = RadialGradient(
                centerX,
                centerY,
                maxOf(w, h) * 0.55f,
                intArrayOf(colorWithAlpha, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, effectPaint)
            effectPaint.shader = null
        }

        private fun drawCharacterEffect(
            canvas: Canvas,
            w: Float,
            h: Float,
            t: Float,
            dtSec: Float
        ) {
            val count = if (isPowerSave) SAVER_PARTICLES else MAX_PARTICLES
            when (spec.effect) {
                LiveWallpaperEffect.SAGE_PARTICLES -> drawParticles(canvas, w, h, t, dtSec, count, driftUp = true)
                LiveWallpaperEffect.KURAMA_EMBERS -> {
                    drawParticles(canvas, w, h, t, dtSec, count, driftUp = true, warmEmber = true)
                }
                LiveWallpaperEffect.ITACHI_CROWS -> {
                    drawSharinganRing(canvas, w, h, t)
                    drawCrows(canvas, w, h, t, if (isPowerSave) 3 else 6)
                    drawParticles(canvas, w, h, t, dtSec, count / 2, driftUp = false)
                }
                LiveWallpaperEffect.MINATO_FLASH -> {
                    drawFlashStreaks(canvas, w, h, dtSec, if (isPowerSave) 2 else 5)
                    drawParticles(canvas, w, h, t, dtSec, count, driftUp = true)
                }
                LiveWallpaperEffect.SASUKE_CHIDORI -> {
                    drawLightningArcs(canvas, w, h, t, isPowerSave)
                    drawParticles(canvas, w, h, t, dtSec, count, driftUp = true)
                }
                LiveWallpaperEffect.JIRAIYA_MIST -> {
                    drawMistBands(canvas, w, h, t)
                    drawParticles(canvas, w, h, t, dtSec, count, driftUp = true)
                }
                LiveWallpaperEffect.KAKASHI_RAIKIRI -> {
                    drawLightningArcs(canvas, w, h, t, isPowerSave, coolerArcs = true)
                    drawParticles(canvas, w, h, t, dtSec, count, driftUp = true)
                }
            }
        }

        private fun drawParticles(
            canvas: Canvas,
            w: Float,
            h: Float,
            t: Float,
            dtSec: Float,
            count: Int,
            driftUp: Boolean,
            warmEmber: Boolean = false
        ) {
            for (i in 0 until minOf(count, particles.size)) {
                val p = particles[i]
                p.y += (if (driftUp) -1f else 1f) * p.speedY * dtSec
                p.x += p.speedX * dtSec + sin(t * 1.1f + p.phase) * 0.004f * dtSec
                if (p.y < -0.04f) {
                    p.y = 1.04f
                    p.x = random.nextFloat()
                } else if (p.y > 1.04f) {
                    p.y = -0.04f
                    p.x = random.nextFloat()
                }
                if (p.x < -0.04f) p.x = 1.04f
                if (p.x > 1.04f) p.x = -0.04f

                val twinkle = 0.55f + 0.45f * sin(t * 2.2f + p.phase)
                val baseColor = if (i % 3 == 0) spec.secondaryHex else spec.primaryHex
                val a = (p.alpha * twinkle * 255f).toInt().coerceIn(0, 220)
                val r = p.radius * (if (warmEmber) 1.15f else 1.0f)

                effectPaint.color = Color.argb(
                    (a * 0.35f).toInt(),
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
                )
                canvas.drawCircle(p.x * w, p.y * h, r * 2.4f, effectPaint)

                effectPaint.color = Color.argb(
                    a,
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
                )
                canvas.drawCircle(p.x * w, p.y * h, r, effectPaint)
            }
        }

        private fun drawSharinganRing(canvas: Canvas, w: Float, h: Float, t: Float) {
            val cx = w * 0.5f
            val cy = h * 0.33f
            val radius = minOf(w, h) * 0.24f
            val pulse = 0.16f + 0.08f * sin(t * 1.4f)
            strokePaint.strokeWidth = 2.5f
            strokePaint.color = Color.argb(
                (pulse * 255f).toInt(),
                Color.red(spec.primaryHex),
                Color.green(spec.primaryHex),
                Color.blue(spec.primaryHex)
            )
            canvas.drawCircle(cx, cy, radius, strokePaint)
            canvas.drawCircle(cx, cy, radius * 0.86f, strokePaint)
        }

        private fun drawCrows(canvas: Canvas, w: Float, h: Float, t: Float, crowCount: Int) {
            strokePaint.strokeWidth = 3.2f
            strokePaint.color = Color.argb(175, 16, 12, 18)
            for (i in 0 until crowCount) {
                val progress = ((t * (0.045f + i * 0.011f) + i * 0.19f) % 1.24f) - 0.12f
                val cx = w * progress
                val cy = h * (0.18f + (i % 4) * 0.12f) + sin(t * 1.8f + i) * 18f
                val wing = (12f + (i % 3) * 4f) * (0.75f + 0.25f * sin(t * 6.5f + i * 1.7f))
                val flap = sin(t * 6.5f + i * 1.7f) * 9f

                path.reset()
                path.moveTo(cx - wing, cy + flap)
                path.quadTo(cx - wing * 0.45f, cy - 8f, cx, cy)
                path.quadTo(cx + wing * 0.45f, cy - 8f, cx + wing, cy + flap)
                canvas.drawPath(path, strokePaint)
            }
        }

        private fun drawFlashStreaks(canvas: Canvas, w: Float, h: Float, dtSec: Float, count: Int) {
            for (i in 0 until minOf(count, streaks.size)) {
                val s = streaks[i]
                s.life += s.speed * dtSec
                if (s.life > 1f) {
                    s.life = 0f
                    s.x = random.nextFloat() * 0.8f + 0.1f
                    s.y = random.nextFloat() * 0.7f + 0.15f
                    s.angleRad = -0.7f + random.nextFloat() * 1.4f
                }
                val alpha = (sin(s.life * PI).toFloat() * 125f).toInt().coerceIn(0, 125)
                val sx = s.x * w
                val sy = s.y * h
                val len = s.length * w
                val ex = sx + cos(s.angleRad) * len
                val ey = sy + sin(s.angleRad) * len

                strokePaint.strokeWidth = 3f
                strokePaint.color = Color.argb(
                    alpha,
                    Color.red(spec.primaryHex),
                    Color.green(spec.primaryHex),
                    Color.blue(spec.primaryHex)
                )
                canvas.drawLine(sx, sy, ex, ey, strokePaint)
            }
        }

        private fun drawLightningArcs(
            canvas: Canvas,
            w: Float,
            h: Float,
            t: Float,
            saver: Boolean,
            coolerArcs: Boolean = false
        ) {
            val gate = sin(t * (if (saver) 1.3f else 3.2f))
            if (gate < 0.25f) return

            val intensity = ((gate - 0.25f) / 0.75f).coerceIn(0f, 1f)
            val arcColor = if (coolerArcs) spec.primaryHex else spec.secondaryHex
            val alpha = (intensity * 155f).toInt().coerceIn(0, 155)
            val seed = (t * (if (saver) 3f else 10f)).toInt()
            val arcRandom = Random(seed * 31 + spec.wallpaperId.hashCode())

            strokePaint.strokeWidth = 2.6f
            strokePaint.color = Color.argb(
                alpha,
                Color.red(arcColor),
                Color.green(arcColor),
                Color.blue(arcColor)
            )

            val arcs = if (saver) 1 else 2
            for (a in 0 until arcs) {
                var px = w * (0.22f + arcRandom.nextFloat() * 0.56f)
                var py = h * (0.28f + arcRandom.nextFloat() * 0.25f)
                path.reset()
                path.moveTo(px, py)
                for (step in 0 until 5) {
                    px += (arcRandom.nextFloat() - 0.5f) * w * 0.16f
                    py += h * (0.04f + arcRandom.nextFloat() * 0.05f)
                    path.lineTo(px, py)
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        private fun drawMistBands(canvas: Canvas, w: Float, h: Float, t: Float) {
            for (i in 0 until 2) {
                val cy = h * (0.62f + i * 0.18f) + sin(t * 0.45f + i * 2.1f) * 22f
                val alpha = (34 + 14 * sin(t * 0.7f + i)).toInt().coerceIn(0, 60)
                effectPaint.shader = LinearGradient(
                    0f, cy - 90f, 0f, cy + 90f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb(
                            alpha,
                            Color.red(spec.secondaryHex),
                            Color.green(spec.secondaryHex),
                            Color.blue(spec.secondaryHex)
                        ),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, cy - 90f, w, cy + 90f, effectPaint)
            }
            effectPaint.shader = null
        }
    }
}
