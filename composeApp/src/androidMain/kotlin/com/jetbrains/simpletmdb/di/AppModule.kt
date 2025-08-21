package com.jetbrains.simpletmdb.di


import com.example.simpletmdbapp2.data.service.SharePreferenceManager
import com.jetbrains.simpletmdb.appdata.PreferenceManager
import com.jetbrains.spacetutorial.cache.AndroidDatabaseDriverFactory
import com.jetbrains.spacetutorial.cache.DatabaseDriverFactory
import com.jetbrains.spacetutorial.data.service.ServiceConstants
import com.jetbrains.spacetutorial.network.NetworkConfiguration
import com.jetbrains.spacetutorial.network.TMDBClient
import com.jetbrains.spacetutorial.sdk.TMDBSimpleSDK
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single<NetworkConfiguration> { NetworkConfiguration() }
    single<TMDBClient> { TMDBClient(get()) }

    single<TMDBSimpleSDK> {
        TMDBSimpleSDK(get(), get())
    }

    single<DatabaseDriverFactory> {
        AndroidDatabaseDriverFactory(androidContext())
    }

    single<SharePreferenceManager>() { PreferenceManager(androidContext()) }
}

