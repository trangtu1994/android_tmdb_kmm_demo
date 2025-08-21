package com.jetbrains.spacetutorial.cache

import com.example.simpletmdbapp2.data.service.SharePreferenceManager

class IOSKeychangeManager: SharePreferenceManager {
    override fun save(key: String, data: Any) {

    }

    override fun getString(key: String): String? {
        return null
    }

    override fun getInt(key: String): Int {
        return 0
    }

    override fun getLong(key: String): Long {
        return 0
    }
}