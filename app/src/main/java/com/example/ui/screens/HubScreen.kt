package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CricketCatalog
import com.example.data.Localization
import com.example.model.AppLanguage
import com.example.model.CareerProfile
import com.example.model.CompetitionCategory
import com.example.model.TournamentSave
import com.example.model.TrophyRecord
import com.example.ui.UiState
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.HawkeyeCyan
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WillowGold

@Composable
fun HubScreen(
    language: AppLanguage,
    careersState: UiState<List<CareerProfile>>,
    tournamentsState: UiState<List<TournamentSave>>,
    trophiesState: UiState<List<TrophyRecord>>,
    onQuickPlayClick: () -> Unit,
    onLeaguesClick: (CompetitionCategory?) -> Unit,
    onCareerClick: () -> Unit,
    onNetsClick: () -> Unit,
    onTrophiesClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val strings = Localization.strings(language)
    val activeCareer = (careersState as? UiState.Success)?.data?.firstOrNull()
    val activeTournaments = (tournamentsState as? UiState.Success)?.data?.filter { it.status == "ACTIVE" }.orEmpty()
    val trophyCount = (trophiesState as? UiState.Success)?.data?.sumOf { it.winCount.toInt() } ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StadiumNightBg),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero_1797322732315),
                    contentDescription = "Stadium Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    StadiumNightBg.copy(alpha = 0.25f),
                                    StadiumNightBg.copy(alpha = 0.72f),
                                    StadiumNightBg,
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = StadiumNightBg.copy(alpha = 0.75f),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = strings.appTitle.uppercase(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = WillowGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("hub_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = strings.settings,
                            tint = Color.White,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = if (language == AppLanguage.HI) "विश्व क्रिकेट का असली अखाड़ा" else "GLOBAL CRICKET BROADCAST",
                        style = MaterialTheme.typography.labelLarge,
                        color = OutfieldEmerald,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.HI) "वर्ल्ड कप, टेस्ट ट्रॉफी, आईपीएल और सऊदी ड्यून्स लीग" else "World Cups, Test Mace, IPL, Saudi Dunes & Global T20",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }
            }
        }

        // Primary Quick Play CTA
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable(onClick = onQuickPlayClick)
                    .testTag("hub_quick_play_card"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            color = OutfieldEmerald.copy(alpha = 0.16f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.SportsCricket,
                                    contentDescription = strings.quickPlay,
                                    tint = OutfieldEmerald,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = strings.quickPlay,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = strings.quickPlayDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = OutfieldEmerald,
                    )
                }
            }
        }

        // Mode Grid
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HubModeTile(
                    title = strings.careerMode,
                    subtitle = if (activeCareer != null) "${activeCareer.playerName} • S${activeCareer.seasonYear}" else strings.createCricketer,
                    icon = Icons.Filled.Person,
                    accent = WillowGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_career_tile"),
                    onClick = onCareerClick,
                )
                HubModeTile(
                    title = strings.trainingNets,
                    subtitle = if (language == AppLanguage.HI) "बैटिंग व बॉलिंग अभ्यास" else "Timing & Accuracy XP",
                    icon = Icons.Filled.FitnessCenter,
                    accent = HawkeyeCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_nets_tile"),
                    onClick = onNetsClick,
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HubModeTile(
                    title = strings.navLeagues,
                    subtitle = if (activeTournaments.isNotEmpty()) "${activeTournaments.size} ${strings.activeCampaigns}" else "25 Cups & Leagues",
                    icon = Icons.Filled.Public,
                    accent = OutfieldEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_leagues_tile"),
                    onClick = { onLeaguesClick(null) },
                )
                HubModeTile(
                    title = strings.trophyCabinet,
                    subtitle = "$trophyCount ${if (language == AppLanguage.HI) "ट्रॉफी जीती" else "Trophies Won"}",
                    icon = Icons.Filled.EmojiEvents,
                    accent = WillowGold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_trophies_tile"),
                    onClick = onTrophiesClick,
                )
            }
        }

        // Featured Competitions Strip
        item {
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (language == AppLanguage.HI) "प्रमुख ट्रॉफियां और प्रीमियर लीग" else "FEATURED TROPHIES & PREMIER LEAGUES",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(CricketCatalog.competitions.take(8), key = { it.id }) { comp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onLeaguesClick(comp.category) },
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Badge(containerColor = WillowGold.copy(alpha = 0.2f), contentColor = WillowGold) {
                                    Text(comp.format.name, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Text(comp.country, style = MaterialTheme.typography.labelSmall, color = HawkeyeCyan)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (language == AppLanguage.HI) comp.titleHi else comp.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.HI) comp.subtitleHi else comp.subtitleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // World Stadiums Showcase Strip
        item {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.worldStadiums.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onQuickPlayClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(strings.startMatch, style = MaterialTheme.typography.labelSmall)
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(CricketCatalog.stadiums, key = { it.id }) { stadium ->
                    Surface(
                        color = BroadcastSlateElevated,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .width(190.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClick = onQuickPlayClick),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Stadium,
                                    contentDescription = stadium.name,
                                    tint = OutfieldEmerald,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stadium.country,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OutfieldEmerald,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stadium.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${stadium.city} • ${stadium.boundaryMeters}m",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (language == AppLanguage.HI) stadium.pitchType.labelHi else stadium.pitchType.labelEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = WillowGold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubModeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                color = accent.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
