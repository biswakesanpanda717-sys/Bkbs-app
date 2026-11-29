package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BloodDonorEntity
import com.example.data.local.BloodRequestEntity
import com.example.data.local.MatrimonialProfileEntity
import com.example.data.local.MemberFormEntity
import com.example.data.local.SamajDatabase
import com.example.data.model.ApprovalStatus
import com.example.data.model.FamilyMemberItem
import com.example.data.model.SamajStats
import com.example.data.repository.SamajRepository
import com.example.util.ExportResult
import com.example.util.IdCardExporter
import com.example.util.MediaStorageHelper
import com.example.util.OfficialPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class FormDraftState(
    val editingId: Long = 0L,
    val serialNumber: String = "BKBS2026/001",
    val applicationDate: String = todayFormatted(),
    val membershipCategory: String = "ସାଧାରଣ (Ordinary)",
    val passportPhotoPath: String = "",
    val approvalStatus: String = ApprovalStatus.PENDING.name,

    // Part 1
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
    val occupations: Set<String> = emptySet(),
    val designationOffice: String = "",
    val idProofType: String = "ଭୋଟର ପରିଚୟ ପତ୍ର / Voter ID",
    val idProofNumber: String = "",
    val aadhaarNumber: String = "",
    val mobileNumber: String = "",
    val whatsappSameAsMobile: Boolean = true,
    val whatsappNumber: String = "",
    val emailAddress: String = "",

    // Part 2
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

    // Part 3
    val familyMembers: List<FamilyMemberItem> = emptyList(),
    val jointFamilyPhotoPath: String = "",

    // Part 4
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

    // Part 5
    val assistanceNeeded: Set<String> = emptySet(),
    val volunteerContribution: Set<String> = emptySet(),

    // Part 6
    val attachedDocuments: Set<String> = emptySet(),

    // Part 7
    val feeType: String = "ଆଜୀବନ (Life)",
    val feeAmount: String = "",
    val paymentMode: String = "ନଗଦ (Cash)",
    val receiptUtrNo: String = "",

    // Part 8
    val declarationAccepted: Boolean = false,
    val declarationPlace: String = "Rourkela",
    val declarationDate: String = todayFormatted(),
    val typedSignature: String = "",
    val drawnSignaturePath: String = "",

    val activePartIndex: Int = 0, // 0..7 for Parts 1..8
    val isQuickMode: Boolean = false,
    val registerSelfAsBloodDonor: Boolean = true,
    val nameError: String? = null,
    val mobileError: String? = null,
    val emailError: String? = null,
    val bloodGroupError: String? = null,
    val addressError: String? = null,
    val isSaving: Boolean = false
) {
    val totalMembersCount: Int
        get() = 1 + familyMembers.size

    fun toEntity(): MemberFormEntity = MemberFormEntity(
        id = editingId,
        serialNumber = serialNumber,
        applicationDate = applicationDate,
        membershipCategory = membershipCategory,
        passportPhotoPath = passportPhotoPath,
        approvalStatus = approvalStatus,
        fullName = fullName.trim(),
        gender = gender,
        fatherName = fatherName.trim(),
        motherName = motherName.trim(),
        dob = dob.trim(),
        age = age.trim(),
        maritalStatus = maritalStatus,
        gotra = gotra.trim(),
        pravara = pravara.trim(),
        shakhaVeda = shakhaVeda.trim(),
        bloodGroup = bloodGroup.trim(),
        ancestralSasana = ancestralSasana.trim(),
        highestEducation = highestEducation.trim(),
        occupationsCsv = MemberFormEntity.encodeDelimited(occupations.toList()),
        designationOffice = designationOffice.trim(),
        idProofType = idProofType,
        idProofNumber = idProofNumber.trim(),
        aadhaarNumber = aadhaarNumber.trim(),
        mobileNumber = mobileNumber.trim(),
        whatsappSameAsMobile = whatsappSameAsMobile,
        whatsappNumber = if (whatsappSameAsMobile) mobileNumber.trim() else whatsappNumber.trim(),
        emailAddress = emailAddress.trim(),
        permanentAddress = permanentAddress.trim(),
        localHouseQuarter = localHouseQuarter.trim(),
        localArea = localArea.trim(),
        localSector = localSector.trim(),
        localResidenceType = localResidenceType,
        localPin = localPin.trim(),
        localPoliceStation = localPoliceStation.trim(),
        localLandmark = localLandmark.trim(),
        emergencyName = emergencyName.trim(),
        emergencyRelation = emergencyRelation.trim(),
        emergencyPhone = emergencyPhone.trim(),
        emergencyAddress = emergencyAddress.trim(),
        kulaDevataDevi = kulaDevataDevi.trim(),
        kulaPurohita = kulaPurohita.trim(),
        yearsInRourkela = yearsInRourkela.trim(),
        familyMembersJson = MemberFormEntity.encodeFamilyMembers(familyMembers),
        totalMembersCount = totalMembersCount,
        jointFamilyPhotoPath = jointFamilyPhotoPath,
        higherEduTalentDetails = higherEduTalentDetails.trim(),
        jobSeekerDetails = jobSeekerDetails.trim(),
        matrimonialOptIn = matrimonialOptIn,
        matrimonialCandidateName = matrimonialCandidateName.trim(),
        matrimonialCandidateGender = matrimonialCandidateGender,
        matrimonialCandidateDobAge = matrimonialCandidateDobAge.trim(),
        matrimonialCandidateQualification = matrimonialCandidateQualification.trim(),
        matrimonialCandidateDetails = matrimonialCandidateDetails.trim(),
        bloodDonor1Name = bloodDonor1Name.trim(),
        bloodDonor1Group = bloodDonor1Group.trim(),
        bloodDonor1Mobile = bloodDonor1Mobile.trim(),
        bloodDonor2Name = bloodDonor2Name.trim(),
        bloodDonor2Group = bloodDonor2Group.trim(),
        bloodDonor2Mobile = bloodDonor2Mobile.trim(),
        seniorDifferentlyAbledHelp = seniorDifferentlyAbledHelp.trim(),
        assistanceNeededCsv = MemberFormEntity.encodeDelimited(assistanceNeeded.toList()),
        volunteerContributionCsv = MemberFormEntity.encodeDelimited(volunteerContribution.toList()),
        attachedDocumentsCsv = MemberFormEntity.encodeDelimited(attachedDocuments.toList()),
        feeType = feeType,
        feeAmount = feeAmount.trim(),
        paymentMode = paymentMode,
        receiptUtrNo = receiptUtrNo.trim(),
        declarationAccepted = declarationAccepted,
        declarationPlace = declarationPlace.trim(),
        declarationDate = declarationDate.trim(),
        typedSignature = typedSignature.trim(),
        drawnSignaturePath = drawnSignaturePath
    )

    companion object {
        fun todayFormatted(): String =
            SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())

        fun fromEntity(e: MemberFormEntity): FormDraftState = FormDraftState(
            editingId = e.id,
            serialNumber = e.serialNumber,
            applicationDate = e.applicationDate,
            membershipCategory = e.membershipCategory,
            passportPhotoPath = e.passportPhotoPath,
            approvalStatus = e.approvalStatus,
            fullName = e.fullName,
            gender = e.gender,
            fatherName = e.fatherName,
            motherName = e.motherName,
            dob = e.dob,
            age = e.age,
            maritalStatus = e.maritalStatus,
            gotra = e.gotra,
            pravara = e.pravara,
            shakhaVeda = e.shakhaVeda,
            bloodGroup = e.bloodGroup,
            ancestralSasana = e.ancestralSasana,
            highestEducation = e.highestEducation,
            occupations = e.getOccupationsList().toSet(),
            designationOffice = e.designationOffice,
            idProofType = e.idProofType,
            idProofNumber = e.idProofNumber,
            aadhaarNumber = e.aadhaarNumber,
            mobileNumber = e.mobileNumber,
            whatsappSameAsMobile = e.whatsappSameAsMobile,
            whatsappNumber = e.whatsappNumber,
            emailAddress = e.emailAddress,
            permanentAddress = e.permanentAddress,
            localHouseQuarter = e.localHouseQuarter,
            localArea = e.localArea,
            localSector = e.localSector,
            localResidenceType = e.localResidenceType,
            localPin = e.localPin,
            localPoliceStation = e.localPoliceStation,
            localLandmark = e.localLandmark,
            emergencyName = e.emergencyName,
            emergencyRelation = e.emergencyRelation,
            emergencyPhone = e.emergencyPhone,
            emergencyAddress = e.emergencyAddress,
            kulaDevataDevi = e.kulaDevataDevi,
            kulaPurohita = e.kulaPurohita,
            yearsInRourkela = e.yearsInRourkela,
            familyMembers = e.getFamilyMembers(),
            jointFamilyPhotoPath = e.jointFamilyPhotoPath,
            higherEduTalentDetails = e.higherEduTalentDetails,
            jobSeekerDetails = e.jobSeekerDetails,
            matrimonialOptIn = e.matrimonialOptIn,
            matrimonialCandidateName = e.matrimonialCandidateName,
            matrimonialCandidateGender = e.matrimonialCandidateGender,
            matrimonialCandidateDobAge = e.matrimonialCandidateDobAge,
            matrimonialCandidateQualification = e.matrimonialCandidateQualification,
            matrimonialCandidateDetails = e.matrimonialCandidateDetails,
            bloodDonor1Name = e.bloodDonor1Name,
            bloodDonor1Group = e.bloodDonor1Group,
            bloodDonor1Mobile = e.bloodDonor1Mobile,
            bloodDonor2Name = e.bloodDonor2Name,
            bloodDonor2Group = e.bloodDonor2Group,
            bloodDonor2Mobile = e.bloodDonor2Mobile,
            seniorDifferentlyAbledHelp = e.seniorDifferentlyAbledHelp,
            assistanceNeeded = e.getAssistanceList().toSet(),
            volunteerContribution = e.getVolunteerList().toSet(),
            attachedDocuments = e.getAttachedDocsList().toSet(),
            feeType = e.feeType,
            feeAmount = e.feeAmount,
            paymentMode = e.paymentMode,
            receiptUtrNo = e.receiptUtrNo,
            declarationAccepted = e.declarationAccepted,
            declarationPlace = e.declarationPlace,
            declarationDate = e.declarationDate,
            typedSignature = e.typedSignature,
            drawnSignaturePath = e.drawnSignaturePath,
            activePartIndex = 0
        )
    }
}

data class UserFeedbackEvent(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val exportResult: ExportResult? = null
)

class SamajViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SamajDatabase.getInstance(application)
    private val repository = SamajRepository(
        memberFormDao = db.memberFormDao(),
        matrimonialDao = db.matrimonialDao(),
        bloodDonorDao = db.bloodDonorDao(),
        bloodRequestDao = db.bloodRequestDao()
    )

    val liveStats: StateFlow<SamajStats> = repository.liveStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SamajStats())

    val memberForms: StateFlow<List<MemberFormEntity>> = repository.allMemberForms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matrimonialProfiles: StateFlow<List<MatrimonialProfileEntity>> = repository.allMatrimonialProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bloodDonors: StateFlow<List<BloodDonorEntity>> = repository.allBloodDonors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bloodRequests: StateFlow<List<BloodRequestEntity>> = repository.allBloodRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _formDraft = MutableStateFlow(FormDraftState())
    val formDraft: StateFlow<FormDraftState> = _formDraft.asStateFlow()

    private val _idCardMember = MutableStateFlow<MemberFormEntity?>(null)
    val idCardMember: StateFlow<MemberFormEntity?> = _idCardMember.asStateFlow()

    private val _feedback = MutableStateFlow<UserFeedbackEvent?>(null)
    val feedback: StateFlow<UserFeedbackEvent?> = _feedback.asStateFlow()

    init {
        refreshNextSerialIfNew()
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
        if (index == 1 && _formDraft.value.editingId == 0L) {
            refreshNextSerialIfNew()
        }
    }

    fun dismissFeedback() {
        _feedback.value = null
    }

    fun refreshNextSerialIfNew() {
        viewModelScope.launch {
            if (_formDraft.value.editingId == 0L) {
                val nextSerial = repository.generateNextSerialNumber()
                _formDraft.update { it.copy(serialNumber = nextSerial) }
            }
        }
    }

    fun updateDraft(transform: (FormDraftState) -> FormDraftState) {
        _formDraft.update(transform)
    }

    fun updateDobAndAutoAge(dobString: String) {
        val calculatedAge = calculateAgeFromDob(dobString)
        _formDraft.update {
            it.copy(
                dob = dobString,
                age = calculatedAge ?: it.age
            )
        }
    }

    fun setPassportPhotoFromPicker(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = MediaStorageHelper.copyPickedPhotoToInternalStorage(getApplication(), uri, "passport")
            if (path != null) {
                _formDraft.update { it.copy(passportPhotoPath = path) }
            }
        }
    }

    fun setJointFamilyPhotoFromPicker(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = MediaStorageHelper.copyPickedPhotoToInternalStorage(getApplication(), uri, "family")
            if (path != null) {
                _formDraft.update { it.copy(jointFamilyPhotoPath = path) }
            }
        }
    }

    fun saveDrawnSignatureBitmap(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = MediaStorageHelper.saveSignatureBitmap(getApplication(), bitmap)
            if (path != null) {
                _formDraft.update { it.copy(drawnSignaturePath = path) }
            }
        }
    }

    fun clearDrawnSignature() {
        _formDraft.update { it.copy(drawnSignaturePath = "") }
    }

    fun addFamilyMemberRow() {
        _formDraft.update {
            it.copy(familyMembers = it.familyMembers + FamilyMemberItem())
        }
    }

    fun updateFamilyMemberRow(index: Int, updated: FamilyMemberItem) {
        _formDraft.update { state ->
            val list = state.familyMembers.toMutableList()
            if (index in list.indices) {
                list[index] = updated
            }
            state.copy(familyMembers = list)
        }
    }

    fun removeFamilyMemberRow(index: Int) {
        _formDraft.update { state ->
            val list = state.familyMembers.toMutableList()
            if (index in list.indices) {
                list.removeAt(index)
            }
            state.copy(familyMembers = list)
        }
    }

    fun startNewForm() {
        viewModelScope.launch {
            val nextSerial = repository.generateNextSerialNumber()
            _formDraft.value = FormDraftState(serialNumber = nextSerial)
            _selectedTab.value = 1
        }
    }

    fun editExistingForm(form: MemberFormEntity) {
        _formDraft.value = FormDraftState.fromEntity(form)
        _selectedTab.value = 1
    }

    fun saveCurrentForm(generatePdf: Boolean) {
        val current = _formDraft.value
        val digitsOnlyMobile = current.mobileNumber.filter { it.isDigit() }
        val emailClean = current.emailAddress.trim()

        val nameErr = if (current.fullName.isBlank()) "ସମ୍ପୂର୍ଣ୍ଣ ନାମ ଆବଶ୍ୟକ / Full Name is required" else null
        val mobileErr = when {
            current.mobileNumber.isBlank() -> "ମୋବାଇଲ୍ ନମ୍ବର ଆବଶ୍ୟକ / Mobile Number is required"
            digitsOnlyMobile.length < 10 -> "୧୦ ଅଙ୍କ ବିଶିଷ୍ଟ ବୈଧ ମୋବାଇଲ୍ ନମ୍ବର ଦିଅନ୍ତୁ / Enter valid 10-digit mobile"
            else -> null
        }
        val emailErr = if (emailClean.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(emailClean).matches()) {
            "ବୈଧ ଇମେଲ୍ ଠିକଣା ଦିଅନ୍ତୁ / Enter a valid email address"
        } else null
        val bloodErr = if (current.isQuickMode && current.bloodGroup.isBlank()) {
            "ରକ୍ତ ବର୍ଗ ବାଛନ୍ତୁ / Please select Blood Group"
        } else null
        val addressErr = if (
            current.isQuickMode &&
            current.localArea.isBlank() &&
            current.localHouseQuarter.isBlank() &&
            current.permanentAddress.isBlank()
        ) {
            "ସ୍ଥାନୀୟ କିମ୍ବା ସ୍ଥାୟୀ ଠିକଣା ଲେଖନ୍ତୁ / Please enter Local or Permanent Address"
        } else null

        _formDraft.update {
            it.copy(
                nameError = nameErr,
                mobileError = mobileErr,
                emailError = emailErr,
                bloodGroupError = bloodErr,
                addressError = addressErr
            )
        }

        if (nameErr != null || mobileErr != null || emailErr != null || bloodErr != null || addressErr != null) {
            val firstMsg = nameErr ?: mobileErr ?: emailErr ?: bloodErr ?: addressErr ?: "Please check required fields"
            _feedback.value = UserFeedbackEvent(message = firstMsg)
            if (!current.isQuickMode) {
                _formDraft.update { it.copy(activePartIndex = 0) }
            }
            return
        }

        if (!current.isQuickMode && !current.declarationAccepted) {
            _feedback.value = UserFeedbackEvent(
                message = "ଦୟାକରି ଭାଗ-୮ ଘୋଷଣାପତ୍ର ସ୍ୱୀକାର କରନ୍ତୁ / Please accept the Declaration in Part 8"
            )
            _formDraft.update { it.copy(activePartIndex = 7) }
            return
        }

        viewModelScope.launch {
            _formDraft.update { it.copy(isSaving = true) }
            val preparedDraft = if (current.isQuickMode) {
                current.copy(
                    declarationAccepted = true,
                    typedSignature = current.typedSignature.ifBlank { current.fullName.trim() },
                    bloodDonor1Name = if (current.registerSelfAsBloodDonor && current.bloodDonor1Name.isBlank()) current.fullName.trim() else current.bloodDonor1Name,
                    bloodDonor1Group = if (current.registerSelfAsBloodDonor && current.bloodDonor1Group.isBlank()) current.bloodGroup.trim() else current.bloodDonor1Group,
                    bloodDonor1Mobile = if (current.registerSelfAsBloodDonor && current.bloodDonor1Mobile.isBlank()) current.mobileNumber.trim() else current.bloodDonor1Mobile
                )
            } else {
                current
            }

            val savedEntity = withContext(Dispatchers.IO) {
                repository.saveMemberForm(preparedDraft.toEntity())
            }
            val pdfResult = if (generatePdf) {
                withContext(Dispatchers.IO) {
                    OfficialPdfGenerator.generateAndSaveMemberPdf(getApplication(), savedEntity)
                }
            } else {
                null
            }

            // Prepare fresh form with next auto-incremented serial number
            val nextSerial = withContext(Dispatchers.IO) {
                repository.generateNextSerialNumber()
            }
            _formDraft.value = FormDraftState(
                serialNumber = nextSerial,
                isQuickMode = current.isQuickMode
            )

            val msg = when {
                pdfResult != null && pdfResult.success ->
                    "ସଂରକ୍ଷିତ: ${savedEntity.serialNumber} • A4 PDF saved to ${pdfResult.displayPath}"
                pdfResult != null ->
                    "Saved ${savedEntity.serialNumber}, PDF error: ${pdfResult.errorMessage}"
                else ->
                    "ସଦସ୍ୟତା ଫର୍ମ ସଂରକ୍ଷିତ ହେଲା / Saved locally: ${savedEntity.serialNumber}"
            }
            _feedback.value = UserFeedbackEvent(message = msg, exportResult = pdfResult)
            _selectedTab.value = 2 // Jump to Saved Records to view/manage
        }
    }

    fun redownloadFormPdf(form: MemberFormEntity) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                OfficialPdfGenerator.generateAndSaveMemberPdf(getApplication(), form)
            }
            _feedback.value = if (result.success) {
                UserFeedbackEvent(
                    message = "A4 PDF ଡାଉନଲୋଡ୍ ହେଲା / Saved: ${result.displayPath}",
                    exportResult = result
                )
            } else {
                UserFeedbackEvent(message = "PDF Error: ${result.errorMessage}")
            }
        }
    }

    fun updateMemberApproval(id: Long, status: ApprovalStatus) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateApprovalStatus(id, status)
        }
    }

    fun deleteMemberForm(form: MemberFormEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMemberForm(form)
            val nextSerial = repository.generateNextSerialNumber()
            if (_formDraft.value.editingId == 0L) {
                _formDraft.update { it.copy(serialNumber = nextSerial) }
            }
            _feedback.value = UserFeedbackEvent(message = "Deleted ${form.serialNumber}")
        }
    }

    fun openIdCard(form: MemberFormEntity) {
        _idCardMember.value = form
    }

    fun closeIdCard() {
        _idCardMember.value = null
    }

    fun exportIdCardPdf(form: MemberFormEntity) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                IdCardExporter.exportIdCardPdfToDownloads(getApplication(), form)
            }
            _feedback.value = if (res.success) {
                UserFeedbackEvent(message = "ID Card PDF saved: ${res.displayPath}", exportResult = res)
            } else {
                UserFeedbackEvent(message = "Export error: ${res.errorMessage}")
            }
        }
    }

    fun exportIdCardImage(form: MemberFormEntity) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                IdCardExporter.exportIdCardImageToDownloads(getApplication(), form)
            }
            _feedback.value = if (res.success) {
                UserFeedbackEvent(message = "ID Card PNG saved: ${res.displayPath}", exportResult = res)
            } else {
                UserFeedbackEvent(message = "Export error: ${res.errorMessage}")
            }
        }
    }

    // Matrimonial CRUD
    fun saveMatrimonialProfile(profile: MatrimonialProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveMatrimonialProfile(profile)
            _feedback.value = UserFeedbackEvent(
                message = "ବିବାହ ପ୍ରୋଫାଇଲ୍ ସଂରକ୍ଷିତ ହେଲା / Matrimonial profile saved"
            )
        }
    }

    fun deleteMatrimonialProfile(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMatrimonialProfile(id)
        }
    }

    // Blood Donors CRUD
    fun saveBloodDonor(donor: BloodDonorEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveBloodDonor(donor)
            _feedback.value = UserFeedbackEvent(
                message = "ରକ୍ତଦାତା ପଞ୍ଜୀକୃତ ହେଲେ / Blood donor registered (${donor.bloodGroup})"
            )
        }
    }

    fun toggleBloodDonorAvailability(id: Long, available: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleBloodDonorAvailability(id, available)
        }
    }

    fun deleteBloodDonor(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBloodDonor(id)
        }
    }

    // Urgent Blood Requests CRUD
    fun saveBloodRequest(request: BloodRequestEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveBloodRequest(request)
            _feedback.value = UserFeedbackEvent(
                message = "ଜରୁରୀ ରକ୍ତ ଅନୁରୋଧ ପ୍ରକାଶିତ ହେଲା / Urgent request posted (${request.bloodGroup})"
            )
        }
    }

    fun toggleBloodRequestFulfilled(id: Long, fulfilled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleBloodRequestFulfilled(id, fulfilled)
        }
    }

    fun deleteBloodRequest(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBloodRequest(id)
        }
    }

    companion object {
        fun calculateAgeFromDob(dobString: String): String? {
            val clean = dobString.trim()
            if (clean.isBlank()) return null
            val formats = listOf("dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd")
            for (fmt in formats) {
                val parsed = runCatching {
                    SimpleDateFormat(fmt, Locale.US).apply { isLenient = false }.parse(clean)
                }.getOrNull()
                if (parsed != null) {
                    val dobCal = Calendar.getInstance().apply { time = parsed }
                    val today = Calendar.getInstance()
                    var age = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
                    if (today.get(Calendar.DAY_OF_YEAR) < dobCal.get(Calendar.DAY_OF_YEAR)) {
                        age--
                    }
                    if (age in 0..120) return age.toString()
                }
            }
            return null
        }
    }
}
