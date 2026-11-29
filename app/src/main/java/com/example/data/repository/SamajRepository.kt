package com.example.data.repository

import com.example.data.local.BloodDonorDao
import com.example.data.local.BloodDonorEntity
import com.example.data.local.BloodRequestDao
import com.example.data.local.BloodRequestEntity
import com.example.data.local.FamilyMemberEntity
import com.example.data.local.MatrimonialDao
import com.example.data.local.MatrimonialProfileEntity
import com.example.data.local.MemberFormDao
import com.example.data.local.MemberFormEntity
import com.example.data.local.MemberWithFamily
import com.example.data.model.ApprovalStatus
import com.example.data.model.SamajConstants
import com.example.data.model.SamajStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Locale

class SamajRepository(
    private val memberFormDao: MemberFormDao,
    private val matrimonialDao: MatrimonialDao,
    private val bloodDonorDao: BloodDonorDao,
    private val bloodRequestDao: BloodRequestDao
) {
    val allMemberForms: Flow<List<MemberFormEntity>> = memberFormDao.getAllForms()
    val allMembersWithFamily: Flow<List<MemberWithFamily>> = memberFormDao.getAllMembersWithFamily()
    val allMatrimonialProfiles: Flow<List<MatrimonialProfileEntity>> = matrimonialDao.getAllProfiles()
    val allBloodDonors: Flow<List<BloodDonorEntity>> = bloodDonorDao.getAllDonors()
    val allBloodRequests: Flow<List<BloodRequestEntity>> = bloodRequestDao.getAllRequests()

    fun searchMembers(query: String): Flow<List<MemberFormEntity>> = memberFormDao.searchMembers(query)

    fun getMembersByBloodGroup(bloodGroup: String): Flow<List<MemberFormEntity>> =
        memberFormDao.getMembersByBloodGroup(bloodGroup)

    val liveStats: Flow<SamajStats> = combine(
        allMemberForms,
        allMatrimonialProfiles,
        allBloodDonors
    ) { forms, matrimonial, donors ->
        SamajStats(
            registeredFamilies = forms.size,
            totalMembers = forms.sumOf { it.totalMembersCount.coerceAtLeast(1) },
            matrimonialProfiles = matrimonial.size,
            bloodDonors = donors.size
        )
    }

    /**
     * Generates the next strictly incrementing serial number in format:
     * "BKBS2026/001", "BKBS2026/002", "BKBS2026/003", ...
     */
    suspend fun generateNextSerialNumber(): String {
        val existingSerials = memberFormDao.getAllSerialNumbers()
        val maxNum = existingSerials.mapNotNull { serial ->
            if (serial.startsWith(SamajConstants.SERIAL_PREFIX)) {
                serial.removePrefix(SamajConstants.SERIAL_PREFIX).toIntOrNull()
            } else {
                null
            }
        }.maxOrNull() ?: 0
        val nextNum = maxNum + 1
        return String.format(Locale.US, "%s%03d", SamajConstants.SERIAL_PREFIX, nextNum)
    }

    suspend fun saveMemberForm(form: MemberFormEntity): MemberFormEntity {
        val serial = if (form.serialNumber.isBlank()) {
            generateNextSerialNumber()
        } else {
            form.serialNumber
        }
        val now = System.currentTimeMillis()
        val parsedFamily = form.getFamilyMembers()
        val entityToSave = form.copy(
            serialNumber = serial,
            totalMembersCount = (1 + parsedFamily.size).coerceAtLeast(1),
            updatedAt = now,
            createdAt = if (form.id == 0L) now else form.createdAt
        )

        val savedId = if (entityToSave.id == 0L) {
            memberFormDao.insertForm(entityToSave)
        } else {
            memberFormDao.updateForm(entityToSave)
            entityToSave.id
        }
        val savedForm = entityToSave.copy(id = savedId)

        // Sync normalized relational family_members table
        memberFormDao.deleteFamilyMembersForForm(savedId)
        if (parsedFamily.isNotEmpty()) {
            memberFormDao.insertFamilyMembers(
                parsedFamily.map { item ->
                    FamilyMemberEntity(
                        memberFormId = savedId,
                        name = item.name.trim(),
                        relation = item.relation.trim(),
                        gender = item.gender,
                        age = item.age.trim(),
                        maritalStatus = item.maritalStatus,
                        education = item.education.trim(),
                        occupation = item.occupation.trim(),
                        bloodGroup = item.bloodGroup.trim(),
                        idNumber = item.idNumber.trim(),
                        mobile = item.mobile.trim()
                    )
                }
            )
        }

        // Sync Part 4 Blood Donors (Donor 1 & Donor 2) into Blood Donor Directory automatically
        bloodDonorDao.deleteByLinkedSerial(serial)
        if (savedForm.bloodDonor1Name.isNotBlank() && savedForm.bloodDonor1Group.isNotBlank()) {
            bloodDonorDao.insertDonor(
                BloodDonorEntity(
                    linkedMemberSerial = serial,
                    donorName = savedForm.bloodDonor1Name.trim(),
                    bloodGroup = savedForm.bloodDonor1Group.trim(),
                    age = savedForm.age,
                    mobile = savedForm.bloodDonor1Mobile.ifBlank { savedForm.mobileNumber }.trim(),
                    areaSector = listOf(savedForm.localArea, savedForm.localSector)
                        .filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Rourkela" },
                    isAvailable = true
                )
            )
        }
        if (savedForm.bloodDonor2Name.isNotBlank() && savedForm.bloodDonor2Group.isNotBlank()) {
            bloodDonorDao.insertDonor(
                BloodDonorEntity(
                    linkedMemberSerial = serial,
                    donorName = savedForm.bloodDonor2Name.trim(),
                    bloodGroup = savedForm.bloodDonor2Group.trim(),
                    mobile = savedForm.bloodDonor2Mobile.ifBlank { savedForm.mobileNumber }.trim(),
                    areaSector = listOf(savedForm.localArea, savedForm.localSector)
                        .filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Rourkela" },
                    isAvailable = true
                )
            )
        }

        // Sync Part 4 Optional Matrimonial entry into Matrimonial Directory if opted in
        matrimonialDao.deleteByLinkedSerial(serial)
        if (savedForm.matrimonialOptIn && savedForm.matrimonialCandidateName.isNotBlank()) {
            matrimonialDao.insertProfile(
                MatrimonialProfileEntity(
                    linkedMemberSerial = serial,
                    profileType = savedForm.matrimonialCandidateGender.ifBlank { "ବର / Groom" },
                    fullName = savedForm.matrimonialCandidateName.trim(),
                    age = savedForm.matrimonialCandidateDobAge.trim(),
                    gotra = savedForm.gotra.trim(),
                    pravara = savedForm.pravara.trim(),
                    education = savedForm.matrimonialCandidateQualification.trim(),
                    occupation = savedForm.matrimonialCandidateDetails.trim(),
                    fatherName = savedForm.fullName.trim(),
                    motherName = savedForm.motherName.trim(),
                    ancestralSasana = savedForm.ancestralSasana.trim(),
                    contactPhone = savedForm.mobileNumber.trim(),
                    workLocation = savedForm.localArea.ifBlank { "Rourkela" }
                )
            )
        }

        return savedForm
    }

    suspend fun updateApprovalStatus(id: Long, status: ApprovalStatus) {
        memberFormDao.updateApprovalStatus(id, status.name)
    }

    suspend fun deleteMemberForm(form: MemberFormEntity) {
        memberFormDao.deleteFormById(form.id)
        if (form.serialNumber.isNotBlank()) {
            bloodDonorDao.deleteByLinkedSerial(form.serialNumber)
            matrimonialDao.deleteByLinkedSerial(form.serialNumber)
        }
    }

    suspend fun saveMatrimonialProfile(profile: MatrimonialProfileEntity) {
        matrimonialDao.insertProfile(profile)
    }

    suspend fun deleteMatrimonialProfile(id: Long) {
        matrimonialDao.deleteProfileById(id)
    }

    suspend fun saveBloodDonor(donor: BloodDonorEntity) {
        bloodDonorDao.insertDonor(donor)
    }

    suspend fun toggleBloodDonorAvailability(id: Long, available: Boolean) {
        bloodDonorDao.updateAvailability(id, available)
    }

    suspend fun deleteBloodDonor(id: Long) {
        bloodDonorDao.deleteDonorById(id)
    }

    suspend fun saveBloodRequest(request: BloodRequestEntity) {
        bloodRequestDao.insertRequest(request)
    }

    suspend fun toggleBloodRequestFulfilled(id: Long, fulfilled: Boolean) {
        bloodRequestDao.updateFulfilled(id, fulfilled)
    }

    suspend fun deleteBloodRequest(id: Long) {
        bloodRequestDao.deleteRequestById(id)
    }
}
