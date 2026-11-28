package com.example.data.local

import kotlinx.coroutines.flow.Flow

interface MemberFormDao {
    fun getAllForms(): Flow<List<MemberFormEntity>>
    suspend fun getFormById(id: Long): MemberFormEntity?
    suspend fun getAllSerialNumbers(): List<String>
    suspend fun insertForm(form: MemberFormEntity): Long
    suspend fun updateForm(form: MemberFormEntity)
    suspend fun updateApprovalStatus(id: Long, status: String, updatedAt: Long = System.currentTimeMillis())
    suspend fun deleteFormById(id: Long)
}

interface MatrimonialDao {
    fun getAllProfiles(): Flow<List<MatrimonialProfileEntity>>
    suspend fun insertProfile(profile: MatrimonialProfileEntity): Long
    suspend fun deleteProfileById(id: Long)
    suspend fun deleteByLinkedSerial(serial: String)
}

interface BloodDonorDao {
    fun getAllDonors(): Flow<List<BloodDonorEntity>>
    suspend fun insertDonor(donor: BloodDonorEntity): Long
    suspend fun updateAvailability(id: Long, available: Boolean)
    suspend fun deleteDonorById(id: Long)
    suspend fun deleteByLinkedSerial(serial: String)
}

interface BloodRequestDao {
    fun getAllRequests(): Flow<List<BloodRequestEntity>>
    suspend fun insertRequest(request: BloodRequestEntity): Long
    suspend fun updateFulfilled(id: Long, fulfilled: Boolean)
    suspend fun deleteRequestById(id: Long)
}
