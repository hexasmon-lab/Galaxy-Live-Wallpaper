
package com.example.galaxylivewallpaper

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.sin
import kotlin.math.cos

private data class GalaxyStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float
)

class GalaxyWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = GalaxyEngine()

    private inner class GalaxyEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        private var space: Bitmap? = null
        private var light: Bitmap? = null
        private var flare: Bitmap? = null
        private var glow: Bitmap? = null
        private var frame = 0L
        private var visible = false

        private val stars = List(95) { i ->
            GalaxyStar(
                ((i * 73 + 19) % 997) / 997f,
                ((i * 139 + 47) % 991) / 991f,
                0.45f + ((i * 17) % 13) / 10f,
                i * 0.71f
            )
        }

        private val drawRunner = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) handler.postDelayed(this, 33L)
            }
        }

        init {
            space = BitmapFactory.decodeResource(resources, R.drawable.space)
            light = BitmapFactory.decodeResource(resources, R.drawable.light1)
            flare = BitmapFactory.decodeResource(resources, R.drawable.flares)
            glow = BitmapFactory.decodeResource(resources, R.drawable.glow)
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            handler.removeCallbacks(drawRunner)
            if (visible) handler.post(drawRunner)
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawRunner)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunner)
            space?.recycle()
            light?.recycle()
            flare?.recycle()
            glow?.recycle()
            space = null
            light = null
            flare = null
            glow = null
            super.onDestroy()
        }

        private fun drawFrame() {
            val holder = surfaceHolder
            var canvas: Canvas? = null

            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val w = canvas.width.toFloat()
                    val h = canvas.height.toFloat()

                    if (w <= 0f || h <= 0f) return

                    val t = frame / 30.0
                    canvas.drawColor(0xFF000008.toInt())

                    // Background movement
                    canvas.save()
                    canvas.translate(
                        (sin(t * 0.13) * w * 0.012).toFloat(),
                        (cos(t * 0.11) * h * 0.010).toFloat()
                    )
                    drawCover(canvas, space, w, h, paint)
                    canvas.restore()

                    // Twinkling stars
                    for (star in stars) {
                        val twinkle = (
                            0.20 + 0.80 *
                            (0.5 + 0.5 * sin(t * 1.15 + star.phase))
                        ).toFloat()

                        starPaint.color = 0xFFFFFFFF.toInt()
                        starPaint.alpha = (twinkle * 190f).toInt()

                        canvas.drawCircle(
                            star.x * w,
                            star.y * h,
                            star.radius,
                            starPaint
                        )
                    }

                    // Moving nebula light
                    val pulse = (
                        0.78 + 0.16 *
                        (0.5 + 0.5 * sin(t * 0.55))
                    ).toFloat()

                    paint.alpha = (pulse * 255f).toInt().coerceIn(0, 255)

                    canvas.save()
                    canvas.translate(
                        (sin(t * 0.17) * w * 0.009).toFloat(),
                        (cos(t * 0.14) * h * 0.008).toFloat()
                    )
                    drawCover(canvas, light, w, h, paint)
                    canvas.restore()
                    paint.alpha = 255

                    // Moving lens flare
                    val flareBitmap = flare

                    if (flareBitmap != null && !flareBitmap.isRecycled) {
                        val fw = w * (
                            0.70f + 0.025f * sin(t * 0.38).toFloat()
                        )
                        val fh = fw * flareBitmap.height /
                            flareBitmap.width.toFloat()

                        val left = (w - fw) * 0.5f
                        val top = h * 0.48f - fh * 0.5f

                        paint.alpha = (
                            82 + 22 * (0.5 + 0.5 * sin(t * 0.7))
                        ).toInt()

                        canvas.save()
                        canvas.rotate(
                            (sin(t * 0.16) * 1.4).toFloat(),
                            w * 0.5f,
                            h * 0.48f
                        )

                        canvas.drawBitmap(
                            flareBitmap,
                            null,
                            Rect(
                                left.toInt(),
                                top.toInt(),
                                (left + fw).toInt(),
                                (top + fh).toInt()
                            ),
                            paint
                        )
                        canvas.restore()
                        paint.alpha = 255
                    }

                    // Pulsating central glow
                    val glowBitmap = glow

                    if (glowBitmap != null && !glowBitmap.isRecycled) {
                        val gw = w * (
                            0.40f + 0.025f * sin(t * 0.42).toFloat()
                        )
                        val gh = gw * glowBitmap.height /
                            glowBitmap.width.toFloat()

                        val cx = w * 0.55f +
                            (sin(t * 0.22) * w * 0.018).toFloat()

                        val cy = h * 0.53f +
                            (cos(t * 0.19) * h * 0.014).toFloat()

                        val left = cx - gw * 0.5f
                        val top = cy - gh * 0.5f

                        paint.alpha = (
                            62 + 28 * (0.5 + 0.5 * sin(t * 0.6))
                        ).toInt()

                        canvas.drawBitmap(
                            glowBitmap,
                            null,
                            Rect(
                                left.toInt(),
                                top.toInt(),
                                (left + gw).toInt(),
                                (top + gh).toInt()
                            ),
                            paint
                        )
                        paint.alpha = 255
                    }

                    frame++
                }
            } catch (_: Exception) {
                // Keep wallpaper service alive
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {
                    }
                }
            }
        }

        private fun drawCover(
            canvas: Canvas,
            bitmap: Bitmap?,
            width: Float,
            height: Float,
            p: Paint
        ) {
            if (bitmap == null || bitmap.isRecycled ||
                bitmap.width <= 0 || bitmap.height <= 0
            ) return

            val scale = maxOf(
                width / bitmap.width,
                height / bitmap.height
            )

            val drawWidth = bitmap.width * scale
            val drawHeight = bitmap.height * scale
            val left = (width - drawWidth) / 2f
            val top = (height - drawHeight) / 2f

            canvas.drawBitmap(
                bitmap,
                null,
                Rect(
                    left.toInt(),
                    top.toInt(),
                    (left + drawWidth).toInt(),
                    (top + drawHeight).toInt()
                ),
                p
            )
        }
    }
}
