package com.jakmaroli.kahanse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "senders")
data class SenderEntity(
    @PrimaryKey val raw: String,
    val brand: String?,
    val type: String,
    val isShortcode: Boolean,
    val isPhoneNumber: Boolean,
    val messageCount: Int,
    val firstSeen: Long,
    val lastSeen: Long
)
