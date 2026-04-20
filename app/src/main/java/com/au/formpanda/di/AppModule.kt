/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.application.MIGRATION_10_11
import com.au.formpanda.application.MIGRATION_11_12
import com.au.formpanda.application.MIGRATION_12_13
import com.au.formpanda.application.MIGRATION_13_14
import com.au.formpanda.application.MIGRATION_4_5
import com.au.formpanda.application.MIGRATION_5_6
import com.au.formpanda.application.MIGRATION_6_7
import com.au.formpanda.application.MIGRATION_7_8
import com.au.formpanda.application.MIGRATION_8_9
import com.au.formpanda.application.MIGRATION_9_10
import com.au.formpanda.data.roomdb.LoginUserDetailsDao
import com.au.formpanda.utils.Utils.DB_NAME
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context = context, klass = AppDatabase::class.java, name = DB_NAME
        ).addMigrations(
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14,
        ).build()
    }

    @Singleton
    @Provides
    fun provideContext(application: Application): Context = application.applicationContext

    @Provides
    @Singleton
    fun provideLoginUserDetailsDao(appDatabase: AppDatabase): LoginUserDetailsDao {
        return appDatabase.loginUserDAO()
    }
}
