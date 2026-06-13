package com.ourapp.unievents.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: Date,
    val time: String,
    val location: String,
    val categoryName: String,
    val speaker: String,
    // FIX 3: imageUrl ajouté pour correspondre à l'UI Figma + support Coil
    // @ColumnInfo(defaultValue = "") garantit que les anciens enregistrements
    // sans imageUrl reçoivent "" plutôt que NULL (important pour la migration)
    @ColumnInfo(defaultValue = "") val imageUrl: String = ""
)