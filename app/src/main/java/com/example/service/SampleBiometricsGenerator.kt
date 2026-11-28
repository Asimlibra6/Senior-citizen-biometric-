package com.example.service

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.model.FingerId
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

object SampleBiometricsGenerator {

  /**
   * Generates a realistic senior fingerprint bitmap featuring subtle faded ridges and dry-skin
   * micro-cracks so the enhancement engine can visibly demonstrate ridge cleaning and gap repair.
   */
  fun generateSeniorFingerprint(fingerId: FingerId, seedOffset: Int = 0): Bitmap {
    val width = 360
    val height = 440
    val pixels = IntArray(width * height)
    val rand = Random(fingerId.ordinal * 997 + seedOffset * 131)

    val cx = width * (0.48f + (fingerId.ordinal % 3 - 1) * 0.03f)
    val cy = height * (0.46f + (fingerId.ordinal % 2) * 0.03f)
    val freq = 0.34f + (fingerId.ordinal % 4) * 0.015f
    val isThumb = fingerId == FingerId.RIGHT_THUMB || fingerId == FingerId.LEFT_THUMB

    // Pre-generate 3 dry-skin fissure lines
    val cracks =
      List(3) {
        val yBase = height * (0.30f + it * 0.18f)
        val slope = (rand.nextFloat() - 0.5f) * 0.35f
        yBase to slope
      }

    for (y in 0 until height) {
      for (x in 0 until width) {
        val dx = (x - cx) / 118f
        val dy = (y - cy) / 155f
        val dist = hypot(dx, dy)

        // Elliptical finger pad mask
        val padMask = exp(-(dist * dist) * 2.2f)

        // Friction ridge wave pattern (loop / whorl variation per finger)
        val angle = kotlin.math.atan2(dy, dx)
        val ridgePhase =
          if (isThumb) {
            hypot(x - cx, (y - cy) * 0.85f) * freq + sin(angle * 2f) * 1.1f
          } else {
            val warp = sin((x - cx) * 0.022f) * 16f
            hypot((x - cx) * 0.9f, (y - cy + warp) * 0.72f) * freq + cos(angle) * 0.75f
          }

        val ridgeVal = sin(ridgePhase)
        // Senior faint ridge contrast (subtle 22-gray amplitude + noise)
        var lum = 196f - padMask * (36f + ridgeVal * 20f)

        // Add dry skin fissure gaps (bright horizontal/diagonal breaks)
        for ((yBase, slope) in cracks) {
          val crackY = yBase + (x - cx) * slope
          if (kotlin.math.abs(y - crackY) < 2.2f && dist < 0.85f) {
            lum += 32f
          }
        }

        // Gentle dermal sensor grain
        lum += (rand.nextFloat() - 0.5f) * 10f
        val gray = lum.toInt().coerceIn(85, 245)
        pixels[y * width + x] = Color.rgb(gray, gray, gray)
      }
    }

    val bmp = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    // Softly blend edges on canvas
    val canvas = Canvas(bmp)
    val vignette =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(30, 240, 242, 245)
        style = Paint.Style.STROKE
        strokeWidth = 18f
      }
    canvas.drawOval(14f, 14f, width - 14f, height - 14f, vignette)
    return bmp
  }
}
