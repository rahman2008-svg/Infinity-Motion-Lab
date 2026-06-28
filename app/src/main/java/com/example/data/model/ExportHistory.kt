package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "export_history")
data class ExportHistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val fileType: String, // "PHOTO" or "VIDEO"
    val resolution: String, // "720p", "1080p", "2K", "4K"
    val frameRate: Int, // 24, 30, 60
    val filePath: String,
    val timestamp: Long = System.currentTimeMillis()
)
