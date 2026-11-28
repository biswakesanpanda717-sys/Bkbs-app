package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DigitalIdCardDialog
import com.example.ui.screens.BloodDonationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarriageAssistantScreen
import com.example.ui.screens.MemberFormScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.theme.ByasakshetraSamajTheme
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.DeepMaroonContainer
import com.example.ui.theme.OdiaFontFamily
import com.example.ui.viewmodel.SamajViewModel
import com.example.util.MediaStorageHelper

private data class NavDestination(
    val index: Int,
    val labelEn: String,
    val labelOr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val SAMAJ_TABS = listOf(
    NavDestination(0, "Home", "ମୂଳପୃଷ୍ଠା", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(1, "Form", "ଫର୍ମ", Icons.Filled.Description, Icons.Outlined.Description, "nav_form"),
    NavDestination(2, "Records", "ତଥ୍ୟ", Icons.Filled.Badge, Icons.Outlined.Badge, "nav_records"),
    NavDestination(3, "Vivaha", "ବିବାହ", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_marriage"),
    NavDestination(4, "Blood", "ରକ୍ତଦାନ", Icons.Filled.Bloodtype, Icons.Outlined.Bloodtype, "nav_blood")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#5B1111"))
        )
        setContent {
            ByasakshetraSamajTheme {
                ByasakshetraSamajApp()
            }
        }
    }
}

@Composable
fun ByasakshetraSamajApp(viewModel: SamajViewModel = viewModel()) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val stats by viewModel.liveStats.collectAsStateWithLifecycle()
    val formDraft by viewModel.formDraft.collectAsStateWithLifecycle()
    val memberForms by viewModel.memberForms.collectAsStateWithLifecycle()
    val matrimonialProfiles by viewModel.matrimonialProfiles.collectAsStateWithLifecycle()
    val bloodDonors by viewModel.bloodDonors.collectAsStateWithLifecycle()
    val bloodRequests by viewModel.bloodRequests.collectAsStateWithLifecycle()
    val idCardMember by viewModel.idCardMember.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Back press on any secondary tab returns gracefully to Home
    BackHandler(enabled = selectedTab != 0) {
        viewModel.selectTab(0)
    }

    LaunchedEffect(feedback?.id) {
        val event = feedback ?: return@LaunchedEffect
        val actionLabel = if (event.exportResult?.shareUri != null) "Open / Share" else null
        val result = snackbarHostState.showSnackbar(
            message = event.message,
            actionLabel = actionLabel,
            duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed && event.exportResult?.shareUri != null) {
            MediaStorageHelper.openExportedDocument(
                context = context,
                uri = event.exportResult.shareUri,
                mimeType = event.exportResult.mimeType
            )
        }
        viewModel.dismissFeedback()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        SAMAJ_TABS.forEach { tab ->
                            val isSelected = selectedTab == tab.index
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab.index) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelEn,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepMaroon,
                                    selectedTextColor = DeepMaroon,
                                    indicatorColor = DeepMaroonContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SAMAJ_TABS.forEach { tab ->
                            val isSelected = selectedTab == tab.index
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab.index) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelOr,
                                        fontFamily = OdiaFontFamily,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepMaroon,
                                    selectedTextColor = DeepMaroon,
                                    indicatorColor = DeepMaroonContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    when (selectedTab) {
                        0 -> HomeScreen(
                            stats = stats,
                            nextSerialPreview = formDraft.serialNumber,
                            onNavigateToTab = { viewModel.selectTab(it) },
                            onStartNewForm = { viewModel.startNewForm() },
                            modifier = contentModifier
                        )
                        1 -> MemberFormScreen(
                            draft = formDraft,
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                        2 -> RecordsScreen(
                            forms = memberForms,
                            onStartNewForm = { viewModel.startNewForm() },
                            onEditForm = { viewModel.editExistingForm(it) },
                            onDeleteForm = { viewModel.deleteMemberForm(it) },
                            onRedownloadPdf = { viewModel.redownloadFormPdf(it) },
                            onOpenIdCard = { viewModel.openIdCard(it) },
                            onUpdateApproval = { id, status -> viewModel.updateMemberApproval(id, status) },
                            modifier = contentModifier
                        )
                        3 -> MarriageAssistantScreen(
                            profiles = matrimonialProfiles,
                            onSaveProfile = { viewModel.saveMatrimonialProfile(it) },
                            onDeleteProfile = { viewModel.deleteMatrimonialProfile(it) },
                            modifier = contentModifier
                        )
                        4 -> BloodDonationScreen(
                            donors = bloodDonors,
                            requests = bloodRequests,
                            onSaveDonor = { viewModel.saveBloodDonor(it) },
                            onToggleDonorAvailability = { id, avail -> viewModel.toggleBloodDonorAvailability(id, avail) },
                            onDeleteDonor = { viewModel.deleteBloodDonor(it) },
                            onSaveRequest = { viewModel.saveBloodRequest(it) },
                            onToggleRequestFulfilled = { id, ful -> viewModel.toggleBloodRequestFulfilled(id, ful) },
                            onDeleteRequest = { viewModel.deleteBloodRequest(it) },
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    // Auto-Generated Digital Membership ID Card Dialog (Front & Back + QR + Download/Print)
    idCardMember?.let { member ->
        DigitalIdCardDialog(
            member = member,
            onDismiss = { viewModel.closeIdCard() },
            onDownloadPdf = { viewModel.exportIdCardPdf(it) },
            onDownloadPng = { viewModel.exportIdCardImage(it) }
        )
    }
}
