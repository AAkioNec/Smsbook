package com.example.smsbook.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object ShareHelper {

    const val AUTHORITY = "com.example.smsbook.fileprovider"

    /** 优先直接跳微信转发界面，微信不可用则退回系统分享面板。 */
    fun shareFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, AUTHORITY, file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val toWeChat = Intent(send).apply { setPackage("com.tencent.mm") }
        val success = runCatching { context.startActivity(toWeChat) }.isSuccess
        if (!success) {
            context.startActivity(Intent.createChooser(send, "分享账单"))
        }
    }
}
