package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ShopPrefsState
import com.example.data.SyncStatus
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.ui.components.SyncStatusBadge
import com.example.util.FormatUtils

@Composable
fun SettingsScreen(
    prefs: ShopPrefsState,
    syncStatus: SyncStatus,
    lastSyncError: String?,
    strings: AppStrings,
    isBengali: Boolean,
    onUpdateName: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onChangePassword: (current: String, next: String, confirm: String) -> String?,
    onConnectFirebase: (String) -> Boolean,
    onSyncNow: () -> Unit,
    onDisconnectFirebase: () -> Unit,
    onSaveCloudinary: (cloudName: String, preset: String) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onLockApp: () -> Unit,
) {
    var nameInput by remember(prefs.userName) { mutableStateOf(prefs.userName) }
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf<String?>(null) }

    var firebaseInput by remember(prefs.firebaseConfigJson) { mutableStateOf(prefs.firebaseConfigJson) }
    var cloudinaryName by remember(prefs.cloudinaryCloudName) { mutableStateOf(prefs.cloudinaryCloudName) }
    var cloudinaryPreset by remember(prefs.cloudinaryUploadPreset) { mutableStateOf(prefs.cloudinaryUploadPreset) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = strings.settingsTabTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // 1. Your Name
        item {
            SettingsCard(title = strings.profileSectionTitle, icon = Icons.Rounded.Person) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(strings.yourNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
                )
                Button(
                    onClick = { onUpdateName(nameInput) },
                    enabled = nameInput.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_name_button"),
                ) {
                    Text(strings.saveNameButton)
                }
            }
        }

        // 2. Language Switcher
        item {
            SettingsCard(title = strings.languageSectionTitle, icon = Icons.Rounded.Language) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = prefs.language == AppLanguage.BN,
                        onClick = { onSelectLanguage(AppLanguage.BN) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("settings_lang_bn"),
                    ) {
                        Text("বাংলা")
                    }
                    SegmentedButton(
                        selected = prefs.language == AppLanguage.EN,
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("settings_lang_en"),
                    ) {
                        Text("English")
                    }
                }
            }
        }

        // 3. Cloud Sync (Firebase Web Config JSON)
        item {
            SettingsCard(
                title = strings.cloudSyncTitle,
                icon = Icons.Rounded.Cloud,
                headerTrailing = {
                    SyncStatusBadge(status = syncStatus, strings = strings)
                },
            ) {
                Text(
                    text = strings.cloudSyncSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (prefs.isCloudConfigured) {
                    val lastSyncText = if (prefs.lastSyncTimestamp > 0L) {
                        "${FormatUtils.formatDisplayDate(FormatUtils.dateIsoFromMillis(prefs.lastSyncTimestamp), isBengali)} • ${FormatUtils.formatTime(prefs.lastSyncTimestamp, isBengali)}"
                    } else {
                        strings.neverSynced
                    }
                    Text(
                        text = "${strings.lastSyncedPrefix} $lastSyncText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (syncStatus == SyncStatus.OFFLINE_SAVED && !lastSyncError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().testTag("settings_sync_error_box"),
                    ) {
                        Text(
                            text = lastSyncError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = firebaseInput,
                    onValueChange = { firebaseInput = it },
                    label = { Text(strings.firebaseConfigLabel) },
                    placeholder = { Text(strings.firebaseConfigHint) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("settings_firebase_config_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { onConnectFirebase(firebaseInput) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_connect_cloud_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(strings.connectCloudButton, maxLines = 1)
                    }
                    if (prefs.isCloudConfigured) {
                        OutlinedButton(
                            onClick = onSyncNow,
                            modifier = Modifier.height(48.dp).testTag("settings_sync_now_button"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = strings.syncNowButton, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (prefs.isCloudConfigured) {
                    OutlinedButton(
                        onClick = {
                            firebaseInput = ""
                            onDisconnectFirebase()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_disconnect_cloud_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.disconnectCloudButton)
                    }
                }
            }
        }

        // 4. Optional Cloudinary Photo Upload
        item {
            SettingsCard(title = strings.cloudinarySectionTitle, icon = Icons.Rounded.PhotoCamera) {
                Text(
                    text = strings.cloudinaryHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = cloudinaryName,
                    onValueChange = { cloudinaryName = it },
                    label = { Text(strings.cloudinaryCloudNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = cloudinaryPreset,
                    onValueChange = { cloudinaryPreset = it },
                    label = { Text(strings.cloudinaryPresetLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = { onSaveCloudinary(cloudinaryName, cloudinaryPreset) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(strings.saveCloudinaryButton)
                }
            }
        }

        // 5. Change Shop Password
        item {
            SettingsCard(title = strings.securitySectionTitle, icon = Icons.Rounded.Security) {
                OutlinedTextField(
                    value = currentPass,
                    onValueChange = { currentPass = it; passError = null },
                    label = { Text(strings.currentPasswordLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_current_password_input"),
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it; passError = null },
                    label = { Text(strings.newPasswordLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_new_password_input"),
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it; passError = null },
                    label = { Text(strings.confirmNewPasswordLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = passError != null,
                    supportingText = passError?.let { m -> { Text(m) } },
                    modifier = Modifier.fillMaxWidth().testTag("settings_confirm_password_input"),
                )
                Button(
                    onClick = {
                        val err = onChangePassword(currentPass, newPass, confirmPass)
                        passError = err
                        if (err == null) {
                            currentPass = ""
                            newPass = ""
                            confirmPass = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_change_password_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(strings.changePasswordButton)
                }
            }
        }

        // 6. Export / Import Backup (JSON)
        item {
            SettingsCard(title = strings.backupSectionTitle, icon = Icons.Rounded.Backup) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_export_backup_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.exportBackupButton, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("settings_import_backup_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.importBackupButton, maxLines = 1)
                    }
                }
            }
        }

        // 7. Lock App
        item {
            Button(
                onClick = onLockApp,
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("settings_lock_app_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.lockAppButton, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                headerTrailing?.invoke()
            }
            content()
        }
    }
}
