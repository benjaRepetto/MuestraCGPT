package com.example.nutriapp.ui

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

fun createImageUri(context: Context): Uri {
    val dir = File(context.filesDir, "pictures").apply { mkdirs() }
    val name = "IMG_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        .format(System.currentTimeMillis()) + ".jpg"
    val file = File(dir, name)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
