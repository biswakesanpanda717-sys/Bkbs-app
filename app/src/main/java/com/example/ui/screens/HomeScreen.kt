package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Elderly
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SamajConstants
import com.example.data.model.SamajStats
import com.example.data.model.ServicePillar
import com.example.ui.components.BilingualSectionHeader
import com.example.ui.components.SacredInvocationStrip
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.BloodCrimsonBg
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepMaroonContainer
import com.example.ui.theme.DeepMaroonDark
import com.example.ui.theme.DisplaySerifFont
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronDark
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmBorder
import com.example.ui.theme.WarmSandSurface

@Composable
fun HomeScreen(
    stats: SamajStats,
    nextSerialPreview: String,
    onNavigateToTab: (Int) -> Unit,
    onStartNewForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Official Sacred Header + Hero Banner
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                SacredInvocationStrip()
                HeroSamajBanner()
            }
        }

        // Quick Primary Actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartNewForm,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("home_new_member_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("ନୂତନ ସଦସ୍ୟ", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Form $nextSerialPreview", fontSize = 10.5.sp, color = SacredGoldContainer)
                    }
                }

                OutlinedButton(
                    onClick = { onNavigateToTab(2) },
                    border = BorderStroke(1.3.dp, DeepMaroon),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 13.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_records_button")
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text("ସଂରକ୍ଷିତ ତଥ୍ୟ", fontFamily = OdiaFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepMaroon)
                        Text("ID Card & PDF", fontSize = 10.5.sp, color = InkMuted)
                    }
                }
            }
        }

        // Live Community Stats Grid (2x2)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BilingualSectionHeader(
                    badge = "LIVE",
                    odiaTitle = "ସମାଜର ସଜୀବ ପରିସଂଖ୍ୟାନ",
                    englishTitle = "Live Community Statistics (Synced from Device Records)"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCounterCard(
                        count = stats.registeredFamilies,
                        odiaLabel = "ପଞ୍ଜୀକୃତ ପରିବାର",
                        englishLabel = "Registered Families",
                        icon = Icons.Default.HomeWork,
                        accentBg = DeepMaroonContainer,
                        accentTint = DeepMaroon,
                        onClick = { onNavigateToTab(2) },
                        modifier = Modifier.weight(1f)
                    )
                    StatCounterCard(
                        count = stats.totalMembers,
                        odiaLabel = "ମୋଟ ସଦସ୍ୟ",
                        englishLabel = "Total Members",
                        icon = Icons.Default.Groups,
                        accentBg = SacredGoldContainer,
                        accentTint = SacredSaffronDark,
                        onClick = { onNavigateToTab(2) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCounterCard(
                        count = stats.matrimonialProfiles,
                        odiaLabel = "ବିବାହ ପ୍ରୋଫାଇଲ୍",
                        englishLabel = "Matrimonial Profiles",
                        icon = Icons.Default.Favorite,
                        accentBg = Color(0xFFFCE7F3),
                        accentTint = Color(0xFF9D174D),
                        onClick = { onNavigateToTab(3) },
                        modifier = Modifier.weight(1f)
                    )
                    StatCounterCard(
                        count = stats.bloodDonors,
                        odiaLabel = "ରକ୍ତଦାତା",
                        englishLabel = "Blood Donors",
                        icon = Icons.Default.Bloodtype,
                        accentBg = BloodCrimsonBg,
                        accentTint = BloodCrimson,
                        onClick = { onNavigateToTab(4) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Sacred Motto, Vision & Mission
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Motto Banner
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepMaroon),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(DeepMaroonDark, DeepMaroon, Color(0xFF991B1B)))
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = SacredSaffronGold,
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "ଆଦର୍ଶ ବାକ୍ୟ  •  OUR MOTTO",
                                color = InkCharcoal,
                                fontFamily = OdiaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = SamajConstants.MOTTO_OR,
                            color = SacredGoldContainer,
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${SamajConstants.MOTTO_EN}\"",
                            color = Color.White.copy(alpha = 0.92f),
                            fontFamily = DisplaySerifFont,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Vision & Mission Cards
                EditorialStatementCard(
                    tagOr = "ଦୃଷ୍ଟିଭଙ୍ଗୀ",
                    tagEn = "VISION",
                    odiaBody = "ରାଉରକେଲା ଓ ବ୍ୟାସକ୍ଷେତ୍ର ଅଞ୍ଚଳର ସମସ୍ତ ବ୍ରାହ୍ମଣ ପରିବାରକୁ ଏକତା, ସଂସ୍କାର, ଶିକ୍ଷା ଓ ପରସ୍ପର ସହଯୋଗର ସୂତ୍ରରେ ବାନ୍ଧି ଏକ ଆଦର୍ଶ ଓ ସ୍ୱାବଲମ୍ବୀ ସମାଜ ଗଠନ କରିବା।",
                    englishBody = "To unite every Brahmin family in Byasakshetra and Rourkela in harmony, Vedic heritage, academic excellence, and compassionate mutual support."
                )

                EditorialStatementCard(
                    tagOr = "ଲକ୍ଷ୍ୟ",
                    tagEn = "MISSION",
                    odiaBody = "ପରିବାର ପଞ୍ଜୀକରଣ ମାଧ୍ୟମରେ ମେଧାବୀ ଛାତ୍ରବୃତ୍ତି, ଯୁବ ନିଯୁକ୍ତି, ବିଶ୍ୱସ୍ତ ବିବାହ ସହାୟତା, ଜରୁରୀ ରକ୍ତଦାନ, ବୈଦିକ ସଂସ୍କୃତି ସୁରକ୍ଷା ଏବଂ ବରିଷ୍ଠ ନାଗରିକ ସେବା ଯୋଗାଇଦେବା।",
                    englishBody = "To maintain an organized family directory powering scholarships, career guidance, trusted matrimonial support, 24×7 blood donation, Vedic preservation, and elder care."
                )
            }
        }

        // 6 Service Pillars
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BilingualSectionHeader(
                    badge = "୬ ସ୍ତମ୍ଭ",
                    odiaTitle = "ସମାଜର ୬ଟି ସେବା ସ୍ତମ୍ଭ",
                    englishTitle = "Six Core Service Pillars of Byasakshetra Brahmana Samaj"
                )

                val pillars = SamajConstants.SERVICE_PILLARS
                pillars.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { pillar ->
                            ServicePillarCard(
                                pillar = pillar,
                                onClick = {
                                    pillar.targetTabIndex?.let { onNavigateToTab(it) }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Office Footer Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WarmSandSurface),
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "କାର୍ଯ୍ୟାଳୟ ଯୋଗାଯୋଗ / Official Samaj Office",
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = DeepMaroon
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${SamajConstants.OFFICE_ADDRESS_EN}\n${SamajConstants.OFFICE_ADDRESS_OR}",
                            fontFamily = OdiaFontFamily,
                            fontSize = 12.sp,
                            color = InkCharcoal
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = SamajConstants.OFFICE_EMAIL,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepMaroon
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSamajBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_byasakshetra),
            contentDescription = "Vedavyas Temple and River Confluence at Dawn",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DeepMaroonDark.copy(alpha = 0.58f),
                            DeepMaroonDark.copy(alpha = 0.72f),
                            DeepMaroonDark.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.5.dp, SacredSaffronGold, CircleShape)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_samaj_seal),
                    contentDescription = "Byasakshetra Brahmana Samaj Official Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = SamajConstants.SAMAJ_NAME_OR,
                color = SacredGoldContainer,
                fontFamily = OdiaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = SamajConstants.SAMAJ_NAME_EN,
                color = Color.White,
                fontFamily = DisplaySerifFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "Jhirpani, Rourkela, Sundargarh - 769042  •  ${SamajConstants.OFFICE_EMAIL}",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 11.5.sp,
                textAlign = TextAlign.Center
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(4.dp)
                .background(SacredSaffronGold)
        )
    }
}

@Composable
private fun StatCounterCard(
    count: Int,
    odiaLabel: String,
    englishLabel: String,
    icon: ImageVector,
    accentBg: Color,
    accentTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = englishLabel, tint = accentTint, modifier = Modifier.size(21.dp))
                }
                Text(
                    text = count.toString(),
                    fontFamily = DisplaySerifFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = accentTint
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = odiaLabel,
                fontFamily = OdiaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = englishLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EditorialStatementCard(
    tagOr: String,
    tagEn: String,
    odiaBody: String,
    englishBody: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = SacredGoldContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "$tagOr  •  $tagEn",
                        color = DeepMaroon,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = odiaBody,
                fontFamily = OdiaFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = englishBody,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ServicePillarCard(
    pillar: ServicePillar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (pillar.id) {
        "education" -> Icons.Default.School
        "employment" -> Icons.Default.Work
        "marriage" -> Icons.Default.Favorite
        "blood" -> Icons.Default.Bloodtype
        "vedic" -> Icons.Default.TempleHindu
        else -> Icons.Default.Elderly
    }

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DeepMaroonContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = pillar.titleEn, tint = DeepMaroon, modifier = Modifier.size(20.dp))
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = SacredSaffronDark,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = pillar.titleOr,
                fontFamily = OdiaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = DeepMaroon
            )
            Text(
                text = pillar.titleEn,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = pillar.descriptionOr,
                fontFamily = OdiaFontFamily,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
