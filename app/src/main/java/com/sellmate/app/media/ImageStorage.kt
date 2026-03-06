package com.sellmate.app.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object ImageStorage {

    fun createCameraTempUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera_temp").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun compressToAppStorage(
        context: Context,
        sourceUri: Uri,
        maxSizePx: Int = 1600,
        quality: Int = 82
    ): String = withContext(Dispatchers.IO) {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(sourceUri).use { input ->
            BitmapFactory.decodeStream(input, null, options)
        }

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            error("Image invalide")
        }

        val sample = calculateInSampleSize(options.outWidth, options.outHeight, maxSizePx)
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = context.contentResolver.openInputStream(sourceUri).use { input ->
            BitmapFactory.decodeStream(input, null, decodeOptions)
        } ?: error("Impossible de décoder l'image")
        val orientedBitmap = context.contentResolver.openInputStream(sourceUri).use { input ->
            if (input == null) bitmap else applyExifOrientation(bitmap, input)
        }

        val outputDir = File(context.filesDir, "photos").apply { mkdirs() }
        val outputFile = File(outputDir, "photo_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")

        FileOutputStream(outputFile).use { fos ->
            orientedBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, quality, fos)
            fos.flush()
        }
        orientedBitmap.recycle()

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outputFile
        ).toString()
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxSizePx: Int): Int {
        var sample = 1
        var currentWidth = width
        var currentHeight = height
        while (currentWidth > maxSizePx || currentHeight > maxSizePx) {
            currentWidth /= 2
            currentHeight /= 2
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private fun applyExifOrientation(bitmap: Bitmap, input: InputStream): Bitmap {
        val orientation = runCatching {
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    postRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    postRotate(-90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                else -> Unit
            }
        }

        if (matrix.isIdentity) return bitmap

        return runCatching {
            val transformed = Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )
            if (transformed != bitmap) {
                bitmap.recycle()
            }
            transformed
        }.getOrElse { bitmap }
    }
}
