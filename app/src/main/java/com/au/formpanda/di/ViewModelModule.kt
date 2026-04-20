/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.di

import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.home.data.JobsListDelegateImpl
import com.au.formpanda.feature.joboverview.data.UpdateVisitDelegate
import com.au.formpanda.feature.joboverview.data.UpdateVisitDelegateImpl
import com.au.formpanda.feature.login.data.LogoutDelegate
import com.au.formpanda.feature.login.data.LogoutDelegateImpl
import com.au.formpanda.feature.main.data.LocalDBDelegate
import com.au.formpanda.feature.main.data.LocalDBDelegateImpl
import com.au.formpanda.feature.notification.data.NotificationDelegate
import com.au.formpanda.feature.notification.data.NotificationDelegateImpl
import com.au.formpanda.feature.otp.data.OtpDelegate
import com.au.formpanda.feature.otp.data.OtpDelegateImpl
import com.au.formpanda.feature.profile.data.ProfileDelegate
import com.au.formpanda.feature.profile.data.ProfileDelegateImpl
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegateImpl
import com.au.formpanda.feature.starter.data.StarterDelegate
import com.au.formpanda.feature.starter.data.StarterDelegateImp
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
abstract class ViewModelModule {
    @Binds
    @ViewModelScoped
    abstract fun bindNotificationDelegate(impl: NotificationDelegateImpl): NotificationDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindJobsListDelegate(impl: JobsListDelegateImpl): JobsListDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindProfileDelegate(impl: ProfileDelegateImpl): ProfileDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindOtpDelegate(impl: OtpDelegateImpl): OtpDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindLogoutDelegate(impl: LogoutDelegateImpl): LogoutDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindUpdateVisitDelegate(impl: UpdateVisitDelegateImpl): UpdateVisitDelegate

    @Binds
    @ViewModelScoped
    abstract fun bindLocalDBDelegate(impl: LocalDBDelegateImpl): LocalDBDelegate
}