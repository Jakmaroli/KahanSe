package com.jakmaroli.kahanse.data

import android.content.Context
import android.provider.Telephony

object SmsReader {

    fun readSenders(context: Context): List<ParsedSender> {
        val senders = linkedSetOf<String>()
        context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS),
            null,
            null,
            null
        )?.use { cursor ->
            val col = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            while (cursor.moveToNext()) {
                cursor.getString(col)?.takeIf { it.isNotBlank() }?.let { senders.add(it) }
            }
        }
        return senders.map { SenderHeader.parse(it) }
    }
}
