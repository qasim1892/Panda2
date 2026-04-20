/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.application

import android.app.Application
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.au.formpanda.BuildConfig.POSTHOG_API_KEY
import com.au.formpanda.BuildConfig.POSTHOG_HOST
import com.au.formpanda.utils.Keys.APP_LANGUAGE
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.posthog.android.PostHogAndroid
import com.posthog.android.PostHogAndroidConfig
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class FormPandaApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setMinimumLoggingLevel(Log.DEBUG)
            .setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(APP_LANGUAGE)
        )
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true

        val config = PostHogAndroidConfig(
            apiKey = POSTHOG_API_KEY,
            host = POSTHOG_HOST
        )
        config.captureScreenViews=false
        PostHogAndroid.setup(this, config)
    }

}
