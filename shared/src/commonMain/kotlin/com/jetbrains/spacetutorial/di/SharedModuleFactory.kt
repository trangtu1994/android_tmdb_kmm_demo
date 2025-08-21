package com.example.simpletmdbapp2.di

import com.jetbrains.spacetutorial.di.dataServiceModule
import com.jetbrains.spacetutorial.di.repositoryModule
import org.koin.core.module.Module

class SharedModuleFactory {

    fun getSharedAppModules() : List<Module> {
        return listOf(
            dataServiceModule,
            repositoryModule
        )
    }
}