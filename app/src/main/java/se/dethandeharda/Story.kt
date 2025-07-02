package se.dethandeharda

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class Story(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val date: String, // ISO-format
    val text: String
) 