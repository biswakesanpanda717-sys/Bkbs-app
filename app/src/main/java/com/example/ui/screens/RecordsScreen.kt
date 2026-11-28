package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.MemberFormEntity
import com.example.data.model.ApprovalStatus
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.MiniSamajSealHeader
import com.example.ui.components.SacredInvocationStrip
import com.example.ui.components.SamajEmptyState
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.ApprovedGreenBg
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBg
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.RejectedRedBg
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmSandSurface
import java.io.File

@Composable
fun RecordsScreen(
    forms: List<MemberFormEntity>,
    onStartNewForm: () -> Unit,
    onEditForm: (MemberFormEntity) -> Unit,
    onDeleteForm: (MemberFormEntity) -> Unit,
    onRedownloadPdf: (MemberFormEntity) -> Unit,
    onOpenIdCard: (MemberFormEntity) -> Unit,
    onUpdateApproval: (Long, ApprovalStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<ApprovalStatus?>(null) }
    var formToDelete by remember { mutableStateOf<MemberFormEntity?>(null) }

    val filteredForms = remember(forms, searchQuery, selectedStatusFilter) {
        forms.filter { form ->
            val matchesStatus = selectedStatusFilter == null ||
                ApprovalStatus.fromString(form.approvalStatus) == selectedStatusFilter
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                form.serialNumber.lowercase().contains(q) ||
                form.fullName.lowercase().contains(q) ||
                form.fatherName.lowercase().contains(q) ||
                form.mobileNumber.lowercase().contains(q) ||
                form.gotra.lowercase().contains(q) ||
                form.localArea.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SacredInvocationStrip()
        MiniSamajSealHeader()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BilingualSectionHeader(
                    badge = "${forms.size} RECORDS",
                    odiaTitle = "ସଂରକ୍ଷିତ ସଦସ୍ୟତା ତଥ୍ୟ ଓ ପରିଚୟ ପତ୍ର",
                    englishTitle = "Saved Member Forms, Office Approval & Digital ID Cards"
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "ଖୋଜନ୍ତୁ / Search Serial, Name, Mobile, Gotra...",
                            fontFamily = OdiaFontFamily,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = DeepMaroon) },
                    trailingIcon = if (searchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Search")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepMaroon,
                        unfocusedBorderColor = WarmBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("records_search_input")
                )
            }

            // Approval Status Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("ସମସ୍ତ / All (${forms.size})", fontFamily = OdiaFontFamily, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = Color.White
                        )
                    )
                    ApprovalStatus.entries.forEach { status ->
                        val count = forms.count { ApprovalStatus.fromString(it.approvalStatus) == status }
                        FilterChip(
                            selected = selectedStatusFilter == status,
                            onClick = { selectedStatusFilter = if (selectedStatusFilter == status) null else status },
                            label = { Text("${status.odia} ($count)", fontFamily = OdiaFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filteredForms.isEmpty()) {
                item {
                    SamajEmptyState(
                        icon = Icons.Default.FolderShared,
                        odiaTitle = if (forms.isEmpty()) "କୌଣସି ଫର୍ମ ସଂରକ୍ଷିତ ନାହିଁ" else "କୌଣସି ମେଳ ଖାଉଥିବା ତଥ୍ୟ ମିଳିଲା ନାହିଁ",
                        englishTitle = if (forms.isEmpty()) "No Saved Member Forms Yet" else "No Matching Records Found",
                        subtitle = if (forms.isEmpty()) {
                            "Register your first family member to generate Form BKBS2026/001, A4 PDF, and Digital ID Card."
                        } else {
                            "Try clearing your search or status filter."
                        },
                        actionLabel = "ନୂତନ ଫର୍ମ ପୂରଣ / Register Member",
                        onAction = onStartNewForm,
                        actionTag = "records_empty_add_button"
                    )
                }
            } else {
                items(filteredForms, key = { it.id }) { form ->
                    SavedMemberRecordCard(
                        form = form,
                        onOpenIdCard = { onOpenIdCard(form) },
                        onEdit = { onEditForm(form) },
                        onRedownloadPdf = { onRedownloadPdf(form) },
                        onRequestDelete = { formToDelete = form },
                        onChangeStatus = { newStatus -> onUpdateApproval(form.id, newStatus) }
                    )
                }
            }
        }
    }

    formToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { formToDelete = null },
            title = {
                Text(
                    "ଫର୍ମ ବିଲୋପ କରିବେ କି? / Delete Record?",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )
            },
            text = {
                Text(
                    "Are you sure you want to permanently delete ${target.serialNumber} (${target.fullName}) from local device storage?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteForm(target)
                        formToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RejectedRed)
                ) {
                    Text("Delete / ବିଲୋପ")
                }
            },
            dismissButton = {
                TextButton(onClick = { formToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SavedMemberRecordCard(
    form: MemberFormEntity,
    onOpenIdCard: () -> Unit,
    onEdit: () -> Unit,
    onRedownloadPdf: () -> Unit,
    onRequestDelete: () -> Unit,
    onChangeStatus: (ApprovalStatus) -> Unit
) {
    val currentStatus = ApprovalStatus.fromString(form.approvalStatus)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_record_card_${form.serialNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Photo + Member Core Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 58.dp, height = 68.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmSandSurface)
                        .border(1.2.dp, SacredSaffronGold, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (form.passportPhotoPath.isNotBlank() && File(form.passportPhotoPath).exists()) {
                        AsyncImage(
                            model = File(form.passportPhotoPath),
                            contentDescription = form.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(30.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(color = DeepMaroon, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = form.serialNumber,
                                color = SacredGoldContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (form.bloodGroup.isNotBlank()) {
                            Surface(color = BloodCrimsonBg, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = form.bloodGroup,
                                    color = BloodCrimson,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(color = WarmSandSurface, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "${form.totalMembersCount} Members",
                                color = InkMuted,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = form.fullName,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            form.gotra.takeIf { it.isNotBlank() }?.let { "Gotra: $it" },
                            form.mobileNumber.takeIf { it.isNotBlank() }?.let { "Mob: $it" }
                        ).joinToString("  •  "),
                        fontFamily = OdiaFontFamily,
                        fontSize = 12.sp,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${form.membershipCategory}  •  Date: ${form.applicationDate}",
                        fontFamily = OdiaFontFamily,
                        fontSize = 11.5.sp,
                        color = InkMuted
                    )
                }
            }

            // Office Approval Status Selector (ଅନୁମୋଦିତ / ବିଚାରାଧୀନ / ନାକଚ)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "କାର୍ଯ୍ୟାଳୟ ଅନୁମୋଦନ ସ୍ଥିତି / Office Approval Status:",
                    fontFamily = OdiaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    color = InkMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ApprovalStatus.entries.forEach { st ->
                        val isSelected = currentStatus == st
                        val (bg, fg) = when (st) {
                            ApprovalStatus.APPROVED -> ApprovedGreenBg to ApprovedGreen
                            ApprovalStatus.PENDING -> PendingAmberBg to PendingAmber
                            ApprovalStatus.REJECTED -> RejectedRedBg to RejectedRed
                        }
                        Surface(
                            onClick = { onChangeStatus(st) },
                            shape = RoundedCornerShape(9.dp),
                            color = if (isSelected) bg else WarmSandSurface,
                            border = BorderStroke(
                                width = if (isSelected) 1.4.dp else 0.8.dp,
                                color = if (isSelected) fg else WarmBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = st.odia,
                                color = if (isSelected) fg else InkMuted,
                                fontFamily = OdiaFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                maxLines = 1,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = WarmBorder)

            // Action Buttons Row: Digital ID Card, Re-download PDF, Edit, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenIdCard,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("open_id_card_${form.serialNumber}")
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("ID Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRedownloadPdf,
                    border = BorderStroke(1.dp, DeepMaroon),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", color = DeepMaroon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_record_${form.serialNumber}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Record", tint = DeepMaroon)
                }

                IconButton(
                    onClick = onRequestDelete,
                    modifier = Modifier.testTag("delete_record_${form.serialNumber}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Record", tint = RejectedRed)
                }
            }
        }
    }
}
