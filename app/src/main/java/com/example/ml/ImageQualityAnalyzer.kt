package com.example.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.example.domain.model.ImageIssue
import com.example.domain.model.ImageQualityReport
import kotlin.math.abs
import kotlin.math.max

/**
 * Real on-device image loading, EXIF rotation correction, quality inspection
 * (low-light, glare, blur), and optional contrast preprocessing for dense labels.
 */
object ImageQualityAnalyzer {

    private const val MAX_DECODE_DIMENSION = 1600
    private const val SAMPLE_SIZE = 120

    fun analyze(bitmap: Bitmap): ImageQualityReport {
        val scaled = Bitmap.createScaledBitmap(bitmap, SAMPLE_SIZE, SAMPLE_SIZE, true)
        val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
        scaled.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)
        if (scaled != bitmap) scaled.recycle()

        var luminanceSum = 0.0
        var glareCount = 0
        val lumGrid = FloatArray(SAMPLE_SIZE * SAMPLE_SIZE)

        for (i in pixels.indices) {
            val p = pixels[i]
            val r = Color.red(p)
            val g = Color.green(p)
            val b = Color.blue(p)
            val lum = (0.299f * r + 0.587f * g + 0.114f * b)
            lumGrid[i] = lum
            luminanceSum += lum
            if (lum > 246f) {
                glareCount++
            }
        }

        val avgBrightness = (luminanceSum / pixels.size / 255.0).toFloat()
        val glareRatio = glareCount.toFloat() / pixels.size

        // Approximate sharpness via average gradient magnitude
        var gradSum = 0.0
        var gradCount = 0
        for (y in 1 until SAMPLE_SIZE - 1) {
            for (x in 1 until SAMPLE_SIZE - 1) {
                val idx = y * SAMPLE_SIZE + x
                val gx = abs(lumGrid[idx + 1] - lumGrid[idx - 1])
                val gy = abs(lumGrid[idx + SAMPLE_SIZE] - lumGrid[idx - SAMPLE_SIZE])
                gradSum += (gx + gy)
                gradCount++
            }
        }
        val sharpnessScore = if (gradCount > 0) (gradSum / gradCount).toFloat() else 0f

        val issues = mutableListOf<ImageIssue>()
        if (avgBrightness < 0.22f) issues.add(ImageIssue.LOW_LIGHT)
        if (glareRatio > 0.18f) issues.add(ImageIssue.HIGH_GLARE)
        if (sharpnessScore < 10.5f && avgBrightness >= 0.22f) issues.add(ImageIssue.BLURRY)

        return ImageQualityReport(
            brightness = avgBrightness,
            glareRatio = glareRatio,
            sharpnessScore = sharpnessScore,
            issues = issues,
        )
    }

    /**
     * Enhances legibility on glossy, low-contrast, or colored medicine/food packaging
     * using grayscale conversion + gentle contrast expansion.
     */
    fun enhanceContrastForOcr(source: Bitmap): Bitmap {
        val output = Bitmap.createBitmap(
            source.width,
            source.height,
            Bitmap.Config.ARGB_8888,
        )
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val gray = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 1.38f
        val offset = (-0.5f * contrast + 0.5f) * 255f
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, offset,
                0f, contrast, 0f, 0f, offset,
                0f, 0f, contrast, 0f, offset,
                0f, 0f, 0f, 1f, 0f,
            )
        )
        gray.postConcat(contrastMatrix)
        paint.colorFilter = ColorMatrixColorFilter(gray)
        canvas.drawBitmap(source, 0f, 0f, paint)
        return output
    }

    fun rotateBitmapIfNeeded(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        val normalized = ((rotationDegrees % 360) + 360) % 360
        if (normalized == 0) return bitmap
        val matrix = Matrix().apply { postRotate(normalized.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Safely decodes a Photo Picker URI into a bounded, EXIF-upright Bitmap.
     */
    fun decodeUriToBitmap(context: Context, uri: Uri): Bitmap? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val maxSide = max(boundsOptions.outWidth, boundsOptions.outHeight)
        if (maxSide <= 0) return null

        var sampleSize = 1
        while (maxSide / sampleSize > MAX_DECODE_DIMENSION) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val orientationDegrees = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            } ?: 0
        } catch (_: Exception) {
            0
        }

        return rotateBitmapIfNeeded(rawBitmap, orientationDegrees).also { rotated ->
            if (rotated !== rawBitmap) rawBitmap.recycle()
        }
    }
}
