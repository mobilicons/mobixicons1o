package com.mobixicons.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import kotlin.math.min

object ImageProcessor {

    fun loadBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri).use {
                BitmapFactory.decodeStream(it)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun resize(bitmap: Bitmap, size: Int): Bitmap {
        return Bitmap.createScaledBitmap(bitmap, size, size, true)
    }

    fun rounded(bitmap: Bitmap, radius: Float): Bitmap {
        val output = Bitmap.createBitmap(
            bitmap.width,
            bitmap.height,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = RectF(
            0f, 0f,
            bitmap.width.toFloat(),
            bitmap.height.toFloat()
        )

        canvas.drawRoundRect(rect, radius, radius, paint)
        paint.xfermode = android.graphics.PorterDuffXfermode(
            android.graphics.PorterDuff.Mode.SRC_IN
        )
        canvas.drawBitmap(bitmap, null, rect, paint)
        paint.xfermode = null

        return output
    }

    fun cropSquare(bitmap: Bitmap): Bitmap {
        val size = min(bitmap.width, bitmap.height)
        val left = (bitmap.width - size) / 2
        val top = (bitmap.height - size) / 2

        return Bitmap.createBitmap(
            bitmap,
            left,
            top,
            size,
            size
        )
    }

    fun addFrame(
        bitmap: Bitmap,
        frameColor: Int,
        frameWidth: Float
    ): Bitmap {
        val output = Bitmap.createBitmap(
            bitmap.width,
            bitmap.height,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(output)
        canvas.drawColor(frameColor)

        val inset = frameWidth.coerceAtLeast(0f)
        val rect = RectF(
            inset,
            inset,
            bitmap.width - inset,
            bitmap.height - inset
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(bitmap, null, rect, paint)

        return output
    }
}
