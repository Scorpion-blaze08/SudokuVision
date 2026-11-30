package com.sudoku.vision.util

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageUtils {

    fun createImageFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir("Pictures") ?: context.cacheDir
        storageDir.mkdirs()
        return File.createTempFile("SUDOKU_${timeStamp}_", ".jpg", storageDir)
    }

    fun uriToBase64(context: Context, uri: Uri): String {
        val bitmap = loadBitmap(context, uri)
        val scaled = scaleBitmap(bitmap, 1024)
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    fun getMimeType(context: Context, uri: Uri): String {
        val cr: ContentResolver = context.contentResolver
        return cr.getType(uri) ?: "image/jpeg"
    }

    private fun loadBitmap(context: Context, uri: Uri): Bitmap {
        val input = context.contentResolver.openInputStream(uri)
        return BitmapFactory.decodeStream(input) ?: throw Exception("Impossibile caricare l'immagine")
    }

    private fun scaleBitmap(bitmap: Bitmap, maxSize: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxSize && h <= maxSize) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val (newW, newH) = if (w > h) {
            maxSize to (maxSize / ratio).toInt()
        } else {
            (maxSize * ratio).toInt() to maxSize
        }
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
