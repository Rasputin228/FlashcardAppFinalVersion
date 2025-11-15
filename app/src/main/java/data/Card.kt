package com.example.flashcardapp.data
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cards")
data class Card(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val frontText: String,
    val backText: String,
    val imageUri: String? = null,
    val creationDate: Long = System.currentTimeMillis()
)