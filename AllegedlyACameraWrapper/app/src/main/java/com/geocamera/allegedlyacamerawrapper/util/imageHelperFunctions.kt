package com.geocamera.allegedlyacamerawrapper.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun createImageUri(context: Context): Uri {
    val directory = File(context.filesDir, "photos").apply {
        if (!exists()) mkdirs()
    }
    val file = File(directory, "photo_${System.currentTimeMillis()}.jpg")
    val authority = "${context.packageName}.fileprovider"

    return FileProvider.getUriForFile(context, authority, file)
}