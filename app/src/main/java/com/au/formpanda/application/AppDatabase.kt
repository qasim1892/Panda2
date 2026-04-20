/*
 * Copyright (c) 2024 Qasim Abbasi
 */
package com.au.formpanda.application

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.au.formpanda.data.roomdb.CheckListDao
import com.au.formpanda.data.roomdb.CheckListPhotoDao
import com.au.formpanda.data.roomdb.JobsListDao
import com.au.formpanda.data.roomdb.LinkedDevicesDao
import com.au.formpanda.data.roomdb.LoginUserDetailsDao
import com.au.formpanda.data.roomdb.NotificationsDao
import com.au.formpanda.data.roomdb.PieChartDao
import com.au.formpanda.data.roomdb.ProfileDao
import com.au.formpanda.data.roomdb.ReferenceDao
import com.au.formpanda.data.roomdb.SignatureDao
import com.au.formpanda.data.roomdb.TermsConditionsDao
import com.au.formpanda.data.roomdb.WrittenStatementDao
import com.au.formpanda.feature.adduploaddocument.presentation.model.UploadType
import com.au.formpanda.feature.docs.presentation.model.CesDocuments
import com.au.formpanda.feature.docs.presentation.model.Document
import com.au.formpanda.feature.docs.presentation.model.ElectricityBill
import com.au.formpanda.feature.docs.presentation.model.OtherDocuments
import com.au.formpanda.feature.docs.presentation.model.PanelInvoice
import com.au.formpanda.feature.docs.presentation.model.StcDocuments
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.joboverview.presentation.model.JobBattery
import com.au.formpanda.feature.joboverview.presentation.model.JobInverter
import com.au.formpanda.feature.joboverview.presentation.model.JobPanel
import com.au.formpanda.feature.joboverview.presentation.model.JobSystemBrand
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.feature.notification.presentation.model.News
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.feature.notification.presentation.model.NotificationResponse
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import com.au.formpanda.feature.requirements.data.model.Photo
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@TypeConverters(Converters::class)

@Database(
    entities = [CheckListPhoto::class, Signature::class, JobsListResponse::class, ReqResponse::class, LoginUserDetailsResponse::class, UploadType::class, Document::class, CesDocuments::class, OtherDocuments::class, StcDocuments::class, ElectricityBill::class, PanelInvoice::class, ProfileResponse::class, OverallProgressResponse::class, ResourceResponse::class, NotificationResponse::class, TermsConditionResponse::class, ActiveDeviceResponse::class, StatementModel::class],
    version = 14
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun checkListPhotoDao(): CheckListPhotoDao
    abstract fun signatureDao(): SignatureDao
    abstract fun jobsListDao(): JobsListDao
    abstract fun checkListDao(): CheckListDao
    abstract fun loginUserDAO(): LoginUserDetailsDao
    abstract fun profileDao(): ProfileDao
    abstract fun pieChartDao(): PieChartDao
    abstract fun referenceDao(): ReferenceDao
    abstract fun notificationDao(): NotificationsDao
    abstract fun termsConditionsDao(): TermsConditionsDao
    abstract fun linkedDevicesDao(): LinkedDevicesDao
    abstract fun writtenStatementDao(): WrittenStatementDao
}

val MIGRATION_4_5 = object : Migration(startVersion = 4, endVersion = 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE reqs_table ADD COLUMN region TEXT DEFAULT ''")
    }
}
val MIGRATION_5_6 = object : Migration(startVersion = 5, endVersion = 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE reqs_table ADD COLUMN displayOrder INTEGER NOT NULL DEFAULT 0")

    }
}
val MIGRATION_6_7 = object : Migration(startVersion = 6, endVersion = 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE req_photos ADD COLUMN uploadTypeId INTEGER DEFAULT 0")

    }
}
val MIGRATION_7_8 = object : Migration(startVersion = 7, endVersion = 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE reqs_table ADD COLUMN resolution INTEGER DEFAULT 1000")

    }
}
val MIGRATION_8_9 = object : Migration(startVersion = 8, endVersion = 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE req_photos ADD COLUMN photoBase64Part2 TEXT")
        db.execSQL("ALTER TABLE req_photos ADD COLUMN photoBase64Part3 TEXT")
    }
}
val MIGRATION_9_10 = object : Migration(startVersion = 9, endVersion = 10) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE login_user_details ADD COLUMN userStatusRedirectionAllowed INTEGER")
        db.execSQL("ALTER TABLE login_user_details ADD COLUMN profileStatusId INTEGER")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN userStatusRedirectionAllowed INTEGER")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN profileStatusId INTEGER")
    }
}
val MIGRATION_10_11 = object : Migration(startVersion = 10, endVersion = 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE signature_table ADD COLUMN signatureSelfie TEXT")
    }
}
val MIGRATION_11_12 = object : Migration(startVersion = 11, endVersion = 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE req_photos ADD COLUMN fileExtension TEXT")
    }
}
val MIGRATION_12_13 = object : Migration(startVersion = 12, endVersion = 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE req_photos ADD COLUMN photoPath TEXT")
    }
}
    val MIGRATION_13_14 = object : Migration(startVersion = 13, endVersion = 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE jobs_list ADD COLUMN nmi TEXT")
            db.execSQL("ALTER TABLE req_photos ADD COLUMN isOnlineCapture INTEGER DEFAULT 0")
            db.execSQL("ALTER TABLE signature_table ADD COLUMN isOnlineCapture INTEGER DEFAULT 0")
        }
    }
class Converters {
    @TypeConverter
    fun fromPhoto(photo: Photo?): String? {
        return if (photo == null) null else Gson().toJson(photo)
    }

    @TypeConverter
    fun toPhoto(photoString: String?): Photo? {
        return if (photoString == null) null else Gson().fromJson(
            photoString, Photo::class.java
        )
    }

    @TypeConverter
    fun fromPhotoList(photoList: List<Photo>?): String? {
        return Gson().toJson(photoList)
    }

    @TypeConverter
    fun toPhotoList(photoListString: String?): List<Photo>? {
        if (photoListString == null) return null
        val type = object : TypeToken<List<Photo>>() {}.type
        return Gson().fromJson(photoListString, type)
    }

    @TypeConverter
    fun fromDocumentList(value: List<Document>): String {
        val gson = Gson()
        val type = object : TypeToken<List<Document>>() {}.type
        return gson.toJson(value, type)
    }

    @TypeConverter
    fun toDocumentList(value: String): List<Document> {
        val gson = Gson()
        val type = object : TypeToken<List<Document>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromJobPanelList(value: List<JobPanel>?): String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toJobPanelList(value: String): List<JobPanel>? {
        val gson = Gson()
        val type = object : TypeToken<List<JobPanel>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromJobBatteryList(value: List<JobBattery>?): String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toJobBatteryList(value: String): List<JobBattery>? {
        val gson = Gson()
        val type = object : TypeToken<List<JobBattery>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromJobInverterList(value: List<JobInverter>?): String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toJobInverterList(value: String): List<JobInverter>? {
        val gson = Gson()
        val type = object : TypeToken<List<JobInverter>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromSystemBrandList(value: List<JobSystemBrand>?): String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun toSystemBrandList(value: String): List<JobSystemBrand>? {
        val gson = Gson()
        val type = object : TypeToken<List<JobSystemBrand>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromNewsList(news: List<News>): String {
        return Gson().toJson(news)
    }

    @TypeConverter
    fun toNewsList(newsString: String): List<News> {
        val type = object : TypeToken<List<News>>() {}.type
        return Gson().fromJson(newsString, type)
    }

    @TypeConverter
    fun fromNotificationList(notifications: List<Notification>): String {
        return Gson().toJson(notifications)
    }

    @TypeConverter
    fun toNotificationList(notificationString: String): List<Notification> {
        val type = object : TypeToken<List<Notification>>() {}.type
        return Gson().fromJson(notificationString, type)
    }

    @TypeConverter
    fun fromReqResponseList(value: List<ReqResponse>?): String? {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toReqResponseList(value: String?): List<ReqResponse>? {
        val listType = object : TypeToken<List<ReqResponse>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromSignatureList(value: List<Signature>?): String? {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toSignatureList(value: String?): List<Signature>? {
        val listType = object : TypeToken<List<Signature>>() {}.type
        return Gson().fromJson(value, listType)
    }
}