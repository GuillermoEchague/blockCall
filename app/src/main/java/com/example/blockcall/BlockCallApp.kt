package com.example.blockcall

import android.app.Application
import com.example.blockcall.data.AppDatabase

class BlockCallApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
