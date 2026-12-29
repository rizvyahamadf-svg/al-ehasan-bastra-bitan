package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.KhataPhotoEntity
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.ui.BottomTab
import com.example.ui.ShopViewModel
import com.example.ui.components.DeviceAvatar
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PhotoLightboxDialog
import com.example.ui.components.SyncStatusBadge
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StaffScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AlEhasanTheme
import com.example.util.ImageCompressor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlEhasanApp()
        }
    }
}

private data class NavTabItem(
    val tab: BottomTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun AlEhasanApp(vm: ShopViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val isBengali = prefs.language == AppLanguage.BN
    val strings = remember(prefs.language) { stringsFor(prefs.language) }

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val isViewingToday by vm.isViewingToday.collectAsStateWithLifecycle()
    val todaySummary by vm.todaySummary.collectAsStateWithLifecycle()
    val todayStaffPayouts by vm.todayStaffPayouts.collectAsStateWithLifecycle()
    val allTransactions by vm.allTransactions.collectAsStateWithLifecycle()
    val allParties by vm.allParties.collectAsStateWithLifecycle()
    val allDevices by vm.allDevices.collectAsStateWithLifecycle()
    val currentDeviceId by vm.currentDeviceId.collectAsStateWithLifecycle()
    val devicesById = remember(allDevices) { allDevices.associateBy { it.deviceId } }
    val currentDevice = remember(devicesById, currentDeviceId) { devicesById[currentDeviceId] }

    val allStaff by vm.allStaff.collectAsStateWithLifecycle()
    val staffMonth by vm.staffMonth.collectAsStateWithLifecycle()
    val staffSummaries by vm.staffSummaries.collectAsStateWithLifecycle()
    val staffBalances by vm.currentMonthStaffBalances.collectAsStateWithLifecycle()
    val historySummary by vm.historySummary.collectAsStateWithLifecycle()
    val syncStatus by vm.syncStatus.collectAsStateWithLifecycle()
    val lastSyncError by vm.lastSyncError.collectAsStateWithLifecycle()
    val isUploadingPhoto by vm.isUploadingPhoto.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var viewingPhoto by remember { mutableStateOf<KhataPhotoEntity?>(null) }

    // Track target date for khata camera / gallery photo capture
    var pendingPhotoDate by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Track target deviceId for profile photo camera / gallery capture
    var pendingProfileDeviceId by remember { mutableStateOf<String?>(null) }
    var pendingProfileCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        val date = pendingPhotoDate
        if (success && uri != null && date != null) {
            vm.attachKhataPhoto(uri, date)
        }
        pendingCameraUri = null
        pendingPhotoDate = null
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val date = pendingPhotoDate
        if (uri != null && date != null) {
            vm.attachKhataPhoto(uri, date)
        }
        pendingPhotoDate = null
    }

    val profileCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingProfileCameraUri
        val devId = pendingProfileDeviceId
        if (success && uri != null && !devId.isNullOrBlank()) {
            vm.updateDevicePhoto(devId, uri)
        }
        pendingProfileCameraUri = null
        pendingProfileDeviceId = null
    }

    val profileGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val devId = pendingProfileDeviceId
        if (uri != null && !devId.isNullOrBlank()) {
            vm.updateDevicePhoto(devId, uri)
        }
        pendingProfileDeviceId = null
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            vm.importBackup(uri)
        }
    }

    val launchCameraForDate: (String) -> Unit = { dateIso ->
        val (uri, _) = ImageCompressor.createCameraOutputUri(context)
        pendingPhotoDate = dateIso
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    val launchGalleryForDate: (String) -> Unit = { dateIso ->
        pendingPhotoDate = dateIso
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val launchProfileCameraForDevice: (String) -> Unit = { devId ->
        val (uri, _) = ImageCompressor.createCameraOutputUri(context)
        pendingProfileDeviceId = devId
        pendingProfileCameraUri = uri
        profileCameraLauncher.launch(uri)
    }

    val launchProfileGalleryForDevice: (String) -> Unit = { devId ->
        pendingProfileDeviceId = devId
        profileGalleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            val duration = if (msg.contains("\n") || msg.contains("HTTP")) {
                SnackbarDuration.Long
            } else {
                SnackbarDuration.Short
            }
            snackbarHostState.showSnackbar(message = msg, duration = duration)
        }
    }

    AlEhasanTheme(isBengali = isBengali) {
        Crossfade(targetState = prefs.isUnlocked, label = "lock_transition") { unlocked ->
            if (!unlocked) {
                LockScreen(
                    initialUserName = prefs.userName,
                    lockedByRemoteChange = prefs.lockedByRemoteChange,
                    strings = strings,
                    onToggleLanguage = vm::toggleLanguage,
                    onUnlock = vm::attemptUnlock,
                )
            } else {
                // Return to Today tab on system back press from secondary tabs
                if (selectedTab != BottomTab.TODAY) {
                    BackHandler { vm.selectTab(BottomTab.TODAY) }
                }

                val navItems = remember(strings) {
                    listOf(
                        NavTabItem(BottomTab.TODAY, strings.navToday, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_today"),
                        NavTabItem(BottomTab.EXPENSES, strings.navExpenses, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_expenses"),
                        NavTabItem(BottomTab.STAFF, strings.navStaff, Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_staff"),
                        NavTabItem(BottomTab.HISTORY, strings.navHistory, Icons.Rounded.History, Icons.Outlined.History, "nav_history"),
                        NavTabItem(BottomTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp,
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .statusBarsPadding()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Surface(
                                                color = Color(0xFF095842),
                                                shape = CircleShape,
                                                border = BorderStroke(1.dp, Color(0xFFE5BE67)),
                                                modifier = Modifier.size(36.dp),
                                            ) {
                                                Image(
                                                    painter = painterResource(R.drawable.ic_launcher_foreground_img_1798199646792),
                                                    contentDescription = strings.appName,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(CircleShape),
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = strings.appName,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (prefs.userName.isNotBlank()) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    ) {
                                                        DeviceAvatar(
                                                            deviceId = currentDevice?.deviceId ?: currentDeviceId,
                                                            displayName = currentDevice?.userName?.ifBlank { prefs.userName } ?: prefs.userName,
                                                            photoBase64 = currentDevice?.photoBase64,
                                                            updatedAt = currentDevice?.updatedAt ?: 0L,
                                                            size = 18.dp,
                                                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                                            borderWidth = 0.8.dp,
                                                            modifier = Modifier.size(18.dp),
                                                        )
                                                        Text(
                                                            text = prefs.userName,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            SyncStatusBadge(
                                                status = syncStatus,
                                                strings = strings,
                                                onClick = {
                                                    if (prefs.isCloudConfigured) {
                                                        vm.triggerCloudSync(silent = false)
                                                    } else {
                                                        vm.selectTab(BottomTab.SETTINGS)
                                                    }
                                                },
                                            )
                                            LanguageToggleChip(
                                                label = strings.toggleLangLabel,
                                                onToggle = vm::toggleLanguage,
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                ) {
                                    Column {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            windowInsets = WindowInsets.navigationBars,
                                            tonalElevation = 0.dp,
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = selectedTab == item.tab
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { vm.selectTab(item.tab) },
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                            contentDescription = item.label,
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = item.label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                    ),
                                                    modifier = Modifier.testTag(item.testTag),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxHeight(),
                                ) {
                                    Spacer(Modifier.size(12.dp))
                                    navItems.forEach { item ->
                                        val selected = selectedTab == item.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { vm.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label,
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                )
                                            },
                                            modifier = Modifier.testTag(item.testTag),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .widthIn(max = 720.dp)
                                        .fillMaxWidth(),
                                ) {
                                    when (selectedTab) {
                                        BottomTab.TODAY -> TodayScreen(
                                            summary = todaySummary,
                                            isViewingToday = isViewingToday,
                                            parties = allParties,
                                            devicesById = devicesById,
                                            isUploadingPhoto = isUploadingPhoto,
                                            strings = strings,
                                            isBengali = isBengali,
                                            onShiftDate = vm::shiftSelectedDate,
                                            onSelectDate = vm::selectDate,
                                            onJumpToToday = vm::jumpToToday,
                                            onAddSale = { txType, amt, note, dateIso, itemsJson ->
                                                vm.addSaleEntry(txType, amt, note, dateIso, itemsJson)
                                            },
                                            onAddExpense = { amt, note, dateIso -> vm.addGeneralExpense(amt, note, dateIso) },
                                            onUpdateEntry = { existing, newDate, newAmount, newNote, newType, newItemsJson ->
                                                vm.updateTransaction(existing, newDate, newAmount, newNote, newType, newItemsJson)
                                            },
                                            onAddParty = vm::addParty,
                                            onDeleteParty = vm::deleteParty,
                                            onSetSabekCash = vm::setSabekCash,
                                            onGetPreviousDayClosing = vm::getPreviousDayClosingBalance,
                                            onDeleteEntry = vm::deleteTransaction,
                                            onTakePhoto = launchCameraForDate,
                                            onPickGallery = launchGalleryForDate,
                                            onViewPhoto = { viewingPhoto = it },
                                        )

                                        BottomTab.EXPENSES -> ExpensesScreen(
                                            selectedDate = todaySummary.date,
                                            todayTransactions = todaySummary.transactions,
                                            todayStaffPayouts = todayStaffPayouts,
                                            staffList = allStaff,
                                            staffMonthlyBalances = staffBalances,
                                            parties = allParties,
                                            devicesById = devicesById,
                                            strings = strings,
                                            isBengali = isBengali,
                                            onAddGeneralExpense = { amt, note, dateIso -> vm.addGeneralExpense(amt, note, dateIso) },
                                            onUpdateEntry = { existing, newDate, newAmount, newNote ->
                                                vm.updateTransaction(existing, newDate, newAmount, newNote)
                                            },
                                            onAddParty = vm::addParty,
                                            onDeleteParty = vm::deleteParty,
                                            onAddStaffPayout = { staff, isBeton, amt, note ->
                                                vm.addStaffPayout(staff, isBeton, amt, note)
                                            },
                                            onDeleteEntry = vm::deleteTransaction,
                                            onNavigateToStaffTab = { vm.selectTab(BottomTab.STAFF) },
                                        )

                                        BottomTab.STAFF -> StaffScreen(
                                            monthIso = staffMonth,
                                            summaries = staffSummaries,
                                            devicesById = devicesById,
                                            strings = strings,
                                            isBengali = isBengali,
                                            onShiftMonth = vm::shiftStaffMonth,
                                            onSaveStaff = vm::saveStaff,
                                            onDeleteStaff = vm::deleteStaff,
                                            onQuickPayout = { staff, isBeton, amt, note ->
                                                vm.addStaffPayout(staff, isBeton, amt, note)
                                            },
                                            onDeleteTransaction = vm::deleteTransaction,
                                        )

                                        BottomTab.HISTORY -> HistoryScreen(
                                            monthlySummary = historySummary,
                                            allTransactions = allTransactions,
                                            parties = allParties,
                                            devicesById = devicesById,
                                            strings = strings,
                                            isBengali = isBengali,
                                            onShiftMonth = vm::shiftHistoryMonth,
                                            onSetMonth = vm::setHistoryMonth,
                                            onLookupDate = vm::getDailySummaryForDate,
                                            onUpdateEntry = { existing, newDate, newAmount, newNote, newType, newItemsJson ->
                                                vm.updateTransaction(existing, newDate, newAmount, newNote, newType, newItemsJson)
                                            },
                                            onDeleteEntry = vm::deleteTransaction,
                                            onAddParty = vm::addParty,
                                            onDeleteParty = vm::deleteParty,
                                            onSetSabekCash = vm::setSabekCash,
                                            onGetPreviousDayClosing = vm::getPreviousDayClosingBalance,
                                            onViewPhoto = { viewingPhoto = it },
                                            onTakePhotoForDate = launchCameraForDate,
                                            onPickGalleryForDate = launchGalleryForDate,
                                        )

                                        BottomTab.SETTINGS -> SettingsScreen(
                                            prefs = prefs,
                                            allDevices = allDevices,
                                            currentDeviceId = currentDeviceId,
                                            syncStatus = syncStatus,
                                            lastSyncError = lastSyncError,
                                            strings = strings,
                                            isBengali = isBengali,
                                            onUpdateName = vm::updateUserName,
                                            onUpdateDeviceProfile = vm::updateDeviceProfile,
                                            onPickDevicePhotoGallery = launchProfileGalleryForDevice,
                                            onTakeDevicePhotoCamera = launchProfileCameraForDevice,
                                            onDeleteDevice = vm::deleteDevice,
                                            onSelectLanguage = vm::setLanguage,
                                            onChangePassword = vm::changePassword,
                                            onConnectFirebase = vm::connectFirebaseConfig,
                                            onSyncNow = { vm.triggerCloudSync(silent = false) },
                                            onDisconnectFirebase = vm::disconnectFirebase,
                                            onSaveCloudinary = vm::saveCloudinarySettings,
                                            onExportBackup = {
                                                vm.exportBackup { file ->
                                                    val uri = ImageCompressor.createShareUriForFile(context, file)
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "application/json"
                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(
                                                        Intent.createChooser(shareIntent, strings.exportBackupButton)
                                                    )
                                                }
                                            },
                                            onImportBackup = {
                                                importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                            },
                                            onLockApp = vm::lockApp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        viewingPhoto?.let { photo ->
            PhotoLightboxDialog(
                photo = photo,
                strings = strings,
                isBengali = isBengali,
                onDismiss = { viewingPhoto = null },
                onDelete = { vm.deleteKhataPhoto(photo.syncId) },
            )
        }
    }
}
