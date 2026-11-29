package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.data.model.FamilyMemberItem
import org.json.JSONArray
import org.json.JSONObject

@Entity(
    tableName = "member_forms",
    indices = [
        Index(value = ["serialNumber"], unique = true),
        Index(value = ["fullName"]),
        Index(value = ["bloodGroup"]),
        Index(value = ["mobileNumber"])
    ]
)
data class MemberFormEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val serialNumber: String = "",
    val applicationDate: String = "",
    val membershipCategory: String = "ସାଧାରଣ (Ordinary)",
    val passportPhotoPath: String = "",
    val approvalStatus: String = "PENDING",

    // Part 1: Head of Family Details (ଭାଗ-୧)
    val fullName: String = "",
    val gender: String = "ପୁରୁଷ / Male",
    val fatherName: String = "",
    val motherName: String = "",
    val dob: String = "",
    val age: String = "",
    val maritalStatus: String = "ବିବାହିତ / Married",
    val gotra: String = "",
    val pravara: String = "",
    val shakhaVeda: String = "",
    val bloodGroup: String = "",
    val ancestralSasana: String = "",
    val highestEducation: String = "",
    val occupationsCsv: String = "",
    val designationOffice: String = "",
    val idProofType: String = "ଭୋଟର ପରିଚୟ ପତ୍ର / Voter ID",
    val idProofNumber: String = "",
    val aadhaarNumber: String = "",
    val mobileNumber: String = "",
    val whatsappSameAsMobile: Boolean = true,
    val whatsappNumber: String = "",
    @ColumnInfo(defaultValue = "")
    val emailAddress: String = "",

    // Part 2: Address & Kula Parampara (ଭାଗ-୨)
    val permanentAddress: String = "",
    val localHouseQuarter: String = "",
    val localArea: String = "",
    val localSector: String = "",
    val localResidenceType: String = "ନିଜସ୍ୱ / Own",
    val localPin: String = "769042",
    val localPoliceStation: String = "",
    val localLandmark: String = "",
    val emergencyName: String = "",
    val emergencyRelation: String = "",
    val emergencyPhone: String = "",
    val emergencyAddress: String = "",
    val kulaDevataDevi: String = "",
    val kulaPurohita: String = "",
    val yearsInRourkela: String = "",

    // Part 3: Family Members (ଭାଗ-୩)
    val familyMembersJson: String = "[]",
    val totalMembersCount: Int = 1,
    val jointFamilyPhotoPath: String = "",

    // Part 4: Special Information (ଭାଗ-୪)
    val higherEduTalentDetails: String = "",
    val jobSeekerDetails: String = "",
    val matrimonialOptIn: Boolean = false,
    val matrimonialCandidateName: String = "",
    val matrimonialCandidateGender: String = "ବର / Groom",
    val matrimonialCandidateDobAge: String = "",
    val matrimonialCandidateQualification: String = "",
    val matrimonialCandidateDetails: String = "",
    val bloodDonor1Name: String = "",
    val bloodDonor1Group: String = "",
    val bloodDonor1Mobile: String = "",
    val bloodDonor2Name: String = "",
    val bloodDonor2Group: String = "",
    val bloodDonor2Mobile: String = "",
    val seniorDifferentlyAbledHelp: String = "",

    // Part 5: Assistance & Volunteer (ଭାଗ-୫)
    val assistanceNeededCsv: String = "",
    val volunteerContributionCsv: String = "",

    // Part 6: Attached Documents Checklist (ଭାଗ-୬)
    val attachedDocumentsCsv: String = "",

    // Part 7: Membership Fee (ଭାଗ-୭)
    val feeType: String = "ଆଜୀବନ (Life)",
    val feeAmount: String = "",
    val paymentMode: String = "ନଗଦ (Cash)",
    val receiptUtrNo: String = "",

    // Part 8: Declaration & Signature (ଭାଗ-୮)
    val declarationAccepted: Boolean = false,
    val declarationPlace: String = "Rourkela",
    val declarationDate: String = "",
    val typedSignature: String = "",
    val drawnSignaturePath: String = "",

    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getLocalFullAddress(): String {
        val parts = listOfNotNull(
            localHouseQuarter.takeIf { it.isNotBlank() },
            localArea.takeIf { it.isNotBlank() },
            localSector.takeIf { it.isNotBlank() }?.let { "Sector: $it" },
            localLandmark.takeIf { it.isNotBlank() }?.let { "Near $it" },
            localPoliceStation.takeIf { it.isNotBlank() }?.let { "PS: $it" },
            localPin.takeIf { it.isNotBlank() }?.let { "Rourkela - $it" }
        )
        return parts.joinToString(", ")
    }

    fun getFamilyMembers(): List<FamilyMemberItem> {
        if (familyMembersJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(familyMembersJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        FamilyMemberItem(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            name = obj.optString("name", ""),
                            relation = obj.optString("relation", ""),
                            gender = obj.optString("gender", ""),
                            age = obj.optString("age", ""),
                            maritalStatus = obj.optString("maritalStatus", ""),
                            education = obj.optString("education", ""),
                            occupation = obj.optString("occupation", ""),
                            bloodGroup = obj.optString("bloodGroup", ""),
                            idNumber = obj.optString("idNumber", ""),
                            mobile = obj.optString("mobile", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun getOccupationsList(): List<String> = parseDelimited(occupationsCsv)
    fun getAssistanceList(): List<String> = parseDelimited(assistanceNeededCsv)
    fun getVolunteerList(): List<String> = parseDelimited(volunteerContributionCsv)
    fun getAttachedDocsList(): List<String> = parseDelimited(attachedDocumentsCsv)

    companion object {
        private const val DELIM = "|||"

        fun encodeDelimited(items: List<String>): String =
            items.filter { it.isNotBlank() }.joinToString(DELIM)

        fun parseDelimited(encoded: String): List<String> =
            if (encoded.isBlank()) emptyList() else encoded.split(DELIM).filter { it.isNotBlank() }

        fun encodeFamilyMembers(list: List<FamilyMemberItem>): String {
            val arr = JSONArray()
            list.forEach { m ->
                val obj = JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("relation", m.relation)
                    put("gender", m.gender)
                    put("age", m.age)
                    put("maritalStatus", m.maritalStatus)
                    put("education", m.education)
                    put("occupation", m.occupation)
                    put("bloodGroup", m.bloodGroup)
                    put("idNumber", m.idNumber)
                    put("mobile", m.mobile)
                }
                arr.put(obj)
            }
            return arr.toString()
        }
    }
}

@Entity(tableName = "matrimonial_profiles")
data class MatrimonialProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val linkedMemberSerial: String = "",
    val profileType: String = "ବର / Groom", // "ବର / Groom" or "କନ୍ୟା / Bride"
    val fullName: String = "",
    val dob: String = "",
    val age: String = "",
    val height: String = "",
    val gotra: String = "",
    val pravara: String = "",
    val education: String = "",
    val occupation: String = "",
    val annualIncome: String = "",
    val workLocation: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val ancestralSasana: String = "",
    val contactPhone: String = "",
    val expectations: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blood_donors")
data class BloodDonorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val linkedMemberSerial: String = "",
    val donorName: String = "",
    val bloodGroup: String = "",
    val age: String = "",
    val gender: String = "ପୁରୁଷ / Male",
    val mobile: String = "",
    val areaSector: String = "",
    val lastDonationDate: String = "",
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blood_requests")
data class BloodRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val patientName: String = "",
    val bloodGroup: String = "",
    val unitsRequired: String = "1",
    val hospitalName: String = "",
    val wardOrBed: String = "",
    val urgency: String = "ଜରୁରୀ / Urgent", // "ଅତି ଜରୁରୀ / Critical" or "ଜରୁରୀ / Urgent"
    val attendantName: String = "",
    val attendantPhone: String = "",
    val notes: String = "",
    val isFulfilled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "family_members",
    foreignKeys = [
        ForeignKey(
            entity = MemberFormEntity::class,
            parentColumns = ["id"],
            childColumns = ["memberFormId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["memberFormId"]), Index(value = ["bloodGroup"])]
)
data class FamilyMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val memberFormId: Long,
    val name: String = "",
    val relation: String = "",
    val gender: String = "",
    val age: String = "",
    val maritalStatus: String = "",
    val education: String = "",
    val occupation: String = "",
    val bloodGroup: String = "",
    val idNumber: String = "",
    val mobile: String = ""
)

data class MemberWithFamily(
    @Embedded val member: MemberFormEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "memberFormId"
    )
    val familyMembers: List<FamilyMemberEntity>
)
