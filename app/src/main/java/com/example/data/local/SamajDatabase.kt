package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Local SQLite persistence engine using Android's native SQLiteOpenHelper with reactive StateFlows
 * and parameterized queries — avoids KSP2's headless AWT-EventQueue bug while keeping full on-device SQLite durability.
 */
class SamajDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    private val memberFormsFlow = MutableStateFlow<List<MemberFormEntity>>(emptyList())
    private val matrimonialFlow = MutableStateFlow<List<MatrimonialProfileEntity>>(emptyList())
    private val bloodDonorsFlow = MutableStateFlow<List<BloodDonorEntity>>(emptyList())
    private val bloodRequestsFlow = MutableStateFlow<List<BloodRequestEntity>>(emptyList())

    private val memberFormDaoImpl = SqliteMemberFormDao()
    private val matrimonialDaoImpl = SqliteMatrimonialDao()
    private val bloodDonorDaoImpl = SqliteBloodDonorDao()
    private val bloodRequestDaoImpl = SqliteBloodRequestDao()

    init {
        refreshAllFlows()
    }

    fun memberFormDao(): MemberFormDao = memberFormDaoImpl
    fun matrimonialDao(): MatrimonialDao = matrimonialDaoImpl
    fun bloodDonorDao(): BloodDonorDao = bloodDonorDaoImpl
    fun bloodRequestDao(): BloodRequestDao = bloodRequestDaoImpl

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS member_forms (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                serialNumber TEXT NOT NULL,
                applicationDate TEXT NOT NULL,
                membershipCategory TEXT NOT NULL,
                passportPhotoPath TEXT NOT NULL,
                approvalStatus TEXT NOT NULL,
                fullName TEXT NOT NULL,
                gender TEXT NOT NULL,
                fatherName TEXT NOT NULL,
                motherName TEXT NOT NULL,
                dob TEXT NOT NULL,
                age TEXT NOT NULL,
                maritalStatus TEXT NOT NULL,
                gotra TEXT NOT NULL,
                pravara TEXT NOT NULL,
                shakhaVeda TEXT NOT NULL,
                bloodGroup TEXT NOT NULL,
                ancestralSasana TEXT NOT NULL,
                highestEducation TEXT NOT NULL,
                occupationsCsv TEXT NOT NULL,
                designationOffice TEXT NOT NULL,
                idProofType TEXT NOT NULL,
                idProofNumber TEXT NOT NULL,
                aadhaarNumber TEXT NOT NULL,
                mobileNumber TEXT NOT NULL,
                whatsappSameAsMobile INTEGER NOT NULL,
                whatsappNumber TEXT NOT NULL,
                permanentAddress TEXT NOT NULL,
                localHouseQuarter TEXT NOT NULL,
                localArea TEXT NOT NULL,
                localSector TEXT NOT NULL,
                localResidenceType TEXT NOT NULL,
                localPin TEXT NOT NULL,
                localPoliceStation TEXT NOT NULL,
                localLandmark TEXT NOT NULL,
                emergencyName TEXT NOT NULL,
                emergencyRelation TEXT NOT NULL,
                emergencyPhone TEXT NOT NULL,
                emergencyAddress TEXT NOT NULL,
                kulaDevataDevi TEXT NOT NULL,
                kulaPurohita TEXT NOT NULL,
                yearsInRourkela TEXT NOT NULL,
                familyMembersJson TEXT NOT NULL,
                totalMembersCount INTEGER NOT NULL,
                jointFamilyPhotoPath TEXT NOT NULL,
                higherEduTalentDetails TEXT NOT NULL,
                jobSeekerDetails TEXT NOT NULL,
                matrimonialOptIn INTEGER NOT NULL,
                matrimonialCandidateName TEXT NOT NULL,
                matrimonialCandidateGender TEXT NOT NULL,
                matrimonialCandidateDobAge TEXT NOT NULL,
                matrimonialCandidateQualification TEXT NOT NULL,
                matrimonialCandidateDetails TEXT NOT NULL,
                bloodDonor1Name TEXT NOT NULL,
                bloodDonor1Group TEXT NOT NULL,
                bloodDonor1Mobile TEXT NOT NULL,
                bloodDonor2Name TEXT NOT NULL,
                bloodDonor2Group TEXT NOT NULL,
                bloodDonor2Mobile TEXT NOT NULL,
                seniorDifferentlyAbledHelp TEXT NOT NULL,
                assistanceNeededCsv TEXT NOT NULL,
                volunteerContributionCsv TEXT NOT NULL,
                attachedDocumentsCsv TEXT NOT NULL,
                feeType TEXT NOT NULL,
                feeAmount TEXT NOT NULL,
                paymentMode TEXT NOT NULL,
                receiptUtrNo TEXT NOT NULL,
                declarationAccepted INTEGER NOT NULL,
                declarationPlace TEXT NOT NULL,
                declarationDate TEXT NOT NULL,
                typedSignature TEXT NOT NULL,
                drawnSignaturePath TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS matrimonial_profiles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                linkedMemberSerial TEXT NOT NULL,
                profileType TEXT NOT NULL,
                fullName TEXT NOT NULL,
                dob TEXT NOT NULL,
                age TEXT NOT NULL,
                height TEXT NOT NULL,
                gotra TEXT NOT NULL,
                pravara TEXT NOT NULL,
                education TEXT NOT NULL,
                occupation TEXT NOT NULL,
                annualIncome TEXT NOT NULL,
                workLocation TEXT NOT NULL,
                fatherName TEXT NOT NULL,
                motherName TEXT NOT NULL,
                ancestralSasana TEXT NOT NULL,
                contactPhone TEXT NOT NULL,
                expectations TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS blood_donors (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                linkedMemberSerial TEXT NOT NULL,
                donorName TEXT NOT NULL,
                bloodGroup TEXT NOT NULL,
                age TEXT NOT NULL,
                gender TEXT NOT NULL,
                mobile TEXT NOT NULL,
                areaSector TEXT NOT NULL,
                lastDonationDate TEXT NOT NULL,
                isAvailable INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS blood_requests (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                patientName TEXT NOT NULL,
                bloodGroup TEXT NOT NULL,
                unitsRequired TEXT NOT NULL,
                hospitalName TEXT NOT NULL,
                wardOrBed TEXT NOT NULL,
                urgency TEXT NOT NULL,
                attendantName TEXT NOT NULL,
                attendantPhone TEXT NOT NULL,
                notes TEXT NOT NULL,
                isFulfilled INTEGER NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }

    private fun refreshAllFlows() {
        refreshMemberForms()
        refreshMatrimonial()
        refreshBloodDonors()
        refreshBloodRequests()
    }

    private fun refreshMemberForms() {
        val list = mutableListOf<MemberFormEntity>()
        readableDatabase.rawQuery("SELECT * FROM member_forms ORDER BY createdAt DESC", null).use { c ->
            while (c.moveToNext()) list.add(c.toMemberForm())
        }
        memberFormsFlow.value = list
    }

    private fun refreshMatrimonial() {
        val list = mutableListOf<MatrimonialProfileEntity>()
        readableDatabase.rawQuery("SELECT * FROM matrimonial_profiles ORDER BY createdAt DESC", null).use { c ->
            while (c.moveToNext()) list.add(c.toMatrimonialProfile())
        }
        matrimonialFlow.value = list
    }

    private fun refreshBloodDonors() {
        val list = mutableListOf<BloodDonorEntity>()
        readableDatabase.rawQuery("SELECT * FROM blood_donors ORDER BY isAvailable DESC, createdAt DESC", null).use { c ->
            while (c.moveToNext()) list.add(c.toBloodDonor())
        }
        bloodDonorsFlow.value = list
    }

    private fun refreshBloodRequests() {
        val list = mutableListOf<BloodRequestEntity>()
        readableDatabase.rawQuery("SELECT * FROM blood_requests ORDER BY isFulfilled ASC, createdAt DESC", null).use { c ->
            while (c.moveToNext()) list.add(c.toBloodRequest())
        }
        bloodRequestsFlow.value = list
    }

    private inner class SqliteMemberFormDao : MemberFormDao {
        override fun getAllForms(): Flow<List<MemberFormEntity>> = memberFormsFlow.asStateFlow()

        override suspend fun getFormById(id: Long): MemberFormEntity? = withContext(Dispatchers.IO) {
            readableDatabase.rawQuery(
                "SELECT * FROM member_forms WHERE id = ? LIMIT 1",
                arrayOf(id.toString())
            ).use { c ->
                if (c.moveToFirst()) c.toMemberForm() else null
            }
        }

        override suspend fun getAllSerialNumbers(): List<String> = withContext(Dispatchers.IO) {
            val out = mutableListOf<String>()
            readableDatabase.rawQuery("SELECT serialNumber FROM member_forms", null).use { c ->
                while (c.moveToNext()) out.add(c.getString(0))
            }
            out
        }

        override suspend fun insertForm(form: MemberFormEntity): Long = withContext(Dispatchers.IO) {
            val values = form.toContentValues(includeId = form.id > 0L)
            val newId = writableDatabase.insertWithOnConflict(
                "member_forms",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            refreshMemberForms()
            newId
        }

        override suspend fun updateForm(form: MemberFormEntity) = withContext(Dispatchers.IO) {
            val values = form.toContentValues(includeId = false)
            writableDatabase.update("member_forms", values, "id = ?", arrayOf(form.id.toString()))
            refreshMemberForms()
        }

        override suspend fun updateApprovalStatus(id: Long, status: String, updatedAt: Long) = withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put("approvalStatus", status)
                put("updatedAt", updatedAt)
            }
            writableDatabase.update("member_forms", values, "id = ?", arrayOf(id.toString()))
            refreshMemberForms()
        }

        override suspend fun deleteFormById(id: Long) = withContext(Dispatchers.IO) {
            writableDatabase.delete("member_forms", "id = ?", arrayOf(id.toString()))
            refreshMemberForms()
        }
    }

    private inner class SqliteMatrimonialDao : MatrimonialDao {
        override fun getAllProfiles(): Flow<List<MatrimonialProfileEntity>> = matrimonialFlow.asStateFlow()

        override suspend fun insertProfile(profile: MatrimonialProfileEntity): Long = withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                if (profile.id > 0L) put("id", profile.id)
                put("linkedMemberSerial", profile.linkedMemberSerial)
                put("profileType", profile.profileType)
                put("fullName", profile.fullName)
                put("dob", profile.dob)
                put("age", profile.age)
                put("height", profile.height)
                put("gotra", profile.gotra)
                put("pravara", profile.pravara)
                put("education", profile.education)
                put("occupation", profile.occupation)
                put("annualIncome", profile.annualIncome)
                put("workLocation", profile.workLocation)
                put("fatherName", profile.fatherName)
                put("motherName", profile.motherName)
                put("ancestralSasana", profile.ancestralSasana)
                put("contactPhone", profile.contactPhone)
                put("expectations", profile.expectations)
                put("createdAt", profile.createdAt)
            }
            val id = writableDatabase.insertWithOnConflict(
                "matrimonial_profiles",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            refreshMatrimonial()
            id
        }

        override suspend fun deleteProfileById(id: Long) = withContext(Dispatchers.IO) {
            writableDatabase.delete("matrimonial_profiles", "id = ?", arrayOf(id.toString()))
            refreshMatrimonial()
        }

        override suspend fun deleteByLinkedSerial(serial: String) = withContext(Dispatchers.IO) {
            writableDatabase.delete(
                "matrimonial_profiles",
                "linkedMemberSerial = ? AND linkedMemberSerial != ''",
                arrayOf(serial)
            )
            refreshMatrimonial()
        }
    }

    private inner class SqliteBloodDonorDao : BloodDonorDao {
        override fun getAllDonors(): Flow<List<BloodDonorEntity>> = bloodDonorsFlow.asStateFlow()

        override suspend fun insertDonor(donor: BloodDonorEntity): Long = withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                if (donor.id > 0L) put("id", donor.id)
                put("linkedMemberSerial", donor.linkedMemberSerial)
                put("donorName", donor.donorName)
                put("bloodGroup", donor.bloodGroup)
                put("age", donor.age)
                put("gender", donor.gender)
                put("mobile", donor.mobile)
                put("areaSector", donor.areaSector)
                put("lastDonationDate", donor.lastDonationDate)
                put("isAvailable", if (donor.isAvailable) 1 else 0)
                put("createdAt", donor.createdAt)
            }
            val id = writableDatabase.insertWithOnConflict(
                "blood_donors",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            refreshBloodDonors()
            id
        }

        override suspend fun updateAvailability(id: Long, available: Boolean) = withContext(Dispatchers.IO) {
            val values = ContentValues().apply { put("isAvailable", if (available) 1 else 0) }
            writableDatabase.update("blood_donors", values, "id = ?", arrayOf(id.toString()))
            refreshBloodDonors()
        }

        override suspend fun deleteDonorById(id: Long) = withContext(Dispatchers.IO) {
            writableDatabase.delete("blood_donors", "id = ?", arrayOf(id.toString()))
            refreshBloodDonors()
        }

        override suspend fun deleteByLinkedSerial(serial: String) = withContext(Dispatchers.IO) {
            writableDatabase.delete(
                "blood_donors",
                "linkedMemberSerial = ? AND linkedMemberSerial != ''",
                arrayOf(serial)
            )
            refreshBloodDonors()
        }
    }

    private inner class SqliteBloodRequestDao : BloodRequestDao {
        override fun getAllRequests(): Flow<List<BloodRequestEntity>> = bloodRequestsFlow.asStateFlow()

        override suspend fun insertRequest(request: BloodRequestEntity): Long = withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                if (request.id > 0L) put("id", request.id)
                put("patientName", request.patientName)
                put("bloodGroup", request.bloodGroup)
                put("unitsRequired", request.unitsRequired)
                put("hospitalName", request.hospitalName)
                put("wardOrBed", request.wardOrBed)
                put("urgency", request.urgency)
                put("attendantName", request.attendantName)
                put("attendantPhone", request.attendantPhone)
                put("notes", request.notes)
                put("isFulfilled", if (request.isFulfilled) 1 else 0)
                put("createdAt", request.createdAt)
            }
            val id = writableDatabase.insertWithOnConflict(
                "blood_requests",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            refreshBloodRequests()
            id
        }

        override suspend fun updateFulfilled(id: Long, fulfilled: Boolean) = withContext(Dispatchers.IO) {
            val values = ContentValues().apply { put("isFulfilled", if (fulfilled) 1 else 0) }
            writableDatabase.update("blood_requests", values, "id = ?", arrayOf(id.toString()))
            refreshBloodRequests()
        }

        override suspend fun deleteRequestById(id: Long) = withContext(Dispatchers.IO) {
            writableDatabase.delete("blood_requests", "id = ?", arrayOf(id.toString()))
            refreshBloodRequests()
        }
    }

    private fun MemberFormEntity.toContentValues(includeId: Boolean): ContentValues = ContentValues().apply {
        if (includeId) put("id", id)
        put("serialNumber", serialNumber)
        put("applicationDate", applicationDate)
        put("membershipCategory", membershipCategory)
        put("passportPhotoPath", passportPhotoPath)
        put("approvalStatus", approvalStatus)
        put("fullName", fullName)
        put("gender", gender)
        put("fatherName", fatherName)
        put("motherName", motherName)
        put("dob", dob)
        put("age", age)
        put("maritalStatus", maritalStatus)
        put("gotra", gotra)
        put("pravara", pravara)
        put("shakhaVeda", shakhaVeda)
        put("bloodGroup", bloodGroup)
        put("ancestralSasana", ancestralSasana)
        put("highestEducation", highestEducation)
        put("occupationsCsv", occupationsCsv)
        put("designationOffice", designationOffice)
        put("idProofType", idProofType)
        put("idProofNumber", idProofNumber)
        put("aadhaarNumber", aadhaarNumber)
        put("mobileNumber", mobileNumber)
        put("whatsappSameAsMobile", if (whatsappSameAsMobile) 1 else 0)
        put("whatsappNumber", whatsappNumber)
        put("permanentAddress", permanentAddress)
        put("localHouseQuarter", localHouseQuarter)
        put("localArea", localArea)
        put("localSector", localSector)
        put("localResidenceType", localResidenceType)
        put("localPin", localPin)
        put("localPoliceStation", localPoliceStation)
        put("localLandmark", localLandmark)
        put("emergencyName", emergencyName)
        put("emergencyRelation", emergencyRelation)
        put("emergencyPhone", emergencyPhone)
        put("emergencyAddress", emergencyAddress)
        put("kulaDevataDevi", kulaDevataDevi)
        put("kulaPurohita", kulaPurohita)
        put("yearsInRourkela", yearsInRourkela)
        put("familyMembersJson", familyMembersJson)
        put("totalMembersCount", totalMembersCount)
        put("jointFamilyPhotoPath", jointFamilyPhotoPath)
        put("higherEduTalentDetails", higherEduTalentDetails)
        put("jobSeekerDetails", jobSeekerDetails)
        put("matrimonialOptIn", if (matrimonialOptIn) 1 else 0)
        put("matrimonialCandidateName", matrimonialCandidateName)
        put("matrimonialCandidateGender", matrimonialCandidateGender)
        put("matrimonialCandidateDobAge", matrimonialCandidateDobAge)
        put("matrimonialCandidateQualification", matrimonialCandidateQualification)
        put("matrimonialCandidateDetails", matrimonialCandidateDetails)
        put("bloodDonor1Name", bloodDonor1Name)
        put("bloodDonor1Group", bloodDonor1Group)
        put("bloodDonor1Mobile", bloodDonor1Mobile)
        put("bloodDonor2Name", bloodDonor2Name)
        put("bloodDonor2Group", bloodDonor2Group)
        put("bloodDonor2Mobile", bloodDonor2Mobile)
        put("seniorDifferentlyAbledHelp", seniorDifferentlyAbledHelp)
        put("assistanceNeededCsv", assistanceNeededCsv)
        put("volunteerContributionCsv", volunteerContributionCsv)
        put("attachedDocumentsCsv", attachedDocumentsCsv)
        put("feeType", feeType)
        put("feeAmount", feeAmount)
        put("paymentMode", paymentMode)
        put("receiptUtrNo", receiptUtrNo)
        put("declarationAccepted", if (declarationAccepted) 1 else 0)
        put("declarationPlace", declarationPlace)
        put("declarationDate", declarationDate)
        put("typedSignature", typedSignature)
        put("drawnSignaturePath", drawnSignaturePath)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
    }

    private fun Cursor.str(col: String): String = getString(getColumnIndexOrThrow(col)) ?: ""
    private fun Cursor.lng(col: String): Long = getLong(getColumnIndexOrThrow(col))
    private fun Cursor.num(col: String): Int = getInt(getColumnIndexOrThrow(col))
    private fun Cursor.bool(col: String): Boolean = num(col) != 0

    private fun Cursor.toMemberForm(): MemberFormEntity = MemberFormEntity(
        id = lng("id"),
        serialNumber = str("serialNumber"),
        applicationDate = str("applicationDate"),
        membershipCategory = str("membershipCategory"),
        passportPhotoPath = str("passportPhotoPath"),
        approvalStatus = str("approvalStatus"),
        fullName = str("fullName"),
        gender = str("gender"),
        fatherName = str("fatherName"),
        motherName = str("motherName"),
        dob = str("dob"),
        age = str("age"),
        maritalStatus = str("maritalStatus"),
        gotra = str("gotra"),
        pravara = str("pravara"),
        shakhaVeda = str("shakhaVeda"),
        bloodGroup = str("bloodGroup"),
        ancestralSasana = str("ancestralSasana"),
        highestEducation = str("highestEducation"),
        occupationsCsv = str("occupationsCsv"),
        designationOffice = str("designationOffice"),
        idProofType = str("idProofType"),
        idProofNumber = str("idProofNumber"),
        aadhaarNumber = str("aadhaarNumber"),
        mobileNumber = str("mobileNumber"),
        whatsappSameAsMobile = bool("whatsappSameAsMobile"),
        whatsappNumber = str("whatsappNumber"),
        permanentAddress = str("permanentAddress"),
        localHouseQuarter = str("localHouseQuarter"),
        localArea = str("localArea"),
        localSector = str("localSector"),
        localResidenceType = str("localResidenceType"),
        localPin = str("localPin"),
        localPoliceStation = str("localPoliceStation"),
        localLandmark = str("localLandmark"),
        emergencyName = str("emergencyName"),
        emergencyRelation = str("emergencyRelation"),
        emergencyPhone = str("emergencyPhone"),
        emergencyAddress = str("emergencyAddress"),
        kulaDevataDevi = str("kulaDevataDevi"),
        kulaPurohita = str("kulaPurohita"),
        yearsInRourkela = str("yearsInRourkela"),
        familyMembersJson = str("familyMembersJson"),
        totalMembersCount = num("totalMembersCount"),
        jointFamilyPhotoPath = str("jointFamilyPhotoPath"),
        higherEduTalentDetails = str("higherEduTalentDetails"),
        jobSeekerDetails = str("jobSeekerDetails"),
        matrimonialOptIn = bool("matrimonialOptIn"),
        matrimonialCandidateName = str("matrimonialCandidateName"),
        matrimonialCandidateGender = str("matrimonialCandidateGender"),
        matrimonialCandidateDobAge = str("matrimonialCandidateDobAge"),
        matrimonialCandidateQualification = str("matrimonialCandidateQualification"),
        matrimonialCandidateDetails = str("matrimonialCandidateDetails"),
        bloodDonor1Name = str("bloodDonor1Name"),
        bloodDonor1Group = str("bloodDonor1Group"),
        bloodDonor1Mobile = str("bloodDonor1Mobile"),
        bloodDonor2Name = str("bloodDonor2Name"),
        bloodDonor2Group = str("bloodDonor2Group"),
        bloodDonor2Mobile = str("bloodDonor2Mobile"),
        seniorDifferentlyAbledHelp = str("seniorDifferentlyAbledHelp"),
        assistanceNeededCsv = str("assistanceNeededCsv"),
        volunteerContributionCsv = str("volunteerContributionCsv"),
        attachedDocumentsCsv = str("attachedDocumentsCsv"),
        feeType = str("feeType"),
        feeAmount = str("feeAmount"),
        paymentMode = str("paymentMode"),
        receiptUtrNo = str("receiptUtrNo"),
        declarationAccepted = bool("declarationAccepted"),
        declarationPlace = str("declarationPlace"),
        declarationDate = str("declarationDate"),
        typedSignature = str("typedSignature"),
        drawnSignaturePath = str("drawnSignaturePath"),
        createdAt = lng("createdAt"),
        updatedAt = lng("updatedAt")
    )

    private fun Cursor.toMatrimonialProfile(): MatrimonialProfileEntity = MatrimonialProfileEntity(
        id = lng("id"),
        linkedMemberSerial = str("linkedMemberSerial"),
        profileType = str("profileType"),
        fullName = str("fullName"),
        dob = str("dob"),
        age = str("age"),
        height = str("height"),
        gotra = str("gotra"),
        pravara = str("pravara"),
        education = str("education"),
        occupation = str("occupation"),
        annualIncome = str("annualIncome"),
        workLocation = str("workLocation"),
        fatherName = str("fatherName"),
        motherName = str("motherName"),
        ancestralSasana = str("ancestralSasana"),
        contactPhone = str("contactPhone"),
        expectations = str("expectations"),
        createdAt = lng("createdAt")
    )

    private fun Cursor.toBloodDonor(): BloodDonorEntity = BloodDonorEntity(
        id = lng("id"),
        linkedMemberSerial = str("linkedMemberSerial"),
        donorName = str("donorName"),
        bloodGroup = str("bloodGroup"),
        age = str("age"),
        gender = str("gender"),
        mobile = str("mobile"),
        areaSector = str("areaSector"),
        lastDonationDate = str("lastDonationDate"),
        isAvailable = bool("isAvailable"),
        createdAt = lng("createdAt")
    )

    private fun Cursor.toBloodRequest(): BloodRequestEntity = BloodRequestEntity(
        id = lng("id"),
        patientName = str("patientName"),
        bloodGroup = str("bloodGroup"),
        unitsRequired = str("unitsRequired"),
        hospitalName = str("hospitalName"),
        wardOrBed = str("wardOrBed"),
        urgency = str("urgency"),
        attendantName = str("attendantName"),
        attendantPhone = str("attendantPhone"),
        notes = str("notes"),
        isFulfilled = bool("isFulfilled"),
        createdAt = lng("createdAt")
    )

    companion object {
        private const val DB_NAME = "byasakshetra_samaj_db"
        private const val DB_VERSION = 1

        @Volatile
        private var INSTANCE: SamajDatabase? = null

        fun getInstance(context: Context): SamajDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SamajDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
