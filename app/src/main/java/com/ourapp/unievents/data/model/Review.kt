package com.ourapp.unievents.data.model


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventId: Int,
    val rating: Int,
    val comment: String,
    val authorName: String,
    val createdAt: Date = Date()
)