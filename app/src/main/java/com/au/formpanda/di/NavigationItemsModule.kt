/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.di

import com.au.formpanda.R
import com.au.formpanda.feature.home.data.model.NavigationItemModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NavigationItemsModule {

    @Provides
    fun provideNavigationItems(): ArrayList<NavigationItemModel> {
        return arrayListOf(
            NavigationItemModel(icon = R.drawable.ic_dashboard, title = "Dashboard"),
            NavigationItemModel(
                icon = R.drawable.ic_link_device, title = "Linked Devices"
            ),
            NavigationItemModel(
                icon = R.drawable.ic_terms_condition, title = "Terms and Conditions"
            ),
            NavigationItemModel(icon = R.drawable.privacy_policy, title = "Privacy Policy"),
            NavigationItemModel(
                icon = R.drawable.ic_app_version, title = "App Version"
            ),
        )
    }
}
