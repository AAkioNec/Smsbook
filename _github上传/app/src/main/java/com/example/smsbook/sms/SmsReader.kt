package com.example.smsbook.sms

import android.content.Context
import android.provider.Telephony

object SmsReader {

    /** 读取收件箱里 date >= startTime 的短信，按时间升序返回。 */
    fun read(context: Context, startTime: Long): List<SmsRecord> {
        val result = mutableListOf<SmsRecord>()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val selection = "${Telephony.Sms.DATE} >= ?"
        val selectionArgs = arrayOf(startTime.toString())

        runCatching {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${Telephony.Sms.DATE} ASC"
            )
        }.getOrNull()?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
            while (cursor.moveToNext()) {
                result.add(
                    SmsRecord(
                        id = cursor.getLong(idIdx),
                        address = cursor.getString(addrIdx) ?: "",
                        body = cursor.getString(bodyIdx) ?: "",
                        date = cursor.getLong(dateIdx)
                    )
                )
            }
        }
        return result
    }
}
