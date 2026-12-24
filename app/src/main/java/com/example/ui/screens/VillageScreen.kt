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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AppSettings
import com.example.data.lore.ElfMission
import com.example.data.lore.ElfWord
import com.example.data.lore.LumiUniverseData
import com.example.data.lore.VillageEntry
import com.example.ui.components.BrandAssetImage
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.HollyEmerald
import com.example.ui.theme.HollyEmeraldSoft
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

@Composable
fun VillageScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onToggleMission: (String) -> Unit,
    onToggleElfWord: (String) -> Unit,
    onSpeakWord: (String) -> Unit,
    onAskLumiAbout: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf("Tous") }
    var expandedEntryId by remember { mutableStateOf<String?>(null) }

    val tabs = listOf("Missions", "Encyclopédie", "Flink-Lutin")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // En-tête
            Surface(color = PineSurface.copy(alpha = 0.96f)) {
                Column {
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
                            text = "Village de Noël",
                            style = MaterialTheme.typography.headlineMedium,
                            color = FrostCream
                        )
                    }

                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = LanternGoldLight,
                        indicator = {
                            TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(selectedTab),
                                color = LanternGold,
                                width = 64.dp
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                modifier = Modifier.testTag("village_tab_$index"),
                                text = {
                                    Text(
                                        text = title,
                                        color = if (selectedTab == index) LanternGoldLight else SnowMist,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Bannière illustrée de l'atelier
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, PineBorder, RoundedCornerShape(22.dp))
                    ) {
                        BrandAssetImage(
                            modelRes = R.drawable.img_atelier_banner,
                            contentDescription = stringResource(R.string.cd_atelier_banner),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, MidnightPine.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Carnet des missions de LUMI"
                                    1 -> "Encyclopédie du village"
                                    else -> "Dictionnaire Flink-Lutin"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = FrostCream
                            )
                            Text(
                                text = when (selectedTab) {
                                    0 -> "${settings.completedMissionIds.size} sur ${LumiUniverseData.missions.size} accomplies ce soir"
                                    1 -> "Lieux secrets, collègues et traditions"
                                    else -> "${settings.learnedElfWords.size} sur ${LumiUniverseData.elfDictionary.size} mots maîtrisés"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LanternGoldLight
                            )
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item {
                            val progress = settings.completedMissionIds.size.toFloat() /
                                LumiUniverseData.missions.size.coerceAtLeast(1)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = LanternGold,
                                trackColor = PineSurfaceHigh
                            )
                        }
                        items(LumiUniverseData.missions, key = { it.id }) { mission ->
                            MissionCard(
                                mission = mission,
                                completed = settings.completedMissionIds.contains(mission.id),
                                onToggle = { onToggleMission(mission.id) },
                                onAsk = {
                                    onAskLumiAbout("Parle-moi de ta mission « ${mission.title} » !")
                                }
                            )
                        }
                    }

                    1 -> {
                        item {
                            val categories = listOf("Tous", "Lieux", "Collègues", "Magie", "Traditions")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { cat ->
                                    val selected = selectedCategory == cat
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = LanternGold,
                                            selectedLabelColor = MidnightPine,
                                            containerColor = PineSurfaceElevated,
                                            labelColor = FrostCream
                                        )
                                    )
                                }
                            }
                        }
                        val filtered = LumiUniverseData.villageEncyclopedia.filter {
                            selectedCategory == "Tous" || it.category == selectedCategory
                        }
                        items(filtered, key = { it.id }) { entry ->
                            EncyclopediaCard(
                                entry = entry,
                                expanded = expandedEntryId == entry.id,
                                onToggleExpand = {
                                    expandedEntryId = if (expandedEntryId == entry.id) null else entry.id
                                },
                                onAsk = {
                                    onAskLumiAbout("Raconte-moi une anecdote sur ${entry.name} !")
                                }
                            )
                        }
                    }

                    else -> {
                        items(LumiUniverseData.elfDictionary, key = { it.id }) { word ->
                            ElfWordCard(
                                word = word,
                                learned = settings.learnedElfWords.contains(word.id),
                                onToggleLearned = { onToggleElfWord(word.id) },
                                onSpeak = { onSpeakWord("${word.elfic}. ${word.french}") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: ElfMission,
    completed: Boolean,
    onToggle: () -> Unit,
    onAsk: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(20.dp),
        color = if (completed) HollyEmeraldSoft.copy(alpha = 0.5f) else PineSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (completed) HollyEmerald.copy(alpha = 0.6f) else PineBorderSoft
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (completed) "Mission accomplie" else "Marquer comme accomplie",
                tint = if (completed) HollyEmerald else LanternGold,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(26.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostCream
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = LanternGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${mission.location} · ${mission.difficulty}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SnowMist
                    )
                }
                Text(
                    text = mission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = FrostCream.copy(alpha = 0.9f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Récompense : ${mission.reward}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LanternGoldLight
                    )
                    Text(
                        text = "En parler →",
                        style = MaterialTheme.typography.labelMedium,
                        color = AuroraTeal,
                        modifier = Modifier
                            .clickable(onClick = onAsk)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EncyclopediaCard(
    entry: VillageEntry,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onAsk: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(20.dp),
        color = PineSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, PineBorderSoft)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = LanternGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostCream
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Réduire" else "Lire le secret",
                    tint = SnowMist
                )
            }
            Text(
                text = entry.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = SnowMist
            )
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PineSurfaceHigh)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = LanternGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Secret de l’atelier",
                            style = MaterialTheme.typography.labelMedium,
                            color = LanternGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = entry.secretNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostCream,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = "Demander à LUMI →",
                        style = MaterialTheme.typography.labelMedium,
                        color = AuroraTeal,
                        modifier = Modifier
                            .clickable(onClick = onAsk)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ElfWordCard(
    word: ElfWord,
    learned: Boolean,
    onToggleLearned: () -> Unit,
    onSpeak: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleLearned),
        shape = RoundedCornerShape(20.dp),
        color = if (learned) HollyEmeraldSoft.copy(alpha = 0.45f) else PineSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (learned) HollyEmerald.copy(alpha = 0.6f) else PineBorderSoft
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (learned) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (learned) "Mot appris" else "Marquer comme appris",
                tint = if (learned) HollyEmerald else LanternGold,
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word.elfic,
                        style = MaterialTheme.typography.titleLarge,
                        color = LanternGoldLight
                    )
                    Text(
                        text = "[${word.pronunciation}]",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = SnowMist
                    )
                }
                Text(
                    text = word.french,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FrostCream,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "« ${word.exampleElfic} » → ${word.exampleFrench}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SnowMist,
                    fontStyle = FontStyle.Italic
                )
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PineSurfaceHigh)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Écouter la prononciation",
                    tint = LanternGoldLight
                )
            }
        }
    }
}
