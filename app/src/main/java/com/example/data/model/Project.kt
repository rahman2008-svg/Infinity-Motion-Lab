package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val scriptText: String,
    val backgroundType: String = "Neon Grid",
    val backgroundColorHex: String = "#1A1A24",
    val avatarOneConfigJson: String = "",
    val avatarTwoConfigJson: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
