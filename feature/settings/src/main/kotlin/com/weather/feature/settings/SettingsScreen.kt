package com.weather.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weather.core.designsystem.theme.AppTheme
import com.weather.core.domain.model.ThemeMode

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val apiKey by viewModel.apiKey.collectAsStateWithLifecycle()
    SettingsContent(
        themeMode = themeMode,
        onThemeModeSelected = viewModel::onThemeModeSelected,
        apiKey = apiKey,
        onApiKeySaved = viewModel::onApiKeySaved,
        onApiKeyReset = viewModel::onApiKeyReset,
        modifier = modifier,
    )
}

@Composable
internal fun SettingsContent(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    apiKey: String,
    onApiKeySaved: (String) -> Unit,
    onApiKeyReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_theme_section),
            style = MaterialTheme.typography.titleMedium,
        )
        ThemeMode.entries.forEach { mode ->
            ThemeModeRow(
                mode = mode,
                selected = mode == themeMode,
                onClick = { onThemeModeSelected(mode) },
            )
        }

        Text(
            text = stringResource(R.string.settings_api_key_section),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
        ApiKeyField(
            apiKey = apiKey,
            onApiKeySaved = onApiKeySaved,
            onApiKeyReset = onApiKeyReset,
        )
    }
}

@Composable
private fun ApiKeyField(
    apiKey: String,
    onApiKeySaved: (String) -> Unit,
    onApiKeyReset: () -> Unit,
) {
    var draft by rememberSaveable(apiKey) { mutableStateOf(apiKey) }

    OutlinedTextField(
        value = draft,
        onValueChange = { draft = it },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(stringResource(R.string.settings_api_key_label)) },
        placeholder = { Text(stringResource(R.string.settings_api_key_hint)) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
        ),
    )
    Row(
        modifier = Modifier.padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = { onApiKeySaved(draft) },
            enabled = draft.trim() != apiKey,
        ) {
            Text(stringResource(R.string.settings_api_key_save))
        }
        TextButton(
            onClick = onApiKeyReset,
            enabled = apiKey.isNotEmpty(),
        ) {
            Text(stringResource(R.string.settings_api_key_reset))
        }
    }
}

@Composable
private fun ThemeModeRow(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = stringResource(mode.labelRes()),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@Preview
@Composable
private fun SettingsContentPreview() {
    AppTheme {
        SettingsContent(
            themeMode = ThemeMode.SYSTEM,
            onThemeModeSelected = {},
            apiKey = "",
            onApiKeySaved = {},
            onApiKeyReset = {},
        )
    }
}
