package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MemberFormEntity
import com.example.data.model.ApprovalStatus
import com.example.data.model.SamajConstants
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepMaroonDark
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.theme.SacredGoldContainer
import com.example.ui.theme.SacredSaffronGold
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.WarmSandSurface
import com.example.util.IdCardExporter
import com.example.util.QrCodeGenerator
import java.io.File

@Composable
fun DigitalIdCardDialog(
    member: MemberFormEntity,
    onDismiss: () -> Unit,
    onDownloadPdf: (MemberFormEntity) -> Unit,
    onDownloadPng: (MemberFormEntity) -> Unit
) {
    val context = LocalContext.current
    var viewMode by remember { mutableIntStateOf(2) } // 0=Front, 1=Back, 2=Both

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = WarmIvory
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Dialog Title Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ଡିଜିଟାଲ୍ ସଦସ୍ୟତା ପରିଚୟ ପତ୍ର",
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DeepMaroon
                        )
                        Text(
                            text = "Digital Membership ID Card • ${member.serialNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close ID Card")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // View Mode Toggle Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ସମ୍ମୁଖ / Front", "ପୃଷ୍ଠ / Back", "ଉଭୟ / Both").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = viewMode == idx,
                            onClick = { viewMode = idx },
                            label = { Text(label, fontFamily = OdiaFontFamily, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (viewMode == 0 || viewMode == 2) {
                    Text(
                        text = "FRONT SIDE (ସମ୍ମୁଖ ଭାଗ)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    IdCardFrontView(member = member)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (viewMode == 1 || viewMode == 2) {
                    Text(
                        text = "BACK SIDE (ପୃଷ୍ଠ ଭାଗ)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    IdCardBackView(member = member)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                HorizontalDivider(color = SacredSaffronGold.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(12.dp))

                // Download & Print Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onDownloadPdf(member) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_id_pdf_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { onDownloadPng(member) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, DeepMaroon),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("download_id_png_button")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PNG", color = DeepMaroon, fontSize = 13.sp)
                    }

                    Button(
                        onClick = { IdCardExporter.printIdCard(context, member) },
                        colors = ButtonDefaults.buttonColors(containerColor = SacredSaffronGold, contentColor = InkCharcoal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("print_id_card_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun IdCardFrontView(member: MemberFormEntity, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f), // Standard CR80 ID Card ratio
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.5.dp, DeepMaroon),
        colors = CardDefaults.cardColors(containerColor = WarmIvory)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Maroon Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DeepMaroonDark, DeepMaroon, DeepMaroonDark)))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.2.dp, SacredSaffronGold, CircleShape)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_samaj_seal),
                            contentDescription = "Byasakshetra Brahmana Samaj Official Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = SamajConstants.MOTTO_OR,
                            color = SacredGoldContainer,
                            fontFamily = OdiaFontFamily,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = SamajConstants.SAMAJ_NAME_EN,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = SamajConstants.SAMAJ_NAME_OR,
                            color = SacredGoldContainer,
                            fontFamily = OdiaFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(SacredSaffronGold)
            )

            // Body
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Photo + Serial ID Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(74.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 68.dp, height = 80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarmSandSurface)
                            .border(1.5.dp, SacredSaffronGold, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (member.passportPhotoPath.isNotBlank() && File(member.passportPhotoPath).exists()) {
                            AsyncImage(
                                model = File(member.passportPhotoPath),
                                contentDescription = "Member Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(32.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = DeepMaroon,
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = member.serialNumber.ifBlank { "BKBS2026/001" },
                            color = SacredGoldContainer,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right Member Details
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = member.fullName.ifBlank { "Member Name" },
                        color = DeepMaroonDark,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Surface(color = SacredGoldContainer, shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = member.membershipCategory.substringBefore(" "),
                                color = DeepMaroon,
                                fontFamily = OdiaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        if (member.bloodGroup.isNotBlank()) {
                            Surface(color = BloodCrimson, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = "Blood: ${member.bloodGroup}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    IdFieldLine("ପିତା / Father:", member.fatherName)
                    IdFieldLine("ଗୋତ୍ର / Gotra:", member.gotra)
                    IdFieldLine("ମୋବାଇଲ୍ / Mob:", member.mobileNumber)
                    IdFieldLine("ସ୍ଥିତି / Status:", ApprovalStatus.fromString(member.approvalStatus).bilingual())
                }
            }

            // Bottom Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepMaroon)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Jhirpani, Rourkela - 769042",
                    color = SacredGoldContainer,
                    fontSize = 8.sp
                )
                Text(
                    text = "Authorized Signatory",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 8.sp
                )
            }
        }
    }
}

@Composable
private fun IdFieldLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = InkMuted,
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.sp,
            modifier = Modifier.width(68.dp)
        )
        Text(
            text = value.ifBlank { "-" },
            color = InkCharcoal,
            fontFamily = OdiaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IdCardBackView(member: MemberFormEntity, modifier: Modifier = Modifier) {
    val qrBitmap = remember(member.serialNumber, member.fullName, member.approvalStatus) {
        val payload = IdCardExporter.buildVerificationQrPayload(member)
        QrCodeGenerator.generateBitmap(payload, sizePx = 280).asImageBitmap()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.5.dp, DeepMaroon),
        colors = CardDefaults.cardColors(containerColor = WarmIvory)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepMaroon)
                    .padding(vertical = 5.dp, horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VERIFICATION & EMERGENCY DETAILS  •  ${member.serialNumber}",
                    color = SacredGoldContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(SacredSaffronGold)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Address & Emergency Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "ଠିକଣା / ADDRESS:",
                            color = DeepMaroon,
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        Text(
                            text = member.getLocalFullAddress()
                                .ifBlank { member.permanentAddress.ifBlank { "Jhirpani, Rourkela - 769042" } },
                            color = InkCharcoal,
                            fontFamily = OdiaFontFamily,
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        color = SacredGoldContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(0.8.dp, SacredSaffronGold)
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            Text(
                                text = "ଜରୁରୀ ଯୋଗାଯୋଗ / EMERGENCY:",
                                color = DeepMaroon,
                                fontFamily = OdiaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp
                            )
                            val emLine = listOf(member.emergencyName, member.emergencyRelation)
                                .filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Self / Family" }
                            Text(
                                text = emLine,
                                color = InkCharcoal,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ph: ${member.emergencyPhone.ifBlank { member.mobileNumber.ifBlank { "-" } }}",
                                color = DeepMaroonDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Verification QR Code
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(90.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .border(1.dp, SacredSaffronGold, RoundedCornerShape(8.dp))
                            .padding(3.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "Member Verification QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "VERIFY QR",
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Office Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepMaroon)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "If found, return to: ${SamajConstants.OFFICE_ADDRESS_EN}",
                    color = SacredGoldContainer,
                    fontSize = 7.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Email: ${SamajConstants.OFFICE_EMAIL}",
                    color = Color.White,
                    fontSize = 7.5.sp
                )
            }
        }
    }
}
