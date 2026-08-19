package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val slideCount: Int,
    val slidesJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)
