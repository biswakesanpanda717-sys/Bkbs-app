package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.NotificationsActive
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.BloodDonorEntity
import com.example.data.local.BloodRequestEntity
import com.example.data.model.SamajConstants
import com.example.ui.components.BilingualDropdownField
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.BilingualTextField
import com.example.ui.components.DateInputField
import com.example.ui.components.MiniSamajSealHeader
import com.example.ui.components.SacredInvocationStrip
import com.example.ui.components.SamajEmptyState
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.ApprovedGreenBg
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBg
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandSurface

@Composable
fun BloodDonationScreen(
    donors: List<BloodDonorEntity>,
    requests: List<BloodRequestEntity>,
    onSaveDonor: (BloodDonorEntity) -> Unit,
    onToggleDonorAvailability: (Long, Boolean) -> Unit,
    onDeleteDonor: (Long) -> Unit,
    onSaveRequest: (BloodRequestEntity) -> Unit,
    onToggleRequestFulfilled: (Long, Boolean) -> Unit,
    onDeleteRequest: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedBloodGroup by remember { mutableStateOf("All") }
    var subTab by remember { mutableIntStateOf(0) } // 0 = Donors, 1 = Urgent Requests
    var showRegisterDonorDialog by remember { mutableStateOf(false) }
    var showPostRequestDialog by remember { mutableStateOf(false) }

    val filteredDonors = remember(donors, selectedBloodGroup) {
        if (selectedBloodGroup == "All") donors else donors.filter { it.bloodGroup.equals(selectedBloodGroup, ignoreCase = true) }
    }
    val filteredRequests = remember(requests, selectedBloodGroup) {
        if (selectedBloodGroup == "All") requests else requests.filter { it.bloodGroup.equals(selectedBloodGroup, ignoreCase = true) }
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
                    badge = "ରକ୍ତଦାନ",
                    odiaTitle = "ରକ୍ତଦାନ ସେବା ଓ ଜରୁରୀ ସହାୟତା",
                    englishTitle = "Rourkela Blood Donor Directory & Urgent Hospital Request Board"
                )
            }

            // Blood Group Filter Pills (All, A+, A-, B+, B-, AB+, AB-, O+, O-)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ରକ୍ତ ବର୍ଗ ବାଛନ୍ତୁ / Filter by Blood Group:",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = DeepMaroon
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        val allPills = listOf("All") + SamajConstants.BLOOD_GROUPS
                        allPills.forEach { bg ->
                            val selected = selectedBloodGroup == bg
                            val donorCount = if (bg == "All") donors.size else donors.count { it.bloodGroup.equals(bg, ignoreCase = true) }
                            FilterChip(
                                selected = selected,
                                onClick = { selectedBloodGroup = bg },
                                label = {
                                    Text(
                                        text = if (bg == "All") "ସମସ୍ତ / All ($donorCount)" else "$bg ($donorCount)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BloodCrimson,
                                    selectedLabelColor = Color.White,
                                    containerColor = BloodCrimsonBg,
                                    labelColor = DeepMaroon
                                ),
                                modifier = Modifier.testTag("blood_filter_$bg")
                            )
                        }
                    }
                }
            }

            // Sub-Tab Switcher: Donor Directory vs Urgent Hospital Requests
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { subTab = 0 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (subTab == 0) DeepMaroon else WarmSandSurface,
                            contentColor = if (subTab == 0) Color.White else InkCharcoal
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("blood_tab_donors")
                    ) {
                        Icon(Icons.Default.Bloodtype, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ରକ୍ତଦାତା (${filteredDonors.size})", fontFamily = OdiaFontFamily, fontSize = 12.5.sp)
                    }

                    Button(
                        onClick = { subTab = 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (subTab == 1) BloodCrimson else WarmSandSurface,
                            contentColor = if (subTab == 1) Color.White else InkCharcoal
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("blood_tab_requests")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ଜରୁରୀ ଅନୁରୋଧ (${filteredRequests.size})", fontFamily = OdiaFontFamily, fontSize = 12.5.sp)
                    }
                }
            }

            // Action CTA Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showRegisterDonorDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("register_blood_donor_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("ରକ୍ତଦାତା ହୁଅନ୍ତୁ / Register Donor", fontFamily = OdiaFontFamily, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showPostRequestDialog = true },
                        border = BorderStroke(1.3.dp, BloodCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("post_blood_request_button")
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = BloodCrimson, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("ଜରୁରୀ ରକ୍ତ / Urgent Need", fontFamily = OdiaFontFamily, color = BloodCrimson, fontSize = 12.sp)
                    }
                }
            }

            if (subTab == 0) {
                if (filteredDonors.isEmpty()) {
                    item {
                        SamajEmptyState(
                            icon = Icons.Default.Bloodtype,
                            odiaTitle = "କୌଣସି ରକ୍ତଦାତା ପଞ୍ଜୀକୃତ ନାହାନ୍ତି",
                            englishTitle = if (selectedBloodGroup == "All") "No Blood Donors Yet" else "No $selectedBloodGroup Donors Yet",
                            subtitle = "Register as a donor here, or add Family Blood Donors in Part 4 of the Member Form.",
                            actionLabel = "ରକ୍ତଦାତା ପଞ୍ଜୀକରଣ / Register Donor",
                            onAction = { showRegisterDonorDialog = true },
                            actionTag = "blood_empty_donor_btn"
                        )
                    }
                } else {
                    items(filteredDonors, key = { it.id }) { donor ->
                        BloodDonorCard(
                            donor = donor,
                            onCall = { phone ->
                                if (phone.isNotBlank()) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
                                }
                            },
                            onToggleAvailable = { avail -> onToggleDonorAvailability(donor.id, avail) },
                            onDelete = { onDeleteDonor(donor.id) }
                        )
                    }
                }
            } else {
                if (filteredRequests.isEmpty()) {
                    item {
                        SamajEmptyState(
                            icon = Icons.Default.LocalHospital,
                            odiaTitle = "କୌଣସି ଜରୁରୀ ରକ୍ତ ଅନୁରୋଧ ନାହିଁ",
                            englishTitle = "No Active Urgent Blood Requests",
                            subtitle = "Post an urgent blood requirement for IGH, RGH, Hi-Tech, CWS, or JP Hospital in Rourkela.",
                            actionLabel = "ଜରୁରୀ ଅନୁରୋଧ ପୋଷ୍ଟ / Post Request",
                            onAction = { showPostRequestDialog = true },
                            actionTag = "blood_empty_request_btn"
                        )
                    }
                } else {
                    items(filteredRequests, key = { it.id }) { req ->
                        UrgentBloodRequestCard(
                            request = req,
                            onCall = { phone ->
                                if (phone.isNotBlank()) {
                                    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))) }
                                }
                            },
                            onToggleFulfilled = { fulfilled -> onToggleRequestFulfilled(req.id, fulfilled) },
                            onDelete = { onDeleteRequest(req.id) }
                        )
                    }
                }
            }
        }
    }

    if (showRegisterDonorDialog) {
        RegisterDonorDialog(
            onDismiss = { showRegisterDonorDialog = false },
            onSave = { donor ->
                onSaveDonor(donor)
                showRegisterDonorDialog = false
            }
        )
    }

    if (showPostRequestDialog) {
        PostUrgentRequestDialog(
            onDismiss = { showPostRequestDialog = false },
            onSave = { req ->
                onSaveRequest(req)
                showPostRequestDialog = false
                subTab = 1
            }
        )
    }
}

@Composable
private fun BloodDonorCard(
    donor: BloodDonorEntity,
    onCall: (String) -> Unit,
    onToggleAvailable: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BloodCrimson),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = donor.bloodGroup,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = donor.donorName,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = InkCharcoal
                    )
                    Text(
                        text = listOfNotNull(
                            donor.age.takeIf { it.isNotBlank() }?.let { "Age $it" },
                            donor.areaSector.takeIf { it.isNotBlank() }
                        ).joinToString("  •  ").ifBlank { "Rourkela" },
                        fontFamily = OdiaFontFamily,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    if (donor.lastDonationDate.isNotBlank()) {
                        Text(
                            text = "Last Donated: ${donor.lastDonationDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Donor", tint = RejectedRed, modifier = Modifier.size(18.dp))
                }
            }

            HorizontalDivider(color = WarmBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = donor.isAvailable,
                        onCheckedChange = onToggleAvailable,
                        colors = SwitchDefaults.colors(checkedTrackColor = ApprovedGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (donor.isAvailable) "ଉପଲବ୍ଧ / Available" else "ବିଶ୍ରାମରେ / Resting",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (donor.isAvailable) ApprovedGreen else InkMuted
                    )
                }

                Button(
                    onClick = { onCall(donor.mobile) },
                    enabled = donor.mobile.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(donor.mobile.ifBlank { "Call" }, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun UrgentBloodRequestCard(
    request: BloodRequestEntity,
    onCall: (String) -> Unit,
    onToggleFulfilled: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val isCritical = request.urgency.contains("Critical", ignoreCase = true)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (request.isFulfilled) WarmSandSurface else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (!request.isFulfilled && isCritical) 1.6.dp else 1.dp,
            color = if (!request.isFulfilled && isCritical) BloodCrimson else WarmBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = BloodCrimson, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "${request.bloodGroup} • ${request.unitsRequired} Unit(s)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = if (request.isFulfilled) ApprovedGreenBg else if (isCritical) BloodCrimsonBg else SacredGoldContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (request.isFulfilled) "✓ ପୂରଣ ହେଲା / Fulfilled" else request.urgency,
                            color = if (request.isFulfilled) ApprovedGreen else if (isCritical) BloodCrimson else DeepMaroon,
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Request", tint = RejectedRed, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = "ରୋଗୀ / Patient: ${request.patientName}",
                fontFamily = OdiaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = InkCharcoal
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalHospital, contentDescription = null, tint = BloodCrimson, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = listOf(request.hospitalName, request.wardOrBed).filter { it.isNotBlank() }.joinToString(" • "),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = DeepMaroon
                )
            }

            if (request.notes.isNotBlank()) {
                Text(request.notes, style = MaterialTheme.typography.bodySmall, color = InkMuted)
            }

            HorizontalDivider(color = WarmBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onToggleFulfilled(!request.isFulfilled) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ApprovedGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (request.isFulfilled) "Re-open" else "Mark Fulfilled",
                        fontSize = 12.sp,
                        color = ApprovedGreen
                    )
                }

                Button(
                    onClick = { onCall(request.attendantPhone) },
                    enabled = request.attendantPhone.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(request.attendantName.ifBlank { "Call Attendant" }, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun RegisterDonorDialog(
    onDismiss: () -> Unit,
    onSave: (BloodDonorEntity) -> Unit
) {
    var donorName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("ପୁରୁଷ / Male") }
    var mobile by remember { mutableStateOf("") }
    var areaSector by remember { mutableStateOf("Jhirpani, Rourkela") }
    var lastDonation by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = WarmIvory
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ରକ୍ତଦାତା ପଞ୍ଜୀକରଣ / Register as Donor",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepMaroon
                    )
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }

                BilingualTextField(value = donorName, onValueChange = { donorName = it }, label = "ରକ୍ତଦାତାଙ୍କ ନାମ / Donor Name *")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualDropdownField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = "ରକ୍ତ ବର୍ଗ / Blood Group *",
                        options = SamajConstants.BLOOD_GROUPS,
                        modifier = Modifier.weight(1f)
                    )
                    BilingualTextField(
                        value = age,
                        onValueChange = { age = it.filter { c -> c.isDigit() }.take(2) },
                        label = "ବୟସ / Age (18-65)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                BilingualDropdownField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = "ଲିଙ୍ଗ / Gender",
                    options = SamajConstants.GENDERS
                )

                BilingualTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { c -> c.isDigit() || c == '+' }.take(13) },
                    label = "ମୋବାଇଲ୍ ନଂ / Mobile Number *",
                    keyboardType = KeyboardType.Phone
                )

                BilingualTextField(
                    value = areaSector,
                    onValueChange = { areaSector = it },
                    label = "ଅଞ୍ଚଳ / ସେକ୍ଟର (Area / Sector in Rourkela)"
                )

                DateInputField(
                    value = lastDonation,
                    onValueChange = { lastDonation = it },
                    label = "ଶେଷ ରକ୍ତଦାନ ତାରିଖ (ଇଚ୍ଛାଧୀନ) / Last Donation Date"
                )

                Button(
                    onClick = {
                        if (donorName.isNotBlank() && mobile.isNotBlank()) {
                            onSave(
                                BloodDonorEntity(
                                    donorName = donorName.trim(),
                                    bloodGroup = bloodGroup,
                                    age = age.trim(),
                                    gender = gender,
                                    mobile = mobile.trim(),
                                    areaSector = areaSector.trim(),
                                    lastDonationDate = lastDonation.trim(),
                                    isAvailable = true
                                )
                            )
                        }
                    },
                    enabled = donorName.isNotBlank() && mobile.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_donor_submit")
                ) {
                    Text("ପଞ୍ଜୀକରଣ କରନ୍ତୁ / Register Donor", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PostUrgentRequestDialog(
    onDismiss: () -> Unit,
    onSave: (BloodRequestEntity) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var unitsRequired by remember { mutableStateOf("1") }
    var hospitalName by remember { mutableStateOf(SamajConstants.ROURKELA_HOSPITALS.first()) }
    var wardOrBed by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("ଅତି ଜରୁରୀ / Critical") }
    var attendantName by remember { mutableStateOf("") }
    var attendantPhone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = WarmIvory
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ଜରୁରୀ ରକ୍ତ ଅନୁରୋଧ / Urgent Blood Need",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = BloodCrimson
                    )
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }

                BilingualTextField(value = patientName, onValueChange = { patientName = it }, label = "ରୋଗୀଙ୍କ ନାମ / Patient Name *")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualDropdownField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = "ଆବଶ୍ୟକ ରକ୍ତ / Blood Group *",
                        options = SamajConstants.BLOOD_GROUPS,
                        modifier = Modifier.weight(1.1f)
                    )
                    BilingualTextField(
                        value = unitsRequired,
                        onValueChange = { unitsRequired = it.filter { c -> c.isDigit() }.take(2) },
                        label = "ୟୁନିଟ୍ / Units",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                BilingualDropdownField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = "ଡାକ୍ତରଖାନା / Rourkela Hospital *",
                    options = SamajConstants.ROURKELA_HOSPITALS,
                    allowCustomTyping = true
                )

                BilingualTextField(value = wardOrBed, onValueChange = { wardOrBed = it }, label = "ୱାର୍ଡ / ବେଡ୍ ନଂ (Ward / ICU / Bed)")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ଅତି ଜରୁରୀ / Critical", "ଜରୁରୀ / Urgent").forEach { level ->
                        FilterChip(
                            selected = urgency == level,
                            onClick = { urgency = level },
                            label = { Text(level, fontFamily = OdiaFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BloodCrimson,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                BilingualTextField(value = attendantName, onValueChange = { attendantName = it }, label = "ସହଯୋଗୀଙ୍କ ନାମ / Attendant Name")
                BilingualTextField(
                    value = attendantPhone,
                    onValueChange = { attendantPhone = it.filter { c -> c.isDigit() || c == '+' }.take(13) },
                    label = "ଯୋଗାଯୋଗ ନଂ / Attendant Mobile *",
                    keyboardType = KeyboardType.Phone
                )
                BilingualTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "ଅତିରିକ୍ତ ବିବରଣୀ / Notes (e.g., Platelets / Surgery)",
                    singleLine = false,
                    minLines = 2
                )

                Button(
                    onClick = {
                        if (patientName.isNotBlank() && attendantPhone.isNotBlank()) {
                            onSave(
                                BloodRequestEntity(
                                    patientName = patientName.trim(),
                                    bloodGroup = bloodGroup,
                                    unitsRequired = unitsRequired.ifBlank { "1" },
                                    hospitalName = hospitalName.trim(),
                                    wardOrBed = wardOrBed.trim(),
                                    urgency = urgency,
                                    attendantName = attendantName.trim(),
                                    attendantPhone = attendantPhone.trim(),
                                    notes = notes.trim()
                                )
                            )
                        }
                    },
                    enabled = patientName.isNotBlank() && attendantPhone.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_request_submit")
                ) {
                    Text("ଜରୁରୀ ଅନୁରୋଧ ପୋଷ୍ଟ କରନ୍ତୁ / Post Urgent Request", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
