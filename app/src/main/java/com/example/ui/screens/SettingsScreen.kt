package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiEngineMode
import com.example.data.ai.ApiProviderPreset
import com.example.data.ai.AppSettings
import com.example.data.ai.TestConnectionResult
import com.example.ui.components.BrandAssetImage
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryDeep
import com.example.ui.theme.CranberryLight
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.HollyEmeraldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldLight
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineBorder
import com.example.ui.theme.PineBorderSoft
import com.example.ui.theme.PineSurface
import com.example.ui.theme.PineSurfaceElevated
import com.example.ui.theme.PineSurfaceHigh
import com.example.ui.theme.SnowMist
import com.example.ui.theme.StatusOnline
import com.example.voice.FrenchVoiceOption

@Composable
fun SettingsScreen(
    settings: AppSettings,
    availableFrenchVoices: List<FrenchVoiceOption>,
    isTestingConnection: Boolean,
    lastTestResult: TestConnectionResult?,
    conversationCount: Int,
    onBack: () -> Unit,
    onSelectEngineMode: (AiEngineMode) -> Unit,
    onSaveOllama: (url: String, model: String) -> Unit,
    onTestOllama: (url: String, model: String) -> Unit,
    onSaveApi: (provider: ApiProviderPreset, baseUrl: String, model: String, newKey: String?) -> Unit,
    onTestApi: (baseUrl: String, model: String, candidateKey: String) -> Unit,
    onClearApiKey: () -> Unit,
    onSaveVisitorName: (String) -> Unit,
    onSetTtsEnabled: (Boolean) -> Unit,
    onSelectVoice: (String) -> Unit,
    onSetVolume: (Float) -> Unit,
    onTestVoice: () -> Unit,
    onSetSnowEnabled: (Boolean) -> Unit,
    onToggleFullscreen: () -> Unit,
    onClearAllConversations: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var ollamaUrlDraft by remember(settings.ollamaUrl) { mutableStateOf(settings.ollamaUrl) }
    var ollamaModelDraft by remember(settings.ollamaModel) { mutableStateOf(settings.ollamaModel) }
    var showOllamaHelp by remember { mutableStateOf(false) }

    var selectedProvider by remember(settings.apiProvider) { mutableStateOf(settings.apiProvider) }
    var apiBaseUrlDraft by remember(settings.apiBaseUrl) { mutableStateOf(settings.apiBaseUrl) }
    var apiModelDraft by remember(settings.apiModel) { mutableStateOf(settings.apiModel) }
    var apiKeyDraft by remember { mutableStateOf("") }
    var showApiKey by remember { mutableStateOf(false) }

    var visitorNameDraft by remember(settings.visitorName) { mutableStateOf(settings.visitorName) }
    var showVoiceMenu by remember { mutableStateOf(false) }
    var confirmClearHistory by remember { mutableStateOf(false) }

    LaunchedEffect(settings.hasApiKey) {
        if (!settings.hasApiKey) apiKeyDraft = ""
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            containerColor = PineSurfaceElevated,
            title = { Text("Effacer toutes les conversations ?", color = FrostCream) },
            text = {
                Text(
                    "Cette action supprime définitivement vos $conversationCount conversation(s) sauvegardées localement sur cet appareil.",
                    color = SnowMist
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmClearHistory = false
                        onClearAllConversations()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CranberryLight,
                        contentColor = MidnightPine
                    )
                ) {
                    Text("Tout effacer")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) {
                    Text("Annuler", color = LanternGoldLight)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Surface(color = PineSurface.copy(alpha = 0.96f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = FrostWhite
                        )
                    }
                    Text(
                        text = "Paramètres",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FrostCream
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Choix du moteur IA
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.SmartToy,
                        title = "Moteur d’intelligence artificielle",
                        subtitle = "Choisissez librement entre IA locale, API en ligne ou démo."
                    ) {
                        AiEngineMode.entries.forEach { mode ->
                            val selected = settings.engineMode == mode
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectEngineMode(mode) }
                                    .testTag("engine_mode_${mode.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) HollyEmeraldSoft.copy(alpha = 0.5f) else PineSurfaceHigh.copy(alpha = 0.6f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selected) LanternGold else PineBorderSoft
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (selected) LanternGold else SnowMist
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.labelFr,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = FrostCream
                                        )
                                        Text(
                                            text = mode.descriptionFr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SnowMist
                                        )
                                    }
                                }
                            }
                        }

                        if (lastTestResult != null) {
                            ConnectionResultBanner(result = lastTestResult)
                        }
                    }
                }

                // 2. Configuration Ollama (Mode 1)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Computer,
                        title = "IA Locale — Ollama (sans clé API)",
                        subtitle = "Connectez votre PC Windows sur le même réseau Wi-Fi."
                    ) {
                        LutinTextField(
                            value = ollamaUrlDraft,
                            onValueChange = { ollamaUrlDraft = it },
                            label = "Adresse du serveur Ollama",
                            placeholder = "http://192.168.1.25:11434",
                            isMono = true,
                            testTag = "ollama_url_input"
                        )
                        LutinTextField(
                            value = ollamaModelDraft,
                            onValueChange = { ollamaModelDraft = it },
                            label = "Nom du modèle",
                            placeholder = "qwen2.5-coder:3b",
                            isMono = true,
                            testTag = "ollama_model_input"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onTestOllama(ollamaUrlDraft, ollamaModelDraft) },
                                enabled = !isTestingConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ollama_test_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LanternGold.copy(alpha = 0.7f))
                            ) {
                                if (isTestingConnection && settings.engineMode == AiEngineMode.LOCAL_OLLAMA) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = LanternGold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = LanternGoldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tester", color = LanternGoldLight)
                            }
                            Button(
                                onClick = { onSaveOllama(ollamaUrlDraft, ollamaModelDraft) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ollama_save_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LanternGold,
                                    contentColor = InkDark
                                )
                            ) {
                                Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Enregistrer")
                            }
                        }

                        // Guide détaillé Windows + Xiaomi
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showOllamaHelp = !showOllamaHelp },
                            shape = RoundedCornerShape(14.dp),
                            color = PineSurfaceHigh.copy(alpha = 0.65f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Guide : connecter Ollama depuis Xiaomi",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LanternGoldLight
                                    )
                                    Icon(
                                        imageVector = if (showOllamaHelp) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = LanternGoldLight
                                    )
                                }
                                AnimatedVisibility(visible = showOllamaHelp) {
                                    Column(
                                        modifier = Modifier.padding(top = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "1. Installez Ollama sur Windows puis exécutez :\n   ollama pull qwen2.5-coder:3b",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FrostCream
                                        )
                                        Text(
                                            text = "2. Autorisez l’accès réseau local : ajoutez la variable d’environnement Windows OLLAMA_HOST avec la valeur 0.0.0.0, puis redémarrez Ollama.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FrostCream
                                        )
                                        Text(
                                            text = "3. Ouvrez le port TCP 11434 entrant dans le Pare-feu Windows (réseau privé uniquement).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FrostCream
                                        )
                                        Text(
                                            text = "4. Sur le PC, tapez ipconfig pour trouver son IPv4 (ex : 192.168.1.25) et saisissez http://192.168.1.25:11434 ci-dessus. Le téléphone et le PC doivent être sur le même Wi-Fi.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = FrostCream
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Configuration API en ligne (Mode 2)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Cloud,
                        title = "IA en ligne — Clé API (compatible OpenAI)",
                        subtitle = "Clé chiffrée localement via Android Keystore, jamais affichée dans les chats."
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ApiProviderPreset.entries.forEach { preset ->
                                val isSel = selectedProvider == preset
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedProvider = preset
                                        if (preset != ApiProviderPreset.CUSTOM) {
                                            apiBaseUrlDraft = preset.defaultBaseUrl
                                            apiModelDraft = preset.defaultModel
                                        }
                                    },
                                    label = { Text(preset.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LanternGold,
                                        selectedLabelColor = MidnightPine,
                                        containerColor = PineSurfaceHigh,
                                        labelColor = FrostCream
                                    )
                                )
                            }
                        }

                        LutinTextField(
                            value = apiBaseUrlDraft,
                            onValueChange = { apiBaseUrlDraft = it },
                            label = "Adresse du service API",
                            placeholder = "https://api.openai.com/v1",
                            isMono = true,
                            testTag = "api_url_input"
                        )
                        LutinTextField(
                            value = apiModelDraft,
                            onValueChange = { apiModelDraft = it },
                            label = "Nom du modèle",
                            placeholder = "gpt-4o-mini",
                            isMono = true,
                            testTag = "api_model_input"
                        )

                        OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_key_input"),
                            label = {
                                Text(
                                    if (settings.hasApiKey) {
                                        "Nouvelle clé API (clé déjà enregistrée)"
                                    } else {
                                        "Clé API"
                                    },
                                    color = SnowMist
                                )
                            },
                            placeholder = {
                                Text(
                                    if (settings.hasApiKey) "•••••••••••• (inchangée si vide)" else "sk-…",
                                    color = SnowMist.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            visualTransformation = if (showApiKey) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, null, tint = HollyEmerald)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showApiKey = !showApiKey },
                                    modifier = Modifier.testTag("toggle_api_key_visibility")
                                ) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = stringResource(R.string.cd_toggle_key),
                                        tint = LanternGoldLight
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LanternGold,
                                unfocusedBorderColor = PineBorder,
                                focusedContainerColor = PineSurfaceHigh,
                                unfocusedContainerColor = PineSurfaceHigh,
                                focusedTextColor = FrostWhite,
                                unfocusedTextColor = FrostWhite
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onTestApi(apiBaseUrlDraft, apiModelDraft, apiKeyDraft) },
                                enabled = !isTestingConnection,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("api_test_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, LanternGold.copy(alpha = 0.7f))
                            ) {
                                if (isTestingConnection && settings.engineMode == AiEngineMode.ONLINE_API) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = LanternGold
                                    )
                                } else {
                                    Icon(Icons.Rounded.Wifi, null, tint = LanternGoldLight, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tester", color = LanternGoldLight)
                            }
                            Button(
                                onClick = {
                                    onSaveApi(
                                        selectedProvider,
                                        apiBaseUrlDraft,
                                        apiModelDraft,
                                        apiKeyDraft.takeIf { it.isNotBlank() }
                                    )
                                    apiKeyDraft = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("api_save_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LanternGold,
                                    contentColor = InkDark
                                )
                            ) {
                                Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Enregistrer")
                            }
                        }

                        if (settings.hasApiKey) {
                            TextButton(
                                onClick = onClearApiKey,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Supprimer la clé enregistrée", color = CranberryLight)
                            }
                        }
                    }
                }

                // 4. Voix française & audio
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.RecordVoiceOver,
                        title = "Voix française & Audio",
                        subtitle = "Personnalisez la synthèse vocale de LUMI."
                    ) {
                        SettingsToggleRow(
                            title = "LUMI répond à voix haute",
                            subtitle = "Active la lecture automatique des réponses",
                            checked = settings.ttsEnabled,
                            onCheckedChange = onSetTtsEnabled
                        )

                        // Sélecteur de voix française
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val selectedLabel = availableFrenchVoices
                                .firstOrNull { it.name == settings.ttsVoiceName }
                                ?.displayLabel
                                ?: if (availableFrenchVoices.isEmpty()) {
                                    "Voix française système (par défaut)"
                                } else {
                                    "Choisir parmi ${availableFrenchVoices.size} voix françaises"
                                }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showVoiceMenu = true },
                                shape = RoundedCornerShape(14.dp),
                                color = PineSurfaceHigh,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Voix de LUMI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SnowMist
                                        )
                                        Text(
                                            text = selectedLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = FrostCream
                                        )
                                    }
                                    Icon(Icons.Rounded.ExpandMore, null, tint = LanternGoldLight)
                                }
                            }

                            DropdownMenu(
                                expanded = showVoiceMenu,
                                onDismissRequest = { showVoiceMenu = false },
                                modifier = Modifier.background(PineSurfaceElevated)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Voix système par défaut", color = FrostCream) },
                                    onClick = {
                                        onSelectVoice("")
                                        showVoiceMenu = false
                                    }
                                )
                                availableFrenchVoices.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.displayLabel, color = FrostCream) },
                                        onClick = {
                                            onSelectVoice(option.name)
                                            showVoiceMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Volume de la voix",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FrostCream
                                )
                                Text(
                                    text = "${(settings.ttsVolume * 100).toInt()} %",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LanternGoldLight
                                )
                            }
                            Slider(
                                value = settings.ttsVolume,
                                onValueChange = onSetVolume,
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = LanternGold,
                                    activeTrackColor = LanternGold,
                                    inactiveTrackColor = PineSurfaceHigh
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = onTestVoice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_voice_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AuroraTeal.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = AuroraTeal)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tester la voix de LUMI", color = AuroraTeal)
                        }
                    }
                }

                // 5. Identité & mémoire
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Person,
                        title = "Mémoire & Prénom du visiteur",
                        subtitle = "Tout reste stocké localement sur votre téléphone."
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LutinTextField(
                                value = visitorNameDraft,
                                onValueChange = { visitorNameDraft = it },
                                label = "Ton prénom",
                                placeholder = "Ex : Léa, Lucas, Nono…",
                                modifier = Modifier.weight(1f),
                                testTag = "visitor_name_input"
                            )
                            Button(
                                onClick = { onSaveVisitorName(visitorNameDraft) },
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .height(52.dp)
                                    .testTag("save_visitor_name_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HollyEmerald,
                                    contentColor = FrostWhite
                                )
                            ) {
                                Text("OK")
                            }
                        }

                        OutlinedButton(
                            onClick = { confirmClearHistory = true },
                            enabled = conversationCount > 0,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("clear_history_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                CranberryLight.copy(alpha = 0.6f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = CranberryLight
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Effacer l’historique ($conversationCount)",
                                color = CranberryLight
                            )
                        }
                    }
                }

                // 6. Ambiance & affichage
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.AcUnit,
                        title = "Ambiance & Affichage",
                        subtitle = "Optimisé pour les écrans Android et Xiaomi."
                    ) {
                        SettingsToggleRow(
                            title = "Neige animée",
                            subtitle = "Flocons doux en arrière-plan de l’application",
                            checked = settings.snowEnabled,
                            onCheckedChange = onSetSnowEnabled
                        )
                        SettingsToggleRow(
                            title = "Mode plein écran",
                            subtitle = "Masque temporairement les barres système Android",
                            checked = settings.fullscreenEnabled,
                            onCheckedChange = { onToggleFullscreen() },
                            icon = Icons.Rounded.Fullscreen
                        )
                    }
                }

                // 7. À propos
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Info,
                        title = "À propos de Lutin Connect",
                        subtitle = "Version 1.0 · Compagnon de Noël fictif"
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BrandAssetImage(
                                modelRes = R.drawable.img_lutin_crest,
                                contentDescription = stringResource(R.string.cd_lutin_crest),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, LanternGold, CircleShape)
                            )
                            Text(
                                text = "LUMI est un personnage de jeu de rôle magique. Il n’a aucun accès réel à des systèmes privés et ne surveille personne. Aucun abonnement n’est requis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SnowMist
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = PineSurfaceElevated.copy(alpha = 0.94f),
        border = androidx.compose.foundation.BorderStroke(1.dp, PineBorderSoft)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LanternGold.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = LanternGoldLight, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostCream
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SnowMist
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun LutinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    isMono: Boolean = false,
    testTag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        label = { Text(label, color = SnowMist) },
        placeholder = { Text(placeholder, color = SnowMist.copy(alpha = 0.55f)) },
        singleLine = true,
        textStyle = if (isMono) {
            MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily)
        } else {
            MaterialTheme.typography.bodyMedium
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LanternGold,
            unfocusedBorderColor = PineBorder,
            focusedContainerColor = PineSurfaceHigh,
            unfocusedContainerColor = PineSurfaceHigh,
            focusedTextColor = FrostWhite,
            unfocusedTextColor = FrostWhite
        )
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Icon(icon, null, tint = LanternGoldLight, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = FrostCream)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = SnowMist)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = InkDark,
                checkedTrackColor = LanternGold,
                uncheckedThumbColor = SnowMist,
                uncheckedTrackColor = PineSurfaceHigh
            )
        )
    }
}

@Composable
private fun ConnectionResultBanner(result: TestConnectionResult) {
    val accent = if (result.success) StatusOnline else CranberryLight
    val bg = if (result.success) HollyEmeraldSoft.copy(alpha = 0.55f) else CranberryDeep.copy(alpha = 0.7f)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (result.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = result.message,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                if (result.detail.isNotBlank()) {
                    Text(
                        text = result.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostCream
                    )
                }
            }
        }
    }
}
