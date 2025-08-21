package com.jetbrains.spacetutorial.data

import com.example.simpletmdbapp2.data.SharedPreferenceRepository
import com.jetbrains.spacetutorial.data.service.ConfigurationService
import com.jetbrains.spacetutorial.domain.CommonConfigurationRepository
import com.jetbrains.spacetutorial.entities.ConfigurationEntity
import com.jetbrains.spacetutorial.kotinext.safe
import com.jetbrains.spacetutorial.model.Configuration
import com.jetbrains.spacetutorial.model.ImageSize
import com.jetbrains.spacetutorial.model.PickingSize
import kotlinx.serialization.json.Json

class CommonConfigurationRepositoryImpl(
    val service: ConfigurationService,
    val sharedPreferenceRepository: SharedPreferenceRepository,
): CommonConfigurationRepository {

    companion object {
        const val KEY_CACHE_CONFIG = "key_config"
    }
    private var cachedConfiguration: Configuration? = null


    override suspend fun loadAndSaveConfiguration(reload: Boolean) {
        try {
            val cached = if (!reload) retrieveConfigFromCache() else null
            val config = cached ?: service.getConfiguration().apply {
                cacheConfig(this)
            }
            cachedConfiguration = createConfiguration(config)
        } catch (e: Exception) {
            throw e
        }
    }
    private fun cacheConfig(configuration: ConfigurationEntity) {
        try {
            val data = Json.encodeToString(ConfigurationEntity.serializer(), configuration)
            sharedPreferenceRepository.saveString(KEY_CACHE_CONFIG, data)
        } catch (e: Exception) {
            throw e
        }
    }

    private fun retrieveConfigFromCache(): ConfigurationEntity? {
        try {
            val stringData = sharedPreferenceRepository.getString(KEY_CACHE_CONFIG).safe()
            val config = Json.decodeFromString<ConfigurationEntity>(stringData)
            return config
        } catch (e: Exception) {
            return null
        }
    }

    override fun getCachedConfiguration(): Configuration {
        return cachedConfiguration ?: throw NullPointerException()
    }

    private fun createConfiguration(configurationEntity: ConfigurationEntity): Configuration {
        return Configuration(
            imageBase = configurationEntity.imageConfiguration.secureBaseUrl ?: configurationEntity.imageConfiguration.baseUrl.safe(),
            posterSize = "",
            profileSizes = createImageSizes(configurationEntity.imageConfiguration.profileSizes),
            movieSizes = createImageSizes(configurationEntity.imageConfiguration.posterSizes)
        )
    }

    private fun createImageSizes(listSizes: List<String>): List<ImageSize> {
        val smallest = listSizes.sortedBy {
            val valueString = it.drop(0)
            valueString.toLongOrNull() ?: -1
        }.firstOrNull { it != "original" }
        return listSizes.mapNotNull { v ->
            val pickingSize = if (v == "original") {
                PickingSize.ORIGINAL
            } else if (v == smallest) {
                PickingSize.S_SMALLEST
            } else if (v.contains(PickingSize.S_500.value)) {
                PickingSize.S_500
            } else if (v.contains(PickingSize.S_700.value)) {
                PickingSize.S_700
            } else {
                PickingSize.S_SMALLEST.takeIf { v == smallest }
            }
            if (pickingSize != null) ImageSize(value = v, pickingSize) else null
        }.distinctBy { it.pickingSize }
    }
}