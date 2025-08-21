package com.jetbrains.spacetutorial.domain

import com.jetbrains.spacetutorial.entities.ConfigurationEntity
import com.jetbrains.spacetutorial.model.Configuration

interface CommonConfigurationRepository {

    suspend fun loadConfiguration() : ConfigurationEntity

    suspend fun loadAndSaveConfiguration()

    fun getCachedConfiguration(): Configuration
}