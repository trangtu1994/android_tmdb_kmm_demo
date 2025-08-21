package com.jetbrains.spacetutorial.domain

import com.jetbrains.spacetutorial.entities.ConfigurationEntity
import com.jetbrains.spacetutorial.model.Configuration

interface CommonConfigurationRepository {

    suspend fun loadAndSaveConfiguration(reload: Boolean)

    fun getCachedConfiguration(): Configuration
}