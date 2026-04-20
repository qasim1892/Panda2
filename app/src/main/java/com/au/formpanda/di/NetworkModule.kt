package com.au.formpanda.di

import android.content.Context
import com.au.formpanda.BuildConfig
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.extensions.createService
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.forgotpassword.data.ForgotPasswordRepository
import com.au.formpanda.feature.forgotpassword.data.ForgotPasswordRepositoryImpl
import com.au.formpanda.feature.home.data.HomeRepository
import com.au.formpanda.feature.home.data.HomeRepositoryImpl
import com.au.formpanda.feature.joboverview.data.JobDetailRepository
import com.au.formpanda.feature.joboverview.data.JobDetailRepositoryImpl
import com.au.formpanda.feature.linkeddevices.data.ActiveDeviceRepository
import com.au.formpanda.feature.linkeddevices.data.ActiveDeviceRepositoryImpl
import com.au.formpanda.feature.login.data.LoginRepository
import com.au.formpanda.feature.login.data.LoginRepositoryImpl
import com.au.formpanda.feature.main.data.MainRepository
import com.au.formpanda.feature.main.data.MainRepositoryImpl
import com.au.formpanda.feature.notification.data.NotificationRepository
import com.au.formpanda.feature.notification.data.NotificationRepositoryImpl
import com.au.formpanda.feature.otp.data.OtpDialogRepository
import com.au.formpanda.feature.otp.data.OtpDialogRepositoryImpl
import com.au.formpanda.feature.profile.data.ProfileRepository
import com.au.formpanda.feature.profile.data.ProfileRepositoryImpl
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegateImpl
import com.au.formpanda.feature.requirements.data.ReqsRepository
import com.au.formpanda.feature.requirements.data.ReqsRepositoryImpl
import com.au.formpanda.feature.resources.data.ResourceRepository
import com.au.formpanda.feature.resources.data.ResourceRepositoryImpl
import com.au.formpanda.feature.scanner.data.ScannerRepository
import com.au.formpanda.feature.scanner.data.ScannerRepositoryImpl
import com.au.formpanda.feature.signaturedetails.data.SignatureDetailsRepository
import com.au.formpanda.feature.signaturedetails.data.SignatureDetailsRepositoryImpl
import com.au.formpanda.feature.signup.data.SignupRepository
import com.au.formpanda.feature.signup.data.SignupRepositoryImpl
import com.au.formpanda.feature.starter.data.StarterDelegate
import com.au.formpanda.feature.starter.data.StarterDelegateImp
import com.au.formpanda.feature.starter.data.StarterRepository
import com.au.formpanda.feature.starter.data.StarterRepositoryImpl
import com.au.formpanda.feature.termsandcondition.data.TermsConditionRepository
import com.au.formpanda.feature.termsandcondition.data.TermsConditionRepositoryImpl
import com.au.formpanda.feature.writtenstatements.data.WrittenStatementsRepository
import com.au.formpanda.feature.writtenstatements.data.WrittenStatementsRepositoryImpl
import com.au.formpanda.network.apiservice.ActiveDeviceApiService
import com.au.formpanda.network.apiservice.ChecklistApiService
import com.au.formpanda.network.apiservice.ForgotPasswordApiService
import com.au.formpanda.network.apiservice.HomeApiService
import com.au.formpanda.network.apiservice.JobDetailsApiService
import com.au.formpanda.network.apiservice.LoginApiService
import com.au.formpanda.network.apiservice.MainApiService
import com.au.formpanda.network.apiservice.NotificationApiService
import com.au.formpanda.network.apiservice.OtpDialogApiService
import com.au.formpanda.network.apiservice.ProfileApiService
import com.au.formpanda.network.apiservice.ReferenceApiService
import com.au.formpanda.network.apiservice.SignatureDetailsApiService
import com.au.formpanda.network.apiservice.SignupApiService
import com.au.formpanda.network.apiservice.StarterApiService
import com.au.formpanda.network.apiservice.TermsConditionsApiService
import com.au.formpanda.network.apiservice.WrittenStatementApiService
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        @AuthorizationInterceptorQualifier authorizationInterceptor: Interceptor,
        @NoConnectionInterceptorQualifier noConnectionInterceptor: Interceptor,
        @SslValidationInterceptorQualifier sslValidationInterceptor: Interceptor,
        @FirebaseLoggingInterceptorQualifier firebaseLoggingInterceptor: Interceptor,
        @PostHogApInterceptorQualifier postHogApiInterceptor: Interceptor
    ): OkHttpClient {
        val builder = OkHttpClient.Builder().connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS).callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(authorizationInterceptor).addInterceptor(noConnectionInterceptor)
            .addInterceptor(sslValidationInterceptor).addInterceptor(firebaseLoggingInterceptor)
            .addInterceptor(postHogApiInterceptor)

        if (BuildConfig.IS_LOG_MODE) {
            builder.addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .addInterceptor(
                    ChuckerInterceptor.Builder(context = context).build()
                )
        }
        return builder.build()
    }

    private fun provideRetrofit(okHttpClient: OkHttpClient, baseUrl: String?): Retrofit {
        val gson = GsonBuilder().create()
        return Retrofit.Builder().client(okHttpClient).baseUrl(baseUrl.safeUnwrap())
            .addConverterFactory(GsonConverterFactory.create(gson)).build()
    }


    @Singleton
    @Provides
    @RetrofitLogin
    fun providesLoginRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return provideRetrofit(okHttpClient, BuildConfig.SERVER_URL_LOGIN)
    }

    @Singleton
    @Provides
    @RetrofitSTC
    fun providesStcRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return provideRetrofit(okHttpClient, BuildConfig.SERVER_URL_STC)
    }

    @Provides
    @Singleton
    fun providesStarterService(@RetrofitLogin retrofit: Retrofit): StarterApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesStarterRepository(
        starterApiService: StarterApiService,
        appDatabase: AppDatabase,
        checklistApiService: ChecklistApiService
    ): StarterRepository {
        return StarterRepositoryImpl(
            starterApiService = starterApiService,
            appDatabase = appDatabase,
            checklistApiService = checklistApiService
        )
    }

    @Provides
    @Singleton
    fun providesMainRepository(
        appDatabase: AppDatabase, mainApiService: MainApiService
    ): MainRepository {
        return MainRepositoryImpl(appDatabase = appDatabase, mainApiService = mainApiService)
    }

    @Provides
    @Singleton
    fun providesMainService(@RetrofitSTC retrofit: Retrofit): MainApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesHomeService(@RetrofitSTC retrofit: Retrofit): HomeApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesHomeRepository(
        homeApiService: HomeApiService, appDatabase: AppDatabase
    ): HomeRepository {
        return HomeRepositoryImpl(
            homeApiService = homeApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesProfileService(@RetrofitLogin retrofit: Retrofit): ProfileApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesProfileRepository(
        profileApiService: ProfileApiService, appDatabase: AppDatabase
    ): ProfileRepository {
        return ProfileRepositoryImpl(
            profileApiService = profileApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesTermsConditionService(@RetrofitLogin retrofit: Retrofit): TermsConditionsApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesTermsConditionRepository(
        termsConditionsApiService: TermsConditionsApiService, appDatabase: AppDatabase
    ): TermsConditionRepository {
        return TermsConditionRepositoryImpl(
            termsConditionsApiService = termsConditionsApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesActiveDevicesService(@RetrofitLogin retrofit: Retrofit): ActiveDeviceApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesActiveDevicesRepository(
        activeDeviceApiService: ActiveDeviceApiService, appDatabase: AppDatabase
    ): ActiveDeviceRepository {
        return ActiveDeviceRepositoryImpl(
            activeDeviceApiService = activeDeviceApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesJobDetail(@RetrofitSTC retrofit: Retrofit): JobDetailsApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesJobDetailRepository(
        jobDetailsApiService: JobDetailsApiService, appDatabase: AppDatabase
    ): JobDetailRepository {
        return JobDetailRepositoryImpl(
            jobDetailsApiService = jobDetailsApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesScannerRepository(
        appDatabase: AppDatabase
    ): ScannerRepository {
        return ScannerRepositoryImpl(
            appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesChecklist(@RetrofitSTC retrofit: Retrofit): ChecklistApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesChecklistRepository(
        checklistApiService: ChecklistApiService,
        appDatabase: AppDatabase
    ): ReqsRepository {
        return ReqsRepositoryImpl(
            checklistApiService = checklistApiService,
            appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesSignatureDetails(@RetrofitSTC retrofit: Retrofit): SignatureDetailsApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesSignatureDetailsRepository(
        signatureDetailsApiService: SignatureDetailsApiService, appDatabase: AppDatabase
    ): SignatureDetailsRepository {
        return SignatureDetailsRepositoryImpl(
            signatureDetailsApiService = signatureDetailsApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesChecklistPhotosDelegate(
        checkoutRepository: ReqsRepository,
        jobDetailRepository: JobDetailRepository,
        appDatabase: AppDatabase,
        contextProvider: CoroutineContextProvider,
        applicationContext: Context
    ): ReqsPhotosDelegate {
        return ReqsPhotosDelegateImpl(
            checklistRepository = checkoutRepository,
            jobDetailRepository = jobDetailRepository,
            appDatabase = appDatabase,
            contextProvider = contextProvider,
            context = applicationContext
        )
    }

    @Provides
    @Singleton
    fun providesStarterDelegate(
        starterRepository: StarterRepository,
        appDatabase: AppDatabase,
        contextProvider: CoroutineContextProvider
    ): StarterDelegate {
        return StarterDelegateImp(
            starterRepository = starterRepository,
            appDatabase = appDatabase,
            contextProvider = contextProvider,
        )
    }

    @Provides
    @Singleton
    fun providesReferencePhotos(@RetrofitSTC retrofit: Retrofit): ReferenceApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesReferencePhotosRepository(
        referenceApiService: ReferenceApiService, appDatabase: AppDatabase
    ): ResourceRepository {
        return ResourceRepositoryImpl(
            referenceApiService = referenceApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun providesNotification(@RetrofitSTC retrofit: Retrofit): NotificationApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun provideNotificationRepository(
        notificationApiService: NotificationApiService, appDatabase: AppDatabase
    ): NotificationRepository {
        return NotificationRepositoryImpl(
            notificationApiService = notificationApiService, database = appDatabase
        )
    }

    @Provides
    @Singleton
    fun provideWrittenStatements(@RetrofitSTC retrofit: Retrofit): WrittenStatementApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun provideWrittenStatementsRepository(
        signatureApiService: WrittenStatementApiService, appDatabase: AppDatabase
    ): WrittenStatementsRepository {
        return WrittenStatementsRepositoryImpl(
            signatureApiService = signatureApiService, appDatabase = appDatabase
        )
    }

    @Provides
    @Singleton
    fun provideSignup(@RetrofitLogin retrofit: Retrofit): SignupApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun provideSignupRepository(
        signupApiService: SignupApiService
    ): SignupRepository {
        return SignupRepositoryImpl(
            signupApiService = signupApiService
        )
    }

    @Provides
    @Singleton
    fun provideLogin(@RetrofitLogin retrofit: Retrofit): LoginApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun provideLoginRepository(
        loginApiService: LoginApiService
    ): LoginRepository {
        return LoginRepositoryImpl(
            loginApiService = loginApiService

        )
    }


    @Provides
    @Singleton
    fun forgotPasswordService(@RetrofitLogin retrofit: Retrofit): ForgotPasswordApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesForgotPasswordRepository(forgotPasswordApiService: ForgotPasswordApiService): ForgotPasswordRepository {
        return ForgotPasswordRepositoryImpl(forgotPasswordApiService = forgotPasswordApiService)
    }


    @Provides
    @Singleton
    fun otpDialogService(@RetrofitLogin retrofit: Retrofit): OtpDialogApiService {
        return createService(retrofit)
    }

    @Provides
    @Singleton
    fun providesOtpDialogRepository(otpDialogApiService: OtpDialogApiService): OtpDialogRepository {
        return OtpDialogRepositoryImpl(otpDialogApiService = otpDialogApiService)
    }
}
