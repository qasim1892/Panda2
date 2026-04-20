package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse

@Dao
interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveProfileLocally(profileResponse: ProfileResponse)

    @Query("SELECT * FROM user_profile")
    fun getLocalProfiles(): ProfileResponse?

    @Query("DELETE FROM user_profile")
    fun clearLocalProfileTable()

}