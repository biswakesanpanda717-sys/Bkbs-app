package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.MatrimonialProfileEntity
import com.example.data.model.SamajConstants
import com.example.ui.components.BilingualDropdownField
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.BilingualTextField
import com.example.ui.components.DateInputField
import com.example.ui.components.MiniSamajSealHeader
import com.example.ui.components.SacredInvocationStrip
import com.example.ui.components.SamajEmptyState
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepMaroonContainer
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandSurface
import com.example.ui.viewmodel.SamajViewModel

@Composable
fun MarriageAssistantScreen(
    profiles: List<MatrimonialProfileEntity>,
    onSaveProfile: (MatrimonialProfileEntity) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var genderFilter by remember { mutableStateOf("All") } // "All", "ବର / Groom", "କନ୍ୟା / Bride"
    var gotraFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val availableGotras = remember(profiles) {
        val fromDb = profiles.map { it.gotra.trim() }.filter { it.isNotBlank() }.distinct()
        (listOf("All") + fromDb + SamajConstants.COMMON_GOTRAS).distinct()
    }

    val filtered = remember(profiles, searchQuery, genderFilter, gotraFilter) {
        profiles.filter { p ->
            val matchGender = genderFilter == "All" || p.profileType.contains(genderFilter.substringAfter("/").trim(), ignoreCase = true)
            val matchGotra = gotraFilter == "All" || p.gotra.contains(gotraFilter.substringAfter("/").trim(), ignoreCase = true) || p.gotra.equals(gotraFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isBlank() ||
                p.fullName.lowercase().contains(q) ||
                p.gotra.lowercase().contains(q) ||
                p.education.lowercase().contains(q) ||
                p.occupation.lowercase().contains(q) ||
                p.workLocation.lowercase().contains(q) ||
                p.ancestralSasana.lowercase().contains(q)
            matchGender && matchGotra && matchQuery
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BilingualSectionHeader(
                        badge = "ବିବାହ",
                        odiaTitle = "ବିବାହ ସହାୟତା ପରିଚୟ ମଞ୍ଚ",
                        englishTitle = "Marriage Assistant & Gotra Matrimonial Directory",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_matrimonial_profile_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ନୂତନ ବିବାହ ପ୍ରୋଫାଇଲ୍ ଯୋଡ଼ନ୍ତୁ / Add New Matrimonial Profile", fontFamily = OdiaFontFamily)
                }
            }

            // Search input
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text("ଖୋଜନ୍ତୁ / Search Name, Gotra, Education, City...", fontFamily = OdiaFontFamily, fontSize = 13.sp)
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DeepMaroon) },
                    trailingIcon = if (searchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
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
                        .testTag("matrimonial_search_input")
                )
            }

            // Groom / Bride Filter Pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All" to "ସମସ୍ତ / All", "ବର / Groom" to "ବର / Groom", "କନ୍ୟା / Bride" to "କନ୍ୟା / Bride").forEach { (key, label) ->
                        FilterChip(
                            selected = genderFilter == key,
                            onClick = { genderFilter = key },
                            label = { Text(label, fontFamily = OdiaFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Gotra Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ଗୋତ୍ର ଫିଲ୍ଟର / Filter by Gotra:",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableGotras.forEach { gotra ->
                            val selected = gotraFilter == gotra
                            FilterChip(
                                selected = selected,
                                onClick = { gotraFilter = gotra },
                                label = {
                                    Text(
                                        text = if (gotra == "All") "ସମସ୍ତ ଗୋତ୍ର / All" else gotra,
                                        fontFamily = OdiaFontFamily,
                                        fontSize = 11.5.sp
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SacredSaffronGold,
                                    selectedLabelColor = InkCharcoal,
                                    containerColor = WarmSandSurface
                                )
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    SamajEmptyState(
                        icon = Icons.Default.Favorite,
                        odiaTitle = "କୌଣସି ବିବାହ ପ୍ରୋଫାଇଲ୍ ନାହିଁ",
                        englishTitle = "No Matrimonial Profiles Listed",
                        subtitle = "Add a Groom or Bride profile locally to start building the community matrimonial register.",
                        actionLabel = "ପ୍ରୋଫାଇଲ୍ ଯୋଡ଼ନ୍ତୁ / Add Profile",
                        onAction = { showAddDialog = true },
                        actionTag = "matrimonial_empty_add_button"
                    )
                }
            } else {
                items(filtered, key = { it.id }) { profile ->
                    MatrimonialProfileCard(
                        profile = profile,
                        onCall = { phone ->
                            if (phone.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                runCatching { context.startActivity(intent) }
                            }
                        },
                        onDelete = { onDeleteProfile(profile.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddMatrimonialProfileDialog(
            onDismiss = { showAddDialog = false },
            onSave = { entity ->
                onSaveProfile(entity)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MatrimonialProfileCard(
    profile: MatrimonialProfileEntity,
    onCall: (String) -> Unit,
    onDelete: () -> Unit
) {
    val isBride = profile.profileType.contains("Bride", ignoreCase = true) || profile.profileType.contains("କନ୍ୟା")

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = if (isBride) Color(0xFFFCE7F3) else DeepMaroonContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = profile.profileType,
                            color = if (isBride) Color(0xFF9D174D) else DeepMaroon,
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (profile.gotra.isNotBlank()) {
                        Surface(color = SacredGoldContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "ଗୋତ୍ର: ${profile.gotra}",
                                color = DeepMaroon,
                                fontFamily = OdiaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Profile", tint = RejectedRed, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = profile.fullName,
                fontFamily = OdiaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.5.sp,
                color = DeepMaroon
            )

            val metaLine = listOfNotNull(
                profile.age.takeIf { it.isNotBlank() }?.let { "Age: $it" },
                profile.dob.takeIf { it.isNotBlank() }?.let { "DOB: $it" },
                profile.height.takeIf { it.isNotBlank() }?.let { "Ht: $it" }
            ).joinToString("  •  ")
            if (metaLine.isNotBlank()) {
                Text(metaLine, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = InkCharcoal)
            }

            if (profile.education.isNotBlank() || profile.occupation.isNotBlank()) {
                Text(
                    text = listOf(profile.education, profile.occupation, profile.annualIncome)
                        .filter { it.isNotBlank() }.joinToString("  |  "),
                    fontFamily = OdiaFontFamily,
                    fontSize = 13.sp,
                    color = InkCharcoal
                )
            }

            if (profile.fatherName.isNotBlank() || profile.ancestralSasana.isNotBlank()) {
                Text(
                    text = listOfNotNull(
                        profile.fatherName.takeIf { it.isNotBlank() }?.let { "Father: $it" },
                        profile.ancestralSasana.takeIf { it.isNotBlank() }?.let { "Sasana: $it" },
                        profile.workLocation.takeIf { it.isNotBlank() }?.let { "City: $it" }
                    ).joinToString("  •  "),
                    fontFamily = OdiaFontFamily,
                    fontSize = 12.sp,
                    color = InkMuted
                )
            }

            if (profile.expectations.isNotBlank()) {
                Surface(color = WarmSandSurface, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "ଅପେକ୍ଷା / Expectations: ${profile.expectations}",
                        fontFamily = OdiaFontFamily,
                        fontSize = 12.sp,
                        color = InkMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                }
            }

            HorizontalDivider(color = WarmBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contact: ${profile.contactPhone.ifBlank { "Via Samaj Office" }}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepMaroon
                )
                if (profile.contactPhone.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onCall(profile.contactPhone) },
                        border = BorderStroke(1.dp, DeepMaroon),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Call / ଯୋଗାଯୋଗ", fontFamily = OdiaFontFamily, fontSize = 12.sp, color = DeepMaroon)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMatrimonialProfileDialog(
    onDismiss: () -> Unit,
    onSave: (MatrimonialProfileEntity) -> Unit
) {
    var profileType by remember { mutableStateOf("ବର / Groom") }
    var fullName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var gotra by remember { mutableStateOf("") }
    var pravara by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var workLocation by remember { mutableStateOf("Rourkela") }
    var fatherName by remember { mutableStateOf("") }
    var ancestralSasana by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var expectations by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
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
                        text = "ନୂତନ ବିବାହ ପ୍ରୋଫାଇଲ୍ / Add Profile",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DeepMaroon
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ବର / Groom", "କନ୍ୟା / Bride").forEach { type ->
                        FilterChip(
                            selected = profileType == type,
                            onClick = { profileType = type },
                            label = { Text(type, fontFamily = OdiaFontFamily) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                BilingualTextField(value = fullName, onValueChange = { fullName = it }, label = "ସମ୍ପୂର୍ଣ୍ଣ ନାମ / Full Name *")

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateInputField(
                        value = dob,
                        onValueChange = { d ->
                            dob = d
                            SamajViewModel.calculateAgeFromDob(d)?.let { age = it }
                        },
                        label = "ଜନ୍ମ ତାରିଖ / DOB",
                        modifier = Modifier.weight(1.3f)
                    )
                    BilingualTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = "ବୟସ / Age",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(0.7f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BilingualDropdownField(
                        value = gotra,
                        onValueChange = { gotra = it },
                        label = "ଗୋତ୍ର / Gotra *",
                        options = SamajConstants.COMMON_GOTRAS,
                        allowCustomTyping = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    BilingualTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = "ଉଚ୍ଚତା / Height",
                        placeholder = "5'8\"",
                        modifier = Modifier.weight(0.8f)
                    )
                }

                BilingualTextField(value = pravara, onValueChange = { pravara = it }, label = "ପ୍ରବର / Pravara")
                BilingualTextField(value = education, onValueChange = { education = it }, label = "ଶିକ୍ଷା / Education")
                BilingualTextField(value = occupation, onValueChange = { occupation = it }, label = "ବୃତ୍ତି / Occupation & Package")
                BilingualTextField(value = workLocation, onValueChange = { workLocation = it }, label = "କର୍ମସ୍ଥାନ / Work City")
                BilingualTextField(value = fatherName, onValueChange = { fatherName = it }, label = "ପିତାଙ୍କ ନାମ / Father's Name")
                BilingualTextField(value = ancestralSasana, onValueChange = { ancestralSasana = it }, label = "ପୈତୃକ ଶାସନ / Ancestral Sasana")
                BilingualTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it.filter { c -> c.isDigit() || c == '+' }.take(13) },
                    label = "ଯୋଗାଯୋଗ ମୋବାଇଲ୍ / Contact Mobile *",
                    keyboardType = KeyboardType.Phone
                )
                BilingualTextField(
                    value = expectations,
                    onValueChange = { expectations = it },
                    label = "ଅପେକ୍ଷା / Partner Expectations",
                    singleLine = false,
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        if (fullName.isNotBlank()) {
                            onSave(
                                MatrimonialProfileEntity(
                                    profileType = profileType,
                                    fullName = fullName.trim(),
                                    dob = dob.trim(),
                                    age = age.trim(),
                                    height = height.trim(),
                                    gotra = gotra.trim(),
                                    pravara = pravara.trim(),
                                    education = education.trim(),
                                    occupation = occupation.trim(),
                                    workLocation = workLocation.trim(),
                                    fatherName = fatherName.trim(),
                                    ancestralSasana = ancestralSasana.trim(),
                                    contactPhone = contactPhone.trim(),
                                    expectations = expectations.trim()
                                )
                            )
                        }
                    },
                    enabled = fullName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_matrimonial_profile_submit")
                ) {
                    Text("ସଂରକ୍ଷଣ କରନ୍ତୁ / Save Matrimonial Profile", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
