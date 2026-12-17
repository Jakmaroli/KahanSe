package com.jakmaroli.kahanse.data

import android.content.Context
import android.provider.Telephony
import android.util.Log

object SmsReader {

    fun readSenders(context: Context): List<ParsedSender> {
        Log.e("KahanSe", "reader started")
        val senders = linkedSetOf<String>()
        try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS),
                null,
                null,
                null
            )?.use { cursor ->
                Log.e("KahanSe", "cursor rows = ${cursor.count}")
                val col = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                while (cursor.moveToNext()) {
                    cursor.getString(col)?.takeIf { it.isNotBlank() }?.let { senders.add(it) }
                }
            } ?: Log.e("KahanSe", "cursor was null")
        } catch (e: Exception) {
            Log.e("KahanSe", "SMS query failed", e)
        }
        return senders.map { SenderHeader.parse(it) }
    }
}
