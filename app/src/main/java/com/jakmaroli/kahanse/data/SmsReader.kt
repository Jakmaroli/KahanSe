package com.jakmaroli.kahanse.data

import android.content.Context
import android.provider.Telephony
import android.util.Log

object SmsReader {

    suspend fun readAndPersist(context: Context): Int {
        Log.e("KahanSe", "reader started")
        val aggregates = mutableMapOf<String, Aggregate>()
        try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.DATE),
                null,
                null,
                null
            )?.use { cursor ->
                Log.e("KahanSe", "cursor rows = ${cursor.count}")
                val addrCol = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val dateCol = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)
                while (cursor.moveToNext()) {
                    val address = cursor.getString(addrCol)?.trim()?.uppercase()?.takeIf { it.isNotBlank() } ?: continue
                    val date = cursor.getLong(dateCol)
                    val agg = aggregates.getOrPut(address) { Aggregate(date, date, 0) }
                    agg.count++
                    if (date < agg.firstSeen) agg.firstSeen = date
                    if (date > agg.lastSeen) agg.lastSeen = date
                }
            } ?: Log.e("KahanSe", "cursor was null")
        } catch (e: Exception) {
            Log.e("KahanSe", "SMS query failed", e)
            return 0
        }

        val entities = aggregates.map { (raw, agg) ->
            val parsed = SenderHeader.parse(raw)
            SenderEntity(
                raw = parsed.raw,
                brand = parsed.brand,
                type = parsed.type.name,
                isShortcode = parsed.isShortcode,
                isPhoneNumber = parsed.isPhoneNumber,
                messageCount = agg.count,
                firstSeen = agg.firstSeen,
                lastSeen = agg.lastSeen
            )
        }

        KahanSeDatabase.get(context).senderDao().upsertAll(entities)
        Log.e("KahanSe", "saved ${entities.size} senders")
        return entities.size
    }

    private class Aggregate(var firstSeen: Long, var lastSeen: Long, var count: Int)
}
