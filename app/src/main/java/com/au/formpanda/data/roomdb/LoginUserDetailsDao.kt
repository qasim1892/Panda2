package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse

@Dao
interface LoginUserDetailsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUser(loginUserData: LoginUserDetailsResponse)

    @Query("SELECT * FROM login_user_details WHERE email = :email COLLATE NOCASE LIMIT 1")
    fun getUserByEmail(email: String): LoginUserDetailsResponse?

    @Query("SELECT id FROM login_user_details LIMIT 1")
    fun getLoggedInUserId(): Int?

    @Query("SELECT email FROM login_user_details LIMIT 1")
    fun getUserEmail(): String?

    @Query("SELECT userStatusRedirectionAllowed FROM login_user_details LIMIT 1")
    fun isUserStatusRedirectionAllowed(): Boolean?

    @Query("SELECT profileStatusId FROM login_user_details LIMIT 1")
    fun getProfileStatusId(): Int?

    @Query("UPDATE login_user_details SET userStatusRedirectionAllowed = :userStatusRedirectionAllowed")
    suspend fun updateUserStatusRedirectionAllowed(userStatusRedirectionAllowed: Boolean)

    @Query("UPDATE login_user_details SET profileStatusId = :newStatusId")
    suspend fun updateProfileStatusId(newStatusId: Int)

    @Query("UPDATE login_user_details SET email = :newEmail")
    suspend fun updateEmail(newEmail: String)

    @Query("DELETE FROM login_user_details")
    fun clearLoginUserDetailsTable()
}

