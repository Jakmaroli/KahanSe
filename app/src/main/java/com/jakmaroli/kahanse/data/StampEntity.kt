package com.jakmaroli.kahanse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One disclosure the user logged: a place where they gave their number, and when.
 * Friday's leak guess reads [givenAt] to score how soon a spam call followed,
 * so it is a real epoch timestamp, not a formatted date. [place] is free text
 * (you often don't know the brand code at a billing counter); [brand] is the
 * matched company code when known, null otherwise. [source] records the route
 * ("tile" or "app") so the demo can show the tile path specifically.
 */
@Entity(tableName = "stamps")
data class StampEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val place: String,
    val brand: String?,
    val givenAt: Long,
    val source: String
)
