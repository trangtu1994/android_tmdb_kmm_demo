package com.jetbrains.simpletmdb

import android.app.Application
import com.jetbrains.simpletmdb.di.appModule
import com.jetbrains.simpletmdb.di.viewModelModule
import com.example.simpletmdbapp2.di.SharedModuleFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyApplication: Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MyApplication)
            modules(appModule)
            modules(viewModelModule)
            modules(SharedModuleFactory().getSharedAppModules())
        }
    }
}