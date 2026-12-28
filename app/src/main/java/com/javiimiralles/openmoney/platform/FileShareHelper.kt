package com.javiimiralles.openmoney.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.nio.charset.StandardCharsets

object FileShareHelper {
    fun shareTextFile(
        context: Context,
        filename: String,
        contents: String,
        mimeType: String,
        dialogTitle: String,
    ) {
        val file = File(context.cacheDir, filename)
        file.writeText(contents, StandardCharsets.UTF_8)
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, dialogTitle)
        if (context !is android.app.Activity) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun readTextFromUri(context: Context, uri: Uri): String? =
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(StandardCharsets.UTF_8).readText()
        }
}
