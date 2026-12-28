package com.northfield.quillindex.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.quillindex.BuildConfig
import com.northfield.quillindex.R
import com.northfield.quillindex.data.local.ThemeMode
import com.northfield.quillindex.ui.QuillUiState

@Composable
fun SettingsPaywallScreen(
    state: QuillUiState,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorToggle: (Boolean) -> Unit,
    onResetSamples: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.titleLarge)
        ProBillingSection(
            debugProChecked = state.billing.debugProPreview,
            onOpenPaywall = onOpenPaywall,
            onRestorePurchases = onRestorePurchases,
            onToggleDebugPro = onToggleDebugPro,
        )
        CloudSyncSection(
            signedInEmail = state.cloudSync.signedInEmail,
            statusMessage = state.cloudSync.statusMessage,
            onGoogleSignIn = onGoogleSignIn,
            onGoogleSignOut = onGoogleSignOut,
            onSyncCloud = onSyncCloud,
        )
        AppearanceSection(
            themeMode = state.preferences.themeMode,
            dynamicColorEnabled = state.preferences.dynamicColorEnabled,
            onThemeModeChange = onThemeModeChange,
            onDynamicColorToggle = onDynamicColorToggle,
            onResetSamples = onResetSamples,
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProBillingSection(
    debugProChecked: Boolean,
    onOpenPaywall: () -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
) {
    SettingsSectionCard(title = stringResource(R.string.settings_pro_section)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenPaywall,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_paywall"),
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                Text(stringResource(R.string.action_open_paywall), modifier = Modifier.padding(start = 6.dp))
            }
            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
        }
        if (BuildConfig.DEBUG) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        stringResource(R.string.settings_debug_pro_label),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        stringResource(R.string.settings_debug_pro_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = debugProChecked,
                    onCheckedChange = onToggleDebugPro,
                    modifier = Modifier.testTag("switch_debug_pro_preview"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncSection(
    signedInEmail: String?,
    statusMessage: String?,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
) {
    val activity = LocalActivity.current
    SettingsSectionCard(title = stringResource(R.string.settings_cloud_section)) {
        Text(
            text = if (signedInEmail.isNullOrBlank()) {
                stringResource(R.string.settings_cloud_signed_out)
            } else {
                stringResource(R.string.settings_cloud_signed_in, signedInEmail)
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (signedInEmail.isNullOrBlank()) {
                OutlinedButton(
                    onClick = { if (activity != null) onGoogleSignIn(activity) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_sign_in"),
                ) {
                    Text(stringResource(R.string.settings_sign_in_google))
                }
            } else {
                OutlinedButton(
                    onClick = onGoogleSignOut,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_sign_out"),
                ) {
                    Text(stringResource(R.string.settings_sign_out))
                }
            }
            Button(
                onClick = onSyncCloud,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_sync_cloud"),
            ) {
                Icon(Icons.Rounded.CloudDone, contentDescription = null)
                Text(stringResource(R.string.settings_sync_now), modifier = Modifier.padding(start = 6.dp))
            }
        }
        if (!statusMessage.isNullOrBlank()) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSection(
    themeMode: ThemeMode,
    dynamicColorEnabled: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorToggle: (Boolean) -> Unit,
    onResetSamples: () -> Unit,
) {
    val context = LocalContext.current
    val privacyUrl = stringResource(R.string.settings_privacy_url)
    SettingsSectionCard(title = stringResource(R.string.settings_appearance_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                label = { Text(stringResource(R.string.settings_theme_system)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("theme_system"),
            )
            FilterChip(
                selected = themeMode == ThemeMode.LIGHT,
                onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                label = { Text(stringResource(R.string.settings_theme_light)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("theme_light"),
            )
            FilterChip(
                selected = themeMode == ThemeMode.DARK,
                onClick = { onThemeModeChange(ThemeMode.DARK) },
                label = { Text(stringResource(R.string.settings_theme_dark)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("theme_dark"),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyMedium)
                Text(
                    stringResource(R.string.settings_dynamic_color_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = dynamicColorEnabled,
                onCheckedChange = onDynamicColorToggle,
                modifier = Modifier.testTag("switch_dynamic_color"),
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onResetSamples,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_reset_samples"),
            ) {
                Text(stringResource(R.string.action_reset_samples))
            }
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(privacyUrl))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                Text(stringResource(R.string.settings_privacy_policy), modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}
