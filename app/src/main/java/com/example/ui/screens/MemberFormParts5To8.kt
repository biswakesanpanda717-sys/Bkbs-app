package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SamajConstants
import com.example.ui.components.BilingualCheckboxRow
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.BilingualTextField
import com.example.ui.components.DateInputField
import com.example.ui.components.DigitalSignaturePad
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmSandSurface
import com.example.ui.viewmodel.FormDraftState
import com.example.ui.viewmodel.SamajViewModel

@Composable
fun FormPart5AssistanceVolunteer(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୫",
            odiaTitle = "ଆବଶ୍ୟକ ସହାୟତା ଓ ସ୍ୱେଚ୍ଛାସେବା ସହଯୋଗ",
            englishTitle = "Part 5: Assistance Needed (7) & Volunteer Contribution (6)"
        )

        Text(
            text = "କ) ସମାଜରୁ ଆବଶ୍ୟକ ସହାୟତା / Assistance Needed (7 Options):",
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = DeepMaroon
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SamajConstants.ASSISTANCE_OPTIONS.forEach { option ->
                val selected = option in draft.assistanceNeeded
                BilingualCheckboxRow(
                    label = option,
                    checked = selected,
                    onCheckedChange = { checked ->
                        viewModel.updateDraft { state ->
                            val next = if (checked) state.assistanceNeeded + option else state.assistanceNeeded - option
                            state.copy(assistanceNeeded = next)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "ଖ) ସମାଜ ପାଇଁ ସ୍ୱେଚ୍ଛାସେବା / Volunteer Contribution (6 Options):",
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = DeepMaroon
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SamajConstants.VOLUNTEER_OPTIONS.forEach { option ->
                val selected = option in draft.volunteerContribution
                BilingualCheckboxRow(
                    label = option,
                    checked = selected,
                    onCheckedChange = { checked ->
                        viewModel.updateDraft { state ->
                            val next = if (checked) state.volunteerContribution + option else state.volunteerContribution - option
                            state.copy(volunteerContribution = next)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun FormPart6DocumentsChecklist(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୬",
            odiaTitle = "ସଂଲଗ୍ନ କାଗଜପତ୍ର ତାଲିକା",
            englishTitle = "Part 6: Attached Documents Checklist (6 Items)"
        )

        Text(
            text = "ଦୟାକରି ଫର୍ମ ସହିତ ସଂଲଗ୍ନ କରିଥିବା ପ୍ରମାଣପତ୍ର ଚିହ୍ନିତ କରନ୍ତୁ / Tick attached documents:",
            fontFamily = OdiaFontFamily,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SamajConstants.DOCUMENT_CHECKLIST.forEach { doc ->
                val selected = doc in draft.attachedDocuments
                BilingualCheckboxRow(
                    label = doc,
                    checked = selected,
                    onCheckedChange = { checked ->
                        viewModel.updateDraft { state ->
                            val next = if (checked) state.attachedDocuments + doc else state.attachedDocuments - doc
                            state.copy(attachedDocuments = next)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun FormPart7MembershipFee(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୭",
            odiaTitle = "ସଦସ୍ୟତା ଶୁଳ୍କ ବିବରଣୀ",
            englishTitle = "Part 7: Membership Fee & Payment Details"
        )

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
            border = BorderStroke(1.dp, WarmBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ଶୁଳ୍କ ପ୍ରକାର / Fee Category:",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DeepMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SamajConstants.FEE_TYPES.forEach { ft ->
                        val selected = draft.feeType == ft
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateDraft { it.copy(feeType = ft) } },
                            label = { Text(ft, fontFamily = OdiaFontFamily, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                BilingualTextField(
                    value = draft.feeAmount,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(feeAmount = v.filter { it.isDigit() || it == '.' }) } },
                    label = "ଶୁଳ୍କ ପରିମାଣ / Amount (₹)",
                    placeholder = "e.g., 500 or 2000",
                    keyboardType = KeyboardType.Number
                )

                Text(
                    text = "ପୈଠ ମାଧ୍ୟମ / Payment Mode:",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DeepMaroon
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SamajConstants.PAYMENT_MODES.forEach { mode ->
                        val selected = draft.paymentMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.updateDraft { it.copy(paymentMode = mode) } },
                            label = { Text(mode, fontFamily = OdiaFontFamily, fontSize = 12.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                BilingualTextField(
                    value = draft.receiptUtrNo,
                    onValueChange = { v -> viewModel.updateDraft { it.copy(receiptUtrNo = v) } },
                    label = "ରସିଦ୍ / UTR ନମ୍ବର (Receipt / UPI UTR No.)",
                    placeholder = "Enter cash receipt no. or UPI UTR reference"
                )
            }
        }
    }
}

@Composable
fun FormPart8DeclarationSignature(
    draft: FormDraftState,
    viewModel: SamajViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BilingualSectionHeader(
            badge = "ଭାଗ-୮",
            odiaTitle = "ଘୋଷଣାପତ୍ର ଓ ସ୍ୱାକ୍ଷର",
            englishTitle = "Part 8: Official Odia Declaration & Digital Signature"
        )

        // Official Odia + English Declaration Checkbox Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    viewModel.updateDraft { it.copy(declarationAccepted = !it.declarationAccepted) }
                }
                .testTag("declaration_checkbox_card"),
            color = if (draft.declarationAccepted) SacredGoldContainer.copy(alpha = 0.65f) else WarmSandSurface,
            border = BorderStroke(
                width = 1.4.dp,
                color = if (draft.declarationAccepted) SacredSaffronGold else DeepMaroon.copy(alpha = 0.45f)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = draft.declarationAccepted,
                    onCheckedChange = { accepted ->
                        viewModel.updateDraft { it.copy(declarationAccepted = accepted) }
                    },
                    colors = CheckboxDefaults.colors(checkedColor = DeepMaroon),
                    modifier = Modifier.testTag("declaration_checkbox")
                )
                Column(modifier = Modifier.padding(start = 6.dp)) {
                    Text(
                        text = SamajConstants.DECLARATION_OR,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = SamajConstants.DECLARATION_EN,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilingualTextField(
                value = draft.declarationPlace,
                onValueChange = { v -> viewModel.updateDraft { it.copy(declarationPlace = v) } },
                label = "ସ୍ଥାନ / Place",
                modifier = Modifier.weight(1f)
            )
            DateInputField(
                value = draft.declarationDate,
                onValueChange = { d -> viewModel.updateDraft { it.copy(declarationDate = d) } },
                label = "ତାରିଖ / Date",
                modifier = Modifier.weight(1f)
            )
        }

        BilingualTextField(
            value = draft.typedSignature,
            onValueChange = { v -> viewModel.updateDraft { it.copy(typedSignature = v) } },
            label = "ଟାଇପ୍ ସ୍ୱାକ୍ଷର / Typed Full Name Signature",
            placeholder = draft.fullName.ifBlank { "Type your full name" },
            tag = "field_typed_signature"
        )

        DigitalSignaturePad(
            savedSignaturePath = draft.drawnSignaturePath,
            onSaveBitmap = { bmp -> viewModel.saveDrawnSignatureBitmap(bmp) },
            onClearSaved = { viewModel.clearDrawnSignature() }
        )
    }
}
