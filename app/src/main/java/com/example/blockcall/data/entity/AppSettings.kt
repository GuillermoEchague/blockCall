package com.example.blockcall.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val isBlockingEnabled: Boolean = true,
    val blockPrivateNumbers: Boolean = false
)
