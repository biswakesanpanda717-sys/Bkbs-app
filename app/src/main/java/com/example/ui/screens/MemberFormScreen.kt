package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MembershipCategory
import com.example.data.model.SamajConstants
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.BilingualTextField
import com.example.ui.components.DateInputField
import com.example.ui.components.MiniSamajSealHeader
import com.example.ui.components.PhotoPickerCard
import com.example.ui.components.SacredInvocationStrip
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBg
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmSandSurface
import com.example.ui.viewmodel.FormDraftState
import com.example.ui.viewmodel.SamajViewModel

private val PART_TABS = listOf(
    "ଭାଗ-୧" to "Head",
    "ଭାଗ-୨" to "Address",
    "ଭାଗ-୩" to "Family",
    "ଭାଗ-୪" to "Special",
    "ଭାଗ-୫" to "Seva",
    "ଭାଗ-୬" to "Docs",
    "ଭାଗ-୭" to "Fee",
    "ଭାଗ-୮" to "Sign"
)

@Composable
fun MemberFormScreen(
    draft: FormDraftState,
    viewModel: SamajViewModel,
    modifier: Modifier = Modifier
) {
    // Zero-permission Android Photo Picker for Passport Photo & Joint Family Photo
    val passportPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.setPassportPhotoFromPicker(uri)
    }

    val familyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.setJointFamilyPhotoFromPicker(uri)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SacredInvocationStrip()
        MiniSamajSealHeader()

        // Top Form Identity, Mode Switcher (Quick Register vs Full 8-Part), & Stepper Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (draft.editingId > 0L) "ଫର୍ମ ସମ୍ପାଦନା / Edit Member Form" else "ସଦସ୍ୟତା ପଞ୍ଜୀକରଣ ଫର୍ମ",
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DeepMaroon
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = SacredGoldContainer,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SacredSaffronGold)
                            ) {
                                Text(
                                    text = "Serial: ${draft.serialNumber}",
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                        .testTag("form_serial_number_badge")
                                )
                            }
                            Text(
                                text = if (draft.isQuickMode) "Quick Registration" else "Part ${draft.activePartIndex + 1} of 8",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.startNewForm() },
                        modifier = Modifier.testTag("reset_form_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Blank Form",
                            tint = DeepMaroon
                        )
                    }
                }

                // Mode Toggle: Quick Registration vs Full 8-Part Official Form
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = draft.isQuickMode,
                        onClick = { viewModel.updateDraft { it.copy(isQuickMode = true) } },
                        label = {
                            Text(
                                text = "ସରଳ ପଞ୍ଜୀକରଣ / Quick Form",
                                fontFamily = OdiaFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (draft.isQuickMode) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SacredSaffronGold,
                            selectedLabelColor = InkCharcoal,
                            containerColor = WarmSandSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_quick_form_chip")
                    )
                    FilterChip(
                        selected = !draft.isQuickMode,
                        onClick = { viewModel.updateDraft { it.copy(isQuickMode = false) } },
                        label = {
                            Text(
                                text = "ସମ୍ପୂର୍ଣ୍ଣ ୮-ଭାଗ / Full 8-Part",
                                fontFamily = OdiaFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (!draft.isQuickMode) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = Color.White,
                            containerColor = WarmSandSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_full_form_chip")
                    )
                }

                // 8-Part Quick Stepper Chips (shown in Full 8-Part Official Form mode)
                if (!draft.isQuickMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PART_TABS.forEachIndexed { idx, (odia, eng) ->
                            val selected = draft.activePartIndex == idx
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.updateDraft { it.copy(activePartIndex = idx) } },
                                label = {
                                    Text(
                                        text = "$odia • $eng",
                                        fontFamily = OdiaFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = Color.White,
                                    containerColor = WarmSandSurface
                                ),
                                modifier = Modifier.testTag("form_step_chip_${idx + 1}")
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = WarmBorder)
            }
        }

        // Scrollable Body for Quick Registration OR Current Full Form Section
        val bodyScroll = rememberScrollState()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(bodyScroll)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (draft.isQuickMode) {
                QuickMemberRegistrationForm(
                    draft = draft,
                    viewModel = viewModel,
                    onPickPassportPhoto = {
                        passportPhotoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            } else {
                // Show Top Form Meta Block (Serial No, Date, Membership Category, Passport Photo) on Part 1
                if (draft.activePartIndex == 0) {
                    FormHeaderMetaCard(
                        draft = draft,
                        viewModel = viewModel,
                        onPickPassportPhoto = {
                            passportPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }

                when (draft.activePartIndex) {
                    0 -> FormPart1HeadDetails(draft = draft, viewModel = viewModel)
                    1 -> FormPart2AddressKula(draft = draft, viewModel = viewModel)
                    2 -> FormPart3FamilyMembers(
                        draft = draft,
                        viewModel = viewModel,
                        onPickFamilyPhoto = {
                            familyPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    3 -> FormPart4SpecialInfo(draft = draft, viewModel = viewModel)
                    4 -> FormPart5AssistanceVolunteer(draft = draft, viewModel = viewModel)
                    5 -> FormPart6DocumentsChecklist(draft = draft, viewModel = viewModel)
                    6 -> FormPart7MembershipFee(draft = draft, viewModel = viewModel)
                    7 -> FormPart8DeclarationSignature(draft = draft, viewModel = viewModel)
                }

                // Step Navigation Buttons (Previous / Next Part)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (draft.activePartIndex > 0) {
                        OutlinedButton(
                            onClick = {
                                viewModel.updateDraft { it.copy(activePartIndex = (it.activePartIndex - 1).coerceAtLeast(0)) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DeepMaroon),
                            modifier = Modifier.testTag("form_prev_part_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ପୂର୍ବବର୍ତ୍ତୀ / Prev", fontFamily = OdiaFontFamily, color = DeepMaroon)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (draft.activePartIndex < 7) {
                        Button(
                            onClick = {
                                viewModel.updateDraft { it.copy(activePartIndex = (it.activePartIndex + 1).coerceAtMost(7)) }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SacredSaffronGold, contentColor = InkCharcoal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("form_next_part_button")
                        ) {
                            Text("ପରବର୍ତ୍ତୀ ଭାଗ / Next Part", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Bottom Sticky Save & Export A4 PDF Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { viewModel.saveCurrentForm(generatePdf = false) },
                    enabled = !draft.isSaving,
                    border = BorderStroke(1.3.dp, DeepMaroon),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_form_local_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ସଂରକ୍ଷଣ / Save", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold, color = DeepMaroon, fontSize = 13.sp)
                }

                Button(
                    onClick = { viewModel.saveCurrentForm(generatePdf = true) },
                    enabled = !draft.isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_and_export_pdf_button")
                ) {
                    if (draft.isSaving) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & A4 PDF", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickMemberRegistrationForm(
    draft: FormDraftState,
    viewModel: SamajViewModel,
    onPickPassportPhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BilingualSectionHeader(
            badge = "QUICK",
            odiaTitle = "ଦ୍ରୁତ ସଦସ୍ୟ ପଞ୍ଜୀକରଣ",
            englishTitle = "Essential Member Registration — Name, Contact, Blood Group & Address"
        )

        FormHeaderMetaCard(
            draft = draft,
            viewModel = viewModel,
            onPickPassportPhoto = onPickPassportPhoto
        )

        // 1. Name & Identity
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "୧. ବ୍ୟକ୍ତିଗତ ପରିଚୟ / Name & Personal Details",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
                BilingualTextField(
                    value = draft.fullName,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(fullName = v, nameError = null) } },
                    label = "ସମ୍ପୂର୍ଣ୍ଣ ନାମ / Full Name *",
                    placeholder = "e.g., Pandit Ramesh Chandra Panda",
                    errorMessage = draft.nameError,
                    tag = "quick_full_name"
                )
                BilingualTextField(
                    value = draft.fatherName,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(fatherName = v) } },
                    label = "ପିତାଙ୍କ ନାମ / Father's Name"
                )
                BilingualTextField(
                    value = draft.gotra,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(gotra = v) } },
                    label = "ଗୋତ୍ର / Gotra (Optional)",
                    placeholder = "e.g., Bharadwaj, Kashyap"
                )
            }
        }

        // 2. Contact Details
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "୨. ଯୋଗାଯୋଗ ବିବରଣୀ / Contact Details",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
                BilingualTextField(
                    value = draft.mobileNumber,
                    onValueChange = { v ->
                        val clean = v.filter { it.isDigit() || it == '+' }.take(13)
                        viewModel.updateDraft { state ->
                            state.copy(
                                mobileNumber = clean,
                                mobileError = null,
                                whatsappNumber = if (state.whatsappSameAsMobile) clean else state.whatsappNumber
                            )
                        }
                    },
                    label = "ମୋବାଇଲ୍ ନମ୍ବର / Mobile Number *",
                    placeholder = "10-digit mobile number",
                    keyboardType = KeyboardType.Phone,
                    errorMessage = draft.mobileError,
                    tag = "quick_mobile_number"
                )

                Surface(
                    color = WarmSandSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "WhatsApp same as Mobile / ମୋବାଇଲ୍ ସମାନ",
                            fontFamily = OdiaFontFamily,
                            fontSize = 12.5.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = draft.whatsappSameAsMobile,
                            onCheckedChange = { same ->
                                viewModel.updateDraft { state ->
                                    state.copy(
                                        whatsappSameAsMobile = same,
                                        whatsappNumber = if (same) state.mobileNumber else state.whatsappNumber
                                    )
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = DeepMaroon)
                        )
                    }
                }

                if (!draft.whatsappSameAsMobile) {
                    BilingualTextField(
                        value = draft.whatsappNumber,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(whatsappNumber = v.filter { c -> c.isDigit() || c == '+' }.take(13)) } },
                        label = "ହ୍ୱାଟ୍ସଆପ୍ ନମ୍ବର / WhatsApp Number",
                        keyboardType = KeyboardType.Phone
                    )
                }

                BilingualTextField(
                    value = draft.emailAddress,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(emailAddress = v, emailError = null) } },
                    label = "ଇମେଲ୍ ଠିକଣା / Email Address (Optional)",
                    placeholder = "name@example.com",
                    keyboardType = KeyboardType.Email,
                    errorMessage = draft.emailError,
                    tag = "quick_email_address"
                )
            }
        }

        // 3. Blood Group Picker Pills
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                width = if (draft.bloodGroupError != null) 1.5.dp else 1.dp,
                color = if (draft.bloodGroupError != null) MaterialTheme.colorScheme.error else WarmBorder
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bloodtype, contentDescription = null, tint = BloodCrimson, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "୩. ରକ୍ତ ବର୍ଗ / Blood Group *",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DeepMaroon
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SamajConstants.BLOOD_GROUPS.forEach { bg ->
                        val selected = draft.bloodGroup == bg
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateDraft { it.copy(bloodGroup = bg, bloodGroupError = null) } },
                            label = {
                                Text(
                                    text = bg,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodCrimson,
                                selectedLabelColor = Color.White,
                                containerColor = BloodCrimsonBg,
                                labelColor = DeepMaroon
                            ),
                            modifier = Modifier.testTag("quick_blood_$bg")
                        )
                    }
                }

                if (draft.bloodGroupError != null) {
                    Text(
                        text = draft.bloodGroupError,
                        fontFamily = OdiaFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Surface(
                    color = WarmSandSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ରକ୍ତଦାତା ତାଲିକାରେ ଯୋଡ଼ନ୍ତୁ / List in Blood Donor Directory",
                            fontFamily = OdiaFontFamily,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = draft.registerSelfAsBloodDonor,
                            onCheckedChange = { opt -> viewModel.updateDraft { it.copy(registerSelfAsBloodDonor = opt) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = BloodCrimson)
                        )
                    }
                }
            }
        }

        // 4. Address Details
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "୪. ଠିକଣା ବିବରଣୀ / Residential Address *",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualTextField(
                        value = draft.localHouseQuarter,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(localHouseQuarter = v, addressError = null) } },
                        label = "ଘର / କ୍ୱାର୍ଟର ନଂ (House/Qtr)",
                        modifier = Modifier.weight(1f)
                    )
                    BilingualTextField(
                        value = draft.localSector,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(localSector = v, addressError = null) } },
                        label = "ସେକ୍ଟର / Sector",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualTextField(
                        value = draft.localArea,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(localArea = v, addressError = null) } },
                        label = "ଅଞ୍ଚଳ / Area *",
                        placeholder = "Jhirpani, Koelnagar...",
                        errorMessage = draft.addressError,
                        modifier = Modifier.weight(1.3f),
                        tag = "quick_local_area"
                    )
                    BilingualTextField(
                        value = draft.localPin,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(localPin = v.filter { c -> c.isDigit() }.take(6)) } },
                        label = "ପିନ୍ / PIN",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                BilingualTextField(
                    value = draft.permanentAddress,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(permanentAddress = v, addressError = null) } },
                    label = "ସ୍ଥାୟୀ ଠିକଣା / Permanent Address",
                    placeholder = "Village, Post, PS, District",
                    singleLine = false,
                    minLines = 2,
                    tag = "quick_permanent_address"
                )
            }
        }

        // Seamless jump to Full 8-Part Official Form
        OutlinedButton(
            onClick = { viewModel.updateDraft { it.copy(isQuickMode = false, activePartIndex = 0) } },
            border = BorderStroke(1.dp, SacredSaffronGold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "ଅଧିକ ତଥ୍ୟ (ପରିବାର, ଶୁଳ୍କ, ସ୍ୱାକ୍ଷର) ପାଇଁ ୮-ଭାଗ ଫର୍ମ ଖୋଲନ୍ତୁ / Switch to Full 8-Part Form",
                fontFamily = OdiaFontFamily,
                fontSize = 12.sp,
                color = DeepMaroon
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun FormHeaderMetaCard(
    draft: FormDraftState,
    viewModel: SamajViewModel,
    onPickPassportPhoto: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(DeepMaroon, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Text(
                            text = "ଫର୍ମ କ୍ରମିକ ନଂ / Form Serial No.",
                            color = SacredGoldContainer,
                            fontFamily = OdiaFontFamily,
                            fontSize = 10.5.sp
                        )
                        Text(
                            text = draft.serialNumber,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                }
                DateInputField(
                    value = draft.applicationDate,
                    onValueChange = { d -> viewModel.updateDraft { it.copy(applicationDate = d) } },
                    label = "ଆବେଦନ ତାରିଖ / Date",
                    modifier = Modifier.weight(1f)
                )
            }

            // Membership Category (ସାଧାରଣ / ଆଜୀବନ / ସମ୍ମାନନୀୟ)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ସଦସ୍ୟତା ବର୍ଗ / Membership Category",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DeepMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MembershipCategory.entries.forEach { cat ->
                        val catVal = cat.bilingual()
                        val selected = draft.membershipCategory == catVal
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateDraft { it.copy(membershipCategory = catVal) } },
                            label = {
                                Text(
                                    text = "${cat.odia}\n${cat.english}",
                                    fontFamily = OdiaFontFamily,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Passport Photo Upload/Picker
            PhotoPickerCard(
                title = "ପାସପୋର୍ଟ ଫଟୋ / Passport Photo",
                subtitle = "Used on Official A4 PDF & Digital Membership ID Card",
                photoPath = draft.passportPhotoPath,
                onPickPhoto = onPickPassportPhoto,
                onClearPhoto = { viewModel.updateDraft { it.copy(passportPhotoPath = "") } },
                isPassportAspect = true
            )
        }
    }
}
