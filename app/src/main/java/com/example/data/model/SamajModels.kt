package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class FamilyMemberItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val relation: String = "",
    val gender: String = "ପୁରୁଷ / Male",
    val age: String = "",
    val maritalStatus: String = "ଅବିବାହିତ / Unmarried",
    val education: String = "",
    val occupation: String = "",
    val bloodGroup: String = "",
    val idNumber: String = "",
    val mobile: String = ""
)

enum class ApprovalStatus(val odia: String, val english: String) {
    PENDING("ବିଚାରାଧୀନ", "Pending"),
    APPROVED("ଅନୁମୋଦିତ", "Approved"),
    REJECTED("ନାକଚ", "Rejected");

    fun bilingual(): String = "$odia ($english)"

    companion object {
        fun fromString(value: String): ApprovalStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

enum class MembershipCategory(val odia: String, val english: String) {
    ORDINARY("ସାଧାରଣ", "Ordinary"),
    LIFE("ଆଜୀବନ", "Life"),
    HONORARY("ସମ୍ମାନନୀୟ", "Honorary");

    fun bilingual(): String = "$odia ($english)"
}

@Immutable
data class SamajStats(
    val registeredFamilies: Int = 0,
    val totalMembers: Int = 0,
    val matrimonialProfiles: Int = 0,
    val bloodDonors: Int = 0
)

@Immutable
data class ServicePillar(
    val id: String,
    val titleOr: String,
    val titleEn: String,
    val descriptionOr: String,
    val descriptionEn: String,
    val targetTabIndex: Int? = null
)

object SamajConstants {
    const val INVOCATION = "॥ ଶ୍ରୀ ଗଣେଶାୟ ନମଃ ॥   ॥ ଶ୍ରୀ ବ୍ରହ୍ମଣେ ନମଃ ॥"
    const val MOTTO_OR = "॥ ସଂଘେ ଶକ୍ତିଃ କଳୌ ଯୁଗେ ॥"
    const val MOTTO_EN = "Strength Lies in Unity in the Kali Yuga"
    const val SAMAJ_NAME_EN = "BYASAKSHETRA BRAHMANA SAMAJ"
    const val SAMAJ_NAME_OR = "ବ୍ୟାସକ୍ଷେତ୍ର ବ୍ରାହ୍ମଣ ସମାଜ"
    const val OFFICE_ADDRESS_EN = "Office: Jhirpani, Rourkela, Sundargarh - 769042"
    const val OFFICE_ADDRESS_OR = "କାର୍ଯ୍ୟାଳୟ: ଝିରପାଣି, ରାଉରକେଲା, ସୁନ୍ଦରଗଡ଼ - ୭୬୯୦୪୨"
    const val OFFICE_EMAIL = "bkbs.2724@gmail.com"
    const val SERIAL_PREFIX = "BKBS2026/"

    const val DECLARATION_OR =
        "ମୁଁ ଏତଦ୍ୱାରା ଘୋଷଣା କରୁଅଛି ଯେ ଉପରୋକ୍ତ ସମସ୍ତ ତଥ୍ୟ ମୋର ଜ୍ଞାନ ଓ ବିଶ୍ୱାସ ଅନୁଯାୟୀ ସମ୍ପୂର୍ଣ୍ଣ ସତ୍ୟ ଅଟେ। ମୁଁ ବ୍ୟାସକ୍ଷେତ୍ର ବ୍ରାହ୍ମଣ ସମାଜର ନୀତି, ନିୟମ ଓ ଶୃଙ୍ଖଳା ମାନି ଚଳିବାକୁ ପ୍ରତିଶ୍ରୁତିବଦ୍ଧ।"
    const val DECLARATION_EN =
        "I hereby declare that all information furnished above is true and correct to the best of my knowledge and belief. I pledge to abide by the constitution, rules, and discipline of Byasakshetra Brahmana Samaj."

    val GENDERS = listOf("ପୁରୁଷ / Male", "ମହିଳା / Female", "ଅନ୍ୟାନ୍ୟ / Other")

    val MARITAL_STATUSES = listOf(
        "ବିବାହିତ / Married",
        "ଅବିବାହିତ / Unmarried",
        "ବିଧବା / ବିଧୁର / Widowed"
    )

    val BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    val COMMON_GOTRAS = listOf(
        "ଭରଦ୍ୱାଜ / Bharadwaj",
        "କାଶ୍ୟପ / Kashyap",
        "ଆତ୍ରେୟ / Atreya",
        "ବଶିଷ୍ଠ / Vasishtha",
        "କୌଶିକ / Kaushik",
        "ପରାଶର / Parashar",
        "ଗୌତମ / Gautama",
        "ନାଗସ / Nagasa",
        "ମୁଦ୍ଗଲ / Mudgala",
        "ଶାଣ୍ଡିଲ୍ୟ / Shandilya",
        "କୌଣ୍ଡିନ୍ୟ / Kaundinya",
        "ବତ୍ସ / Vatsa",
        "ଗର୍ଗ / Garga",
        "ଅନ୍ୟାନ୍ୟ / Other"
    )

    val VEDA_SHAKHAS = listOf(
        "ଋଗ୍‌ବେଦ (ଶାକଳ) / Rigveda",
        "ଶୁକ୍ଳ ଯଜୁର୍ବେଦ (କାଣ୍ୱ) / Shukla Yajurveda (Kanva)",
        "ଶୁକ୍ଳ ଯଜୁର୍ବେଦ (ମାଧ୍ୟନ୍ଦିନ) / Shukla Yajurveda (Madhyandina)",
        "କୃଷ୍ଣ ଯଜୁର୍ବେଦ / Krishna Yajurveda",
        "ସାମବେଦ (କୌଥୁମ) / Samaveda (Kauthuma)",
        "ଅଥର୍ବବେଦ / Atharvaveda"
    )

    val OCCUPATIONS = listOf(
        "ସରକାରୀ (Govt. Service)",
        "ବେସରକାରୀ (Private Service)",
        "ବ୍ୟବସାୟ (Business)",
        "ପୌରୋହିତ୍ୟ (Purohitya)",
        "କୃଷି (Agriculture)"
    )

    val ID_PROOF_TYPES = listOf(
        "ଭୋଟର ପରିଚୟ ପତ୍ର / Voter ID",
        "ପାନ୍ କାର୍ଡ / PAN Card",
        "ଡ୍ରାଇଭିଂ ଲାଇସେନ୍ସ / Driving License",
        "ପାସପୋର୍ଟ / Passport",
        "କର୍ମଚାରୀ ପରିଚୟ ପତ୍ର / Employee ID"
    )

    val RESIDENCE_TYPES = listOf(
        "ନିଜସ୍ୱ / Own",
        "ଭଡ଼ା / Rent",
        "କ୍ୱାର୍ଟର / Quarter"
    )

    val ASSISTANCE_OPTIONS = listOf(
        "୧. ଶିକ୍ଷା ଓ ବୃତ୍ତି ସହାୟତା (Education & Scholarship)",
        "୨. ଚାକିରି ଓ ନିଯୁକ୍ତି ମାର୍ଗଦର୍ଶନ (Employment Guidance)",
        "୩. ବିବାହ ସମ୍ବନ୍ଧ ସହାୟତା (Marriage Assistance)",
        "୪. ରକ୍ତ ଓ ଜରୁରୀ ଚିକିତ୍ସା ସହାୟତା (Blood & Medical Help)",
        "୫. ବରିଷ୍ଠ ନାଗରିକ ଓ ଭିନ୍ନକ୍ଷମ ସେବା (Senior Citizen Care)",
        "୬. ପୌରୋହିତ୍ୟ ଓ ବୈଦିକ କର୍ମକାଣ୍ଡ (Vedic Rituals & Purohitya)",
        "୭. ଆଇନଗତ ଓ ସରକାରୀ ଯୋଜନା ସହାୟତା (Legal & Welfare Schemes)"
    )

    val VOLUNTEER_OPTIONS = listOf(
        "୧. ଶିକ୍ଷାଦାନ ଓ ଛାତ୍ର ମାର୍ଗଦର୍ଶନ (Teaching & Mentoring)",
        "୨. ରକ୍ତଦାନ ଓ ସ୍ୱାସ୍ଥ୍ୟ ଶିବିର (Blood Donation & Health Camps)",
        "୩. ସାମାଜିକ ଓ ସାଂସ୍କୃତିକ ସଂଯୋଜନା (Cultural & Social Events)",
        "୪. ବୈଦିକ ପାଠଶାଳା ଓ ପୌରୋହିତ୍ୟ (Vedic Culture & Purohitya)",
        "୫. ବରିଷ୍ଠ ନାଗରିକ ସେବା ଦଳ (Senior Citizen Seva)",
        "୬. ଆର୍ଥିକ ଓ ସମାଜ କଲ୍ୟାଣ ସହଯୋଗ (Financial / Community Seva)"
    )

    val DOCUMENT_CHECKLIST = listOf(
        "୧. ପାସପୋର୍ଟ ସାଇଜ୍ ଫଟୋ (Passport Size Photo)",
        "୨. ଆଧାର କାର୍ଡ ନକଲ (Aadhaar Card Copy)",
        "୩. ସ୍ଥାନୀୟ ଠିକଣା ପ୍ରମାଣପତ୍ର (Local Address / Quarter Proof)",
        "୪. ସରକାରୀ ପରିଚୟ ପତ୍ର (Voter ID / PAN / DL Copy)",
        "୫. ଶିକ୍ଷା / ବୃତ୍ତି ପ୍ରମାଣପତ୍ର (Education / Employment Proof)",
        "୬. ସଦସ୍ୟତା ଶୁଳ୍କ ରସିଦ୍ (Membership Fee Receipt / UTR)"
    )

    val FEE_TYPES = listOf("ଆଜୀବନ (Life)", "ବାର୍ଷିକ (Annual)")
    val PAYMENT_MODES = listOf("ନଗଦ (Cash)", "ୟୁପିଆଇ ଅନଲାଇନ୍ (UPI Online)")

    val ROURKELA_HOSPITALS = listOf(
        "Ispat General Hospital (IGH), Sector-19",
        "Rourkela Govt. Hospital (RGH), Panposh",
        "Hi-Tech Medical College & Hospital, Civil Township",
        "CWS Hospital, Jagda",
        "JP Hospital & Research Centre, Dandiapali",
        "Shanti Memorial Hospital, Uditnagar"
    )

    val SERVICE_PILLARS = listOf(
        ServicePillar(
            id = "education",
            titleOr = "ଶିକ୍ଷା ଓ ବୃତ୍ତି",
            titleEn = "Education",
            descriptionOr = "ମେଧାବୀ ଛାତ୍ରଛାତ୍ରୀଙ୍କୁ ବୃତ୍ତି, ଉଚ୍ଚଶିକ୍ଷା ମାର୍ଗଦର୍ଶନ ଓ ପାଠାଗାର ସହାୟତା।",
            descriptionEn = "Scholarships, competitive coaching guidance & academic mentorship for youth.",
            targetTabIndex = 1
        ),
        ServicePillar(
            id = "employment",
            titleOr = "ନିଯୁକ୍ତି ସହାୟତା",
            titleEn = "Employment",
            descriptionOr = "ଯୁବକ-ଯୁବତୀଙ୍କ ପାଇଁ କର୍ମସଂସ୍ଥାନ, ଦକ୍ଷତା ବିକାଶ ଓ ବୃତ୍ତିଗତ ନେଟୱାର୍କ।",
            descriptionEn = "Career referrals, skill workshops & job seeker placement network.",
            targetTabIndex = 1
        ),
        ServicePillar(
            id = "marriage",
            titleOr = "ବିବାହ ସହାୟତା",
            titleEn = "Marriage Assistance",
            descriptionOr = "ଗୋତ୍ର ଓ କୁଳ ପରମ୍ପରା ଅନୁଯାୟୀ ବିଶ୍ୱସ୍ତ ବର-କନ୍ୟା ପରିଚୟ ମଞ୍ଚ।",
            descriptionEn = "Trusted community matrimonial directory with Gotra & family matching.",
            targetTabIndex = 3
        ),
        ServicePillar(
            id = "blood",
            titleOr = "ରକ୍ତଭଣ୍ଡାର ସେବା",
            titleEn = "Blood Bank",
            descriptionOr = "ରାଉରକେଲା ଡାକ୍ତରଖାନା ପାଇଁ ୨୪×୭ ଜରୁରୀ ରକ୍ତଦାତା ନେଟୱାର୍କ।",
            descriptionEn = "24x7 Rourkela donor directory & urgent hospital blood coordination.",
            targetTabIndex = 4
        ),
        ServicePillar(
            id = "vedic",
            titleOr = "ବୈଦିକ ସଂସ୍କୃତି ଓ ପୌରୋହିତ୍ୟ",
            titleEn = "Vedic Culture & Purohitya",
            descriptionOr = "ବେଦପାଠ, ଯଜ୍ଞ, ପର୍ବପର୍ବାଣି ଓ ସନାତନ ସଂସ୍କାରର ସଂରକ୍ଷଣ।",
            descriptionEn = "Preserving Vedic traditions, sacred rituals, Upanayana & Purohitya.",
            targetTabIndex = 1
        ),
        ServicePillar(
            id = "senior",
            titleOr = "ବରିଷ୍ଠ ନାଗରିକ ସେବା",
            titleEn = "Senior Citizen Care",
            descriptionOr = "ବୟୋଜ୍ୟେଷ୍ଠ ଓ ଭିନ୍ନକ୍ଷମ ସଦସ୍ୟଙ୍କ ସ୍ୱାସ୍ଥ୍ୟ, ଯତ୍ନ ଓ ସମ୍ମାନଜନକ ସହାୟତା।",
            descriptionEn = "Health checkups, companionship & emergency care for elders.",
            targetTabIndex = 1
        )
    )
}
