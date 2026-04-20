package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse

@Dao
interface TermsConditionsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveTermsAndConditions(termsResponse: TermsConditionResponse)

    @Query("SELECT * FROM `terms_&_conditions`")
    fun getLocalTermsConditions(): TermsConditionResponse?

    @Query("DELETE FROM `terms_&_conditions`")
    fun clearLocalTermsConditions()

}