package com.jetbrains.simpletmdb.di

import com.jetbrains.simpletmdb.feature.activity.MainViewModel
import com.example.simpletmdbapp2.android.feature.detail.DetailScreenViewModel
import com.jetbrains.spacetutorial.domain.MovieMapperImp
import com.jetbrains.spacetutorial.domain.MovieEntityMapper
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {

    single<MovieEntityMapper> {
        MovieMapperImp(get())
    }

    viewModel { MainViewModel(
        sdk = get(),
        preferenceRepository = get() )
    }

    viewModelOf(::DetailScreenViewModel)
}