package com.au.formpanda.di

import com.au.formpanda.data.UserPreferences
import com.au.formpanda.data.UserPreferencesImplDataStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
fun interface DataModule {

    @Binds
    @Singleton
    fun bindUserPreferences(
        impl: UserPreferencesImplDataStore
    ): UserPreferences
}