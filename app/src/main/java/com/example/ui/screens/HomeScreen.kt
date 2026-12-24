package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiEngineMode
import com.example.data.ai.AppSettings
import com.example.data.ai.ConnectionStatus
import com.example.data.local.ConversationEntity
import com.example.data.lore.LumiUniverseData
import com.example.ui.components.BrandAssetImage
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.components.FairyLightsGarland
import com.example.ui.components.LumiAnimatedAvatar
import com.example.ui.theme.CranberryLight
import com.example.ui.theme.CranberryVelvet
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.HollyEmeraldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldLight
import com.example.ui.theme.MidnightPine
import com.example.ui.theme.PineBorder
import com.example.ui.theme.PineBorderSoft
import com.example.ui.theme.PineSurfaceElevated
import com.example.ui.theme.PineSurfaceHigh
import com.example.ui.theme.SnowMist
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: AppSettings,
    connectionStatus: ConnectionStatus,
    conversations: List<ConversationEntity>,
    welcomeIndex: Int,
    onCycleWelcome: () -> Unit,
    onTalkClick: () -> Unit,
    onWriteClick: () -> Unit,
    onQuickPrompt: (String) -> Unit,
    onOpenConversation: (Long) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onOpenVillage: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val welcomeMessages = remember(settings.visitorName) {
        LumiUniverseData.getWelcomeMessages(settings.visitorName)
    }
    val currentWelcome = welcomeMessages[welcomeIndex % welcomeMessages.size]
    val dateFormat = remember { SimpleDateFormat("dd MMM · HH:mm", Locale.FRENCH) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // En-tête héroïque : village enneigé + emblème Lutin Connect
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10.5f)
                        .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                ) {
                    BrandAssetImage(
                        modelRes = R.drawable.img_village_hero,
                        contentDescription = stringResource(R.string.cd_village_hero),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MidnightPine.copy(alpha = 0.55f),
                                        Color.Transparent,
                                        MidnightPine.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )

                    FairyLightsGarland(modifier = Modifier.align(Alignment.TopCenter))

                    // Barre supérieure : statut + plein écran + réglages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConnectionStatusPill(
                            status = connectionStatus,
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleFullscreen,
                                modifier = Modifier.testTag("home_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (settings.fullscreenEnabled) {
                                        Icons.Rounded.FullscreenExit
                                    } else {
                                        Icons.Rounded.Fullscreen
                                    },
                                    contentDescription = stringResource(R.string.cd_fullscreen),
                                    tint = FrostWhite
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.cd_settings),
                                    tint = LanternGoldLight
                                )
                            }
                        }
                    }

                    // Logo original Lutin Connect
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BrandAssetImage(
                            modelRes = R.drawable.img_lutin_crest,
                            contentDescription = stringResource(R.string.cd_lutin_crest),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, LanternGold.copy(alpha = 0.85f), CircleShape)
                        )
                        Column {
                            Text(
                                text = "Lutin Connect",
                                style = MaterialTheme.typography.displayMedium,
                                color = FrostCream
                            )
                            Text(
                                text = "Atelier des Horloges à Rêves",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LanternGoldLight
                            )
                        }
                    }
                }
            }

            // Carte principale de LUMI avec avatar animé et message variable
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = PineSurfaceElevated.copy(alpha = 0.94f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PineBorder.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LumiAnimatedAvatar(size = 112.dp)

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "LUMI",
                                style = MaterialTheme.typography.headlineLarge,
                                color = LanternGoldLight
                            )
                            if (settings.visitorName.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = HollyEmeraldSoft,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        HollyEmerald.copy(alpha = 0.6f)
                                    )
                                ) {
                                    Text(
                                        text = "Ami de ${settings.visitorName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FrostWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        AnimatedContent(
                            targetState = currentWelcome,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "welcome_quote"
                        ) { quote ->
                            Text(
                                text = "« $quote »",
                                style = MaterialTheme.typography.bodyLarge,
                                color = FrostCream,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }

                        TextButton(
                            onClick = onCycleWelcome,
                            modifier = Modifier.testTag("cycle_welcome_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Autre mot de bienvenue",
                                style = MaterialTheme.typography.labelMedium,
                                color = LanternGold
                            )
                        }

                        if (settings.engineMode == AiEngineMode.DEMO) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .clickable(onClick = onOpenSettings),
                                shape = RoundedCornerShape(14.dp),
                                color = LanternGold.copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    LanternGold.copy(alpha = 0.4f)
                                )
                            ) {
                                Text(
                                    text = "Mode démonstration actif : réponses préprogrammées. Connecte Ollama ou une clé API dans Réglages pour discuter avec une vraie IA.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LanternGoldLight,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        // Boutons principaux demandés : Parler à LUMI / Écrire à LUMI
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onTalkClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("home_talk_button"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LanternGold,
                                    contentColor = InkDark
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Parler à LUMI",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = onWriteClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("home_write_button"),
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    LanternGold.copy(alpha = 0.75f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PineSurfaceHigh.copy(alpha = 0.55f),
                                    contentColor = FrostCream
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubble,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = LanternGoldLight
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Écrire à LUMI",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Boutons rapides demandés : Raconte-moi une histoire / Que se passe-t-il au village ?
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Envies du soir",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickMagicCard(
                            icon = Icons.Rounded.MenuBook,
                            title = "Raconte-moi une histoire",
                            subtitle = "Contes & anecdotes d’atelier",
                            accentColor = LanternGold,
                            onClick = { onQuickPrompt("Raconte-moi une histoire magique du village de Noël !") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_story_card")
                        )
                        QuickMagicCard(
                            icon = Icons.Rounded.WbTwilight,
                            title = "Que se passe-t-il au village ?",
                            subtitle = "Dernières nouvelles des lutins",
                            accentColor = HollyEmerald,
                            onClick = { onQuickPrompt("Que se passe-t-il au village en ce moment ?") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_village_card")
                        )
                    }

                    // Carte d'exploration vers Missions / Encyclopédie / Dictionnaire
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenVillage)
                            .testTag("open_village_hub_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = PineSurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PineBorderSoft)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CranberryVelvet.copy(alpha = 0.25f))
                                    .border(1.dp, CranberryLight.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = CranberryLight
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Carnet du Village & Flink-Lutin",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FrostCream
                                )
                                Text(
                                    text = "${settings.completedMissionIds.size}/${LumiUniverseData.missions.size} missions · ${settings.learnedElfWords.size}/${LumiUniverseData.elfDictionary.size} mots lutins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SnowMist
                                )
                            }
                            Text(
                                text = "Ouvrir",
                                style = MaterialTheme.typography.labelLarge,
                                color = LanternGold
                            )
                        }
                    }
                }
            }

            // Historique des discussions sauvegardées localement
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = LanternGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Historique de discussion",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                }
            }

            if (conversations.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = PineSurfaceElevated.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PineBorderSoft)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = LanternGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Aucune conversation enregistrée",
                                style = MaterialTheme.typography.titleSmall,
                                color = FrostCream
                            )
                            Text(
                                text = "Tes échanges avec LUMI seront sauvegardés automatiquement sur ton téléphone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SnowMist,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(conversations.take(6), key = { it.id }) { conv ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenConversation(conv.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = PineSurfaceElevated.copy(alpha = 0.9f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PineBorderSoft)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conv.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrostCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dateFormat.format(Date(conv.updatedAt)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SnowMist
                                )
                            }
                            IconButton(
                                onClick = { onDeleteConversation(conv.id) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_chat),
                                    tint = SnowMist
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMagicCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = PineSurfaceElevated.copy(alpha = 0.92f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = FrostCream,
                maxLines = 2
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SnowMist,
                maxLines = 2
            )
        }
    }
}
