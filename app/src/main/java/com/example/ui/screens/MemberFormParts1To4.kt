package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.SamajConstants
import com.example.ui.components.BilingualCheckboxRow
import com.example.ui.components.BilingualDropdownField
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.BilingualTextField
import com.example.ui.components.DateInputField
import com.example.ui.components.PhotoPickerCard
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmSandSurface
import com.example.ui.viewmodel.FormDraftState
import com.example.ui.viewmodel.SamajViewModel

@Composable
fun FormPart1HeadDetails(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୧",
            odiaTitle = "ପରିବାର ମୁଖ୍ୟଙ୍କ ବିବରଣୀ",
            englishTitle = "Part 1: Head of Family Details"
        )

        BilingualTextField(
            value = draft.fullName,
            onValueChange = { v -> viewModel.updateDraft { it.copy(fullName = v, nameError = null) } },
            label = "ସମ୍ପୂର୍ଣ୍ଣ ନାମ / Full Name *",
            placeholder = "e.g., Pandit Ramesh Chandra Panda",
            errorMessage = draft.nameError,
            tag = "field_full_name"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualDropdownField(
                value = draft.gender,
                onValueChange = { v -> viewModel.updateDraft { it.copy(gender = v) } },
                label = "ଲିଙ୍ଗ / Gender",
                options = SamajConstants.GENDERS,
                modifier = Modifier.weight(1f)
            )
            BilingualDropdownField(
                value = draft.maritalStatus,
                onValueChange = { v -> viewModel.updateDraft { it.copy(maritalStatus = v) } },
                label = "ବୈବାହିକ ସ୍ଥିତି / Marital",
                options = SamajConstants.MARITAL_STATUSES,
                modifier = Modifier.weight(1f)
            )
        }

        BilingualTextField(
            value = draft.fatherName,
            onValueChange = { v -> viewModel.updateDraft { it.copy(fatherName = v) } },
            label = "ପିତାଙ୍କ ନାମ / Father's Name"
        )

        BilingualTextField(
            value = draft.motherName,
            onValueChange = { v -> viewModel.updateDraft { it.copy(motherName = v) } },
            label = "ମାତାଙ୍କ ନାମ / Mother's Name"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DateInputField(
                value = draft.dob,
                onValueChange = { dob -> viewModel.updateDobAndAutoAge(dob) },
                label = "ଜନ୍ମ ତାରିଖ / DOB",
                modifier = Modifier.weight(1.4f)
            )
            BilingualTextField(
                value = draft.age,
                onValueChange = { v -> viewModel.updateDraft { it.copy(age = v) } },
                label = "ବୟସ / Age (Auto)",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.9f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualDropdownField(
                value = draft.gotra,
                onValueChange = { v -> viewModel.updateDraft { it.copy(gotra = v) } },
                label = "ଗୋତ୍ର / Gotra",
                options = SamajConstants.COMMON_GOTRAS,
                allowCustomTyping = true,
                modifier = Modifier.weight(1.2f)
            )
            BilingualDropdownField(
                value = draft.bloodGroup,
                onValueChange = { v -> viewModel.updateDraft { it.copy(bloodGroup = v) } },
                label = "ରକ୍ତ ବର୍ଗ / Blood",
                options = SamajConstants.BLOOD_GROUPS,
                modifier = Modifier.weight(0.9f)
            )
        }

        BilingualTextField(
            value = draft.pravara,
            onValueChange = { v -> viewModel.updateDraft { it.copy(pravara = v) } },
            label = "ପ୍ରବର / Pravara",
            placeholder = "e.g., Angirasa, Barhaspatya, Bharadwaja"
        )

        BilingualDropdownField(
            value = draft.shakhaVeda,
            onValueChange = { v -> viewModel.updateDraft { it.copy(shakhaVeda = v) } },
            label = "ଶାଖା / ବେଦ (Shakha / Veda)",
            options = SamajConstants.VEDA_SHAKHAS,
            allowCustomTyping = true
        )

        BilingualTextField(
            value = draft.ancestralSasana,
            onValueChange = { v -> viewModel.updateDraft { it.copy(ancestralSasana = v) } },
            label = "ପୈତୃକ ଶାସନ / Ancestral Sasana",
            placeholder = "e.g., Birabalabhadrapur Sasana, Puri"
        )

        BilingualTextField(
            value = draft.highestEducation,
            onValueChange = { v -> viewModel.updateDraft { it.copy(highestEducation = v) } },
            label = "ସର୍ବୋଚ୍ଚ ଶିକ୍ଷା / Highest Education",
            placeholder = "e.g., M.Tech, BA, Acharya, B.Sc"
        )

        // Occupation Checkboxes (ସରକାରୀ / ବେସରକାରୀ / ବ୍ୟବସାୟ / ପୌରୋହିତ୍ୟ / କୃଷି)
        Text(
            text = "ବୃତ୍ତି / Occupation (Select all applicable):",
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = DeepMaroon
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SamajConstants.OCCUPATIONS.forEach { occ ->
                val checked = occ in draft.occupations
                BilingualCheckboxRow(
                    label = occ,
                    checked = checked,
                    onCheckedChange = { isChecked ->
                        viewModel.updateDraft { state ->
                            val next = if (isChecked) state.occupations + occ else state.occupations - occ
                            state.copy(occupations = next)
                        }
                    }
                )
            }
        }

        BilingualTextField(
            value = draft.designationOffice,
            onValueChange = { v -> viewModel.updateDraft { it.copy(designationOffice = v) } },
            label = "ପଦବୀ ଓ କାର୍ଯ୍ୟାଳୟ / Designation & Office",
            placeholder = "e.g., Senior Manager, RSP Rourkela"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualDropdownField(
                value = draft.idProofType,
                onValueChange = { v -> viewModel.updateDraft { it.copy(idProofType = v) } },
                label = "ପରିଚୟ ପତ୍ର / ID Type",
                options = SamajConstants.ID_PROOF_TYPES,
                modifier = Modifier.weight(1.1f)
            )
            BilingualTextField(
                value = draft.idProofNumber,
                onValueChange = { v -> viewModel.updateDraft { it.copy(idProofNumber = v) } },
                label = "ପରିଚୟ ନଂ / ID No.",
                modifier = Modifier.weight(1f)
            )
        }

        BilingualTextField(
            value = draft.aadhaarNumber,
            onValueChange = { v -> viewModel.updateDraft { it.copy(aadhaarNumber = v.filter { c -> c.isDigit() || c == ' ' }.take(14)) } },
            label = "ଆଧାର ନମ୍ବର / Aadhaar Number",
            placeholder = "XXXX XXXX XXXX",
            keyboardType = KeyboardType.Number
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
            keyboardType = KeyboardType.Phone,
            errorMessage = draft.mobileError,
            tag = "field_mobile_number"
        )

        // Same-as-Mobile Toggle for WhatsApp
        Surface(
            color = WarmSandSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ହ୍ୱାଟ୍ସଆପ୍ ନମ୍ବର ମୋବାଇଲ୍ ସମାନ / WhatsApp same as Mobile",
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
                onValueChange = { v -> viewModel.updateDraft { it.copy(whatsappNumber = v.filter { it.isDigit() || it == '+' }.take(13)) } },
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
            tag = "field_email_address"
        )
    }
}

@Composable
fun FormPart2AddressKula(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୨",
            odiaTitle = "ଠିକଣା ଓ କୁଳ ପରମ୍ପରା",
            englishTitle = "Part 2: Address, Emergency Contact & Kula Parampara"
        )

        BilingualTextField(
            value = draft.permanentAddress,
            onValueChange = { v -> viewModel.updateDraft { it.copy(permanentAddress = v) } },
            label = "ସ୍ଥାୟୀ ଠିକଣା / Permanent Address (Village, PO, PS, Dist, PIN)",
            singleLine = false,
            minLines = 3
        )

        Text(
            text = "ବ୍ୟାସକ୍ଷେତ୍ର ସ୍ଥାନୀୟ ଠିକଣା / Local Address in Byasakshetra (Rourkela):",
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = DeepMaroon
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualTextField(
                value = draft.localHouseQuarter,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localHouseQuarter = v) } },
                label = "ଘର / କ୍ୱାର୍ଟର ନଂ (House/Qtr)",
                modifier = Modifier.weight(1f)
            )
            BilingualTextField(
                value = draft.localSector,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localSector = v) } },
                label = "ସେକ୍ଟର / Sector",
                modifier = Modifier.weight(1f)
            )
        }

        BilingualTextField(
            value = draft.localArea,
            onValueChange = { v -> viewModel.updateDraft { it.copy(localArea = v) } },
            label = "ଅଞ୍ଚଳ / Area (e.g., Jhirpani, Koelnagar, Chhend)"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualDropdownField(
                value = draft.localResidenceType,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localResidenceType = v) } },
                label = "ବାସସ୍ଥାନ / Own-Rent-Qtr",
                options = SamajConstants.RESIDENCE_TYPES,
                modifier = Modifier.weight(1.1f)
            )
            BilingualTextField(
                value = draft.localPin,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localPin = v.filter { it.isDigit() }.take(6)) } },
                label = "ପିନ୍ / PIN",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.9f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualTextField(
                value = draft.localPoliceStation,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localPoliceStation = v) } },
                label = "ଥାନା / Police Station",
                modifier = Modifier.weight(1f)
            )
            BilingualTextField(
                value = draft.localLandmark,
                onValueChange = { v -> viewModel.updateDraft { it.copy(localLandmark = v) } },
                label = "ଚିହ୍ନଟ ସ୍ଥାନ / Landmark",
                modifier = Modifier.weight(1f)
            )
        }

        // Emergency Contact Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ଜରୁରୀକାଳୀନ ଯୋଗାଯୋଗ / Emergency Contact",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BilingualTextField(
                        value = draft.emergencyName,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(emergencyName = v) } },
                        label = "ନାମ / Contact Name",
                        modifier = Modifier.weight(1.2f)
                    )
                    BilingualTextField(
                        value = draft.emergencyRelation,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(emergencyRelation = v) } },
                        label = "ସମ୍ପର୍କ / Relation",
                        modifier = Modifier.weight(0.9f)
                    )
                }
                BilingualTextField(
                    value = draft.emergencyPhone,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(emergencyPhone = v.filter { it.isDigit() || it == '+' }.take(13)) } },
                    label = "ଜରୁରୀ ଫୋନ୍ / Emergency Phone",
                    keyboardType = KeyboardType.Phone
                )
                BilingualTextField(
                    value = draft.emergencyAddress,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(emergencyAddress = v) } },
                    label = "ଜରୁରୀ ଠିକଣା / Emergency Address"
                )
            }
        }

        // Kula Parampara
        Text(
            text = "କୁଳ ପରମ୍ପରା / Kula Parampara & Rourkela Stay:",
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = DeepMaroon
        )
        BilingualTextField(
            value = draft.kulaDevataDevi,
            onValueChange = { v -> viewModel.updateDraft { it.copy(kulaDevataDevi = v) } },
            label = "କୁଳ ଦେବତା / ଦେବୀ (Kula Devata / Devi)"
        )
        BilingualTextField(
            value = draft.kulaPurohita,
            onValueChange = { v -> viewModel.updateDraft { it.copy(kulaPurohita = v) } },
            label = "କୁଳ ପୁରୋହିତ / Kula Purohita Name & Village"
        )
        BilingualTextField(
            value = draft.yearsInRourkela,
            onValueChange = { v -> viewModel.updateDraft { it.copy(yearsInRourkela = v) } },
            label = "ରାଉରକେଲାରେ ବସବାସ ବର୍ଷ / Years of Stay in Rourkela",
            keyboardType = KeyboardType.Number
        )
    }
}

@Composable
fun FormPart3FamilyMembers(
    draft: FormDraftState,
    viewModel: SamajViewModel,
    onPickFamilyPhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୩",
            odiaTitle = "ପରିବାର ସଦସ୍ୟ ତାଲିକା",
            englishTitle = "Part 3: Family Members List & Joint Family Photo"
        )

        // Auto Total Members Counter Banner
        Surface(
            color = SacredGoldContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, SacredSaffronGold)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Group, contentDescription = null, tint = DeepMaroon)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ମୋଟ ପରିବାର ସଦସ୍ୟ / Total Family Members",
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepMaroon
                        )
                        Text(
                            text = "Head of Family (1) + ${draft.familyMembers.size} Added Members",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(color = DeepMaroon, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${draft.totalMembersCount}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                            .testTag("total_members_count_badge")
                    )
                }
            }
        }

        // Dynamic Unlimited Family Member Rows
        draft.familyMembers.forEachIndexed { index, member ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ସଦସ୍ୟ #${index + 1} / Family Member #${index + 1}",
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = DeepMaroon
                        )
                        IconButton(
                            onClick = { viewModel.removeFamilyMemberRow(index) },
                            modifier = Modifier.testTag("remove_family_member_$index")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove Member", tint = RejectedRed)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BilingualTextField(
                            value = member.name,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(name = v)) },
                            label = "ନାମ / Name",
                            modifier = Modifier.weight(1.3f)
                        )
                        BilingualTextField(
                            value = member.relation,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(relation = v)) },
                            label = "ସମ୍ପର୍କ / Relation",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BilingualDropdownField(
                            value = member.gender,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(gender = v)) },
                            label = "ଲିଙ୍ଗ / Gender",
                            options = SamajConstants.GENDERS,
                            modifier = Modifier.weight(1.2f)
                        )
                        BilingualTextField(
                            value = member.age,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(age = v)) },
                            label = "ବୟସ / Age",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(0.7f)
                        )
                        BilingualDropdownField(
                            value = member.bloodGroup,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(bloodGroup = v)) },
                            label = "ରକ୍ତ / BG",
                            options = SamajConstants.BLOOD_GROUPS,
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    BilingualDropdownField(
                        value = member.maritalStatus,
                        onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(maritalStatus = v)) },
                        label = "ବୈବାହିକ ସ୍ଥିତି / Marital Status",
                        options = SamajConstants.MARITAL_STATUSES
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BilingualTextField(
                            value = member.education,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(education = v)) },
                            label = "ଶିକ୍ଷା / Education",
                            modifier = Modifier.weight(1f)
                        )
                        BilingualTextField(
                            value = member.occupation,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(occupation = v)) },
                            label = "ବୃତ୍ତି / Occupation",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BilingualTextField(
                            value = member.idNumber,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(idNumber = v)) },
                            label = "ପରିଚୟ ନଂ / ID No.",
                            modifier = Modifier.weight(1f)
                        )
                        BilingualTextField(
                            value = member.mobile,
                            onValueChange = { v -> viewModel.updateFamilyMemberRow(index, member.copy(mobile = v)) },
                            label = "ମୋବାଇଲ୍ / Mobile",
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.addFamilyMemberRow() },
            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_family_member_button")
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("ପରିବାର ସଦସ୍ୟ ଯୋଡ଼ନ୍ତୁ / Add Family Member Row", fontFamily = OdiaFontFamily)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Joint Family Photo (Optional)
        PhotoPickerCard(
            title = "ଯୌଥ ପରିବାର ଫଟୋ (ଇଚ୍ଛାଧୀନ) / Joint Family Photo",
            subtitle = "Optional family group photograph printed on A4 PDF",
            photoPath = draft.jointFamilyPhotoPath,
            onPickPhoto = onPickFamilyPhoto,
            onClearPhoto = { viewModel.updateDraft { it.copy(jointFamilyPhotoPath = "") } },
            isPassportAspect = false
        )
    }
}

@Composable
fun FormPart4SpecialInfo(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୪",
            odiaTitle = "ବିଶେଷ ତଥ୍ୟ",
            englishTitle = "Part 4: Education, Employment, Matrimonial, Blood Donors & Senior Care"
        )

        BilingualTextField(
            value = draft.higherEduTalentDetails,
            onValueChange = { v -> viewModel.updateDraft { it.copy(higherEduTalentDetails = v) } },
            label = "ଉଚ୍ଚଶିକ୍ଷା / ବୃତ୍ତି / ପ୍ରତିଭା (Higher Education / Scholarship / Talent)",
            placeholder = "Student name, class/degree, achievement or scholarship need",
            singleLine = false,
            minLines = 2
        )

        BilingualTextField(
            value = draft.jobSeekerDetails,
            onValueChange = { v -> viewModel.updateDraft { it.copy(jobSeekerDetails = v) } },
            label = "ଚାକିରି ଆଶାୟୀଙ୍କ ବିବରଣୀ / Job Seeker Details",
            placeholder = "Candidate name, degree, skills, preferred sector",
            singleLine = false,
            minLines = 2
        )

        // Optional Matrimonial Register
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ବିବାହ ପଞ୍ଜୀକରଣ (ଇଚ୍ଛାଧୀନ) / Matrimonial Register",
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = DeepMaroon
                        )
                        Text(
                            text = "Also syncs into Marriage Assistant directory when saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = draft.matrimonialOptIn,
                        onCheckedChange = { opt -> viewModel.updateDraft { it.copy(matrimonialOptIn = opt) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = DeepMaroon)
                    )
                }

                if (draft.matrimonialOptIn) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BilingualDropdownField(
                            value = draft.matrimonialCandidateGender,
                            onValueChange = { v -> viewModel.updateDraft { it.copy(matrimonialCandidateGender = v) } },
                            label = "ବର / କନ୍ୟା",
                            options = listOf("ବର / Groom", "କନ୍ୟା / Bride"),
                            modifier = Modifier.weight(1f)
                        )
                        BilingualTextField(
                            value = draft.matrimonialCandidateDobAge,
                            onValueChange = { v -> viewModel.updateDraft { it.copy(matrimonialCandidateDobAge = v) } },
                            label = "ବୟସ / DOB",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BilingualTextField(
                        value = draft.matrimonialCandidateName,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(matrimonialCandidateName = v) } },
                        label = "ପ୍ରାର୍ଥୀଙ୍କ ନାମ / Candidate Name"
                    )
                    BilingualTextField(
                        value = draft.matrimonialCandidateQualification,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(matrimonialCandidateQualification = v) } },
                        label = "ଶିକ୍ଷାଗତ ଯୋଗ୍ୟତା / Qualification"
                    )
                    BilingualTextField(
                        value = draft.matrimonialCandidateDetails,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(matrimonialCandidateDetails = v) } },
                        label = "ବୃତ୍ତି ଓ ଅନ୍ୟାନ୍ୟ ତଥ୍ୟ / Profession & Expectations"
                    )
                }
            }
        }

        // Blood Donors 1 & 2 (Auto-syncs into Blood Donor Directory)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = "ରକ୍ତଦାତା ୧ ଓ ୨ / Family Blood Donors 1 & 2",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DeepMaroon
                )
                Text(
                    text = "Filled donors are automatically listed in Blood Donation Directory",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("ରକ୍ତଦାତା - ୧ (Donor 1)", fontFamily = OdiaFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualTextField(
                        value = draft.bloodDonor1Name,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor1Name = v) } },
                        label = "ନାମ / Name",
                        modifier = Modifier.weight(1.3f)
                    )
                    BilingualDropdownField(
                        value = draft.bloodDonor1Group,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor1Group = v) } },
                        label = "ରକ୍ତ ବର୍ଗ",
                        options = SamajConstants.BLOOD_GROUPS,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                BilingualTextField(
                    value = draft.bloodDonor1Mobile,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor1Mobile = v) } },
                    label = "ମୋବାଇଲ୍ ନଂ / Donor 1 Mobile",
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text("ରକ୍ତଦାତା - ୨ (Donor 2)", fontFamily = OdiaFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualTextField(
                        value = draft.bloodDonor2Name,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor2Name = v) } },
                        label = "ନାମ / Name",
                        modifier = Modifier.weight(1.3f)
                    )
                    BilingualDropdownField(
                        value = draft.bloodDonor2Group,
                        onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor2Group = v) } },
                        label = "ରକ୍ତ ବର୍ଗ",
                        options = SamajConstants.BLOOD_GROUPS,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                BilingualTextField(
                    value = draft.bloodDonor2Mobile,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(bloodDonor2Mobile = v) } },
                    label = "ମୋବାଇଲ୍ ନଂ / Donor 2 Mobile",
                    keyboardType = KeyboardType.Phone
                )
            }
        }

        BilingualTextField(
            value = draft.seniorDifferentlyAbledHelp,
            onValueChange = { v -> viewModel.updateDraft { it.copy(seniorDifferentlyAbledHelp = v) } },
            label = "ବରିଷ୍ଠ ନାଗରିକ / ଭିନ୍ନକ୍ଷମ ସହାୟତା (Senior Citizen / Differently-Abled Help)",
            placeholder = "Name, age, medical or mobility support required",
            singleLine = false,
            minLines = 2
        )
    }
}
