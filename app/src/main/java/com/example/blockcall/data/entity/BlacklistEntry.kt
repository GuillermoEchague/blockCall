package com.example.blockcall.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blacklist")
data class BlacklistEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String, // Can be a full number or a prefix
    val isPrefix: Boolean = false
)
