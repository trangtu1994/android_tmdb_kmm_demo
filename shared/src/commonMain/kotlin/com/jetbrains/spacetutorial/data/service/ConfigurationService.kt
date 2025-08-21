package com.jetbrains.spacetutorial.data.service

import com.jetbrains.spacetutorial.data.service.ServiceConstants.COMMON_CONFIG
import com.jetbrains.spacetutorial.entities.ConfigurationEntity
import com.jetbrains.spacetutorial.network.TMDBClient
import io.ktor.client.call.body
import io.ktor.client.request.get

interface ConfigurationService {
    suspend fun getConfiguration() : ConfigurationEntity
}

class ConfigurationServiceImpl (
    val tmdbClient: TMDBClient
): ConfigurationService {

    override suspend fun getConfiguration(): ConfigurationEntity {
        return  tmdbClient.httpClient.get(COMMON_CONFIG).body()
    }
}