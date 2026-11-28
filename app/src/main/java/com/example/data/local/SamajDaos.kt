package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberFormDao {
    @Query("SELECT * FROM member_forms ORDER BY createdAt DESC")
    fun getAllForms(): Flow<List<MemberFormEntity>>

    @Query("SELECT * FROM member_forms WHERE id = :id LIMIT 1")
    suspend fun getFormById(id: Long): MemberFormEntity?

    @Query("SELECT serialNumber FROM member_forms")
    suspend fun getAllSerialNumbers(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForm(form: MemberFormEntity): Long

    @Update
    suspend fun updateForm(form: MemberFormEntity)

    @Query("UPDATE member_forms SET approvalStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateApprovalStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM member_forms WHERE id = :id")
    suspend fun deleteFormById(id: Long)
}

@Dao
interface MatrimonialDao {
    @Query("SELECT * FROM matrimonial_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<MatrimonialProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: MatrimonialProfileEntity): Long

    @Query("DELETE FROM matrimonial_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("DELETE FROM matrimonial_profiles WHERE linkedMemberSerial = :serial AND linkedMemberSerial != ''")
    suspend fun deleteByLinkedSerial(serial: String)
}

@Dao
interface BloodDonorDao {
    @Query("SELECT * FROM blood_donors ORDER BY isAvailable DESC, createdAt DESC")
    fun getAllDonors(): Flow<List<BloodDonorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonor(donor: BloodDonorEntity): Long

    @Query("UPDATE blood_donors SET isAvailable = :available WHERE id = :id")
    suspend fun updateAvailability(id: Long, available: Boolean)

    @Query("DELETE FROM blood_donors WHERE id = :id")
    suspend fun deleteDonorById(id: Long)

    @Query("DELETE FROM blood_donors WHERE linkedMemberSerial = :serial AND linkedMemberSerial != ''")
    suspend fun deleteByLinkedSerial(serial: String)
}

@Dao
interface BloodRequestDao {
    @Query("SELECT * FROM blood_requests ORDER BY isFulfilled ASC, createdAt DESC")
    fun getAllRequests(): Flow<List<BloodRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: BloodRequestEntity): Long

    @Query("UPDATE blood_requests SET isFulfilled = :fulfilled WHERE id = :id")
    suspend fun updateFulfilled(id: Long, fulfilled: Boolean)

    @Query("DELETE FROM blood_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Long)
}
