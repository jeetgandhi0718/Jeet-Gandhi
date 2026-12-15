package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.Localization
import com.example.firebase.signOut
import com.example.model.AppLanguage
import com.example.model.DifficultyLevel
import com.example.model.TrophyRecord
import com.example.ui.UiState
import com.example.ui.theme.BroadcastSlateElevated
import com.example.ui.theme.OutfieldEmerald
import com.example.ui.theme.StadiumNightBg
import com.example.ui.theme.WicketRed
import com.example.ui.theme.WillowGold

@Composable
fun TrophyCabinetScreen(
    language: AppLanguage,
    trophiesState: UiState<List<TrophyRecord>>,
) {
    val strings = Localization.strings(language)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(StadiumNightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(175.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_trophy_hall_1797322734341),
                    contentDescription = strings.trophyCabinet,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, StadiumNightBg))
                    )
                )
                Text(
                    text = strings.trophyCabinet,
                    style = MaterialTheme.typography.displayMedium,
                    color = WillowGold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                )
            }
        }

        when (trophiesState) {
            is UiState.Loading -> {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = WillowGold)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(trophiesState.message, color = MaterialTheme.colorScheme.error)
                }
            }
            is UiState.Success -> {
                val list = trophiesState.data
                if (list.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = WillowGold, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = strings.noTrophiesYet,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(list, key = { it.id }) { trophy ->
                        Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated), shape = MaterialTheme.shapes.large) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = trophy.title, tint = WillowGold, modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(trophy.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text("${trophy.wonWithTeam} • ${trophy.lastWonYear}", style = MaterialTheme.typography.bodyMedium, color = OutfieldEmerald)
                                    }
                                }
                                Badge(containerColor = WillowGold, contentColor = Color.Black) {
                                    Text("x${trophy.winCount}", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    language: AppLanguage,
    difficulty: DifficultyLevel,
    aiEnabled: Boolean,
    onSaveSettings: (AppLanguage, DifficultyLevel, Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val strings = Localization.strings(language)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    Scaffold(
        containerColor = StadiumNightBg,
        topBar = {
            TopAppBar(
                title = { Text(strings.settings) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToHub)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StadiumNightBg),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { onSaveSettings(lang, difficulty, aiEnabled) },
                                label = { Text(lang.displayName) },
                                modifier = Modifier.testTag("settings_lang_${lang.code.lowercase()}"),
                            )
                        }
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(strings.difficultyLabel, style = MaterialTheme.typography.titleMedium, color = WillowGold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { onSaveSettings(language, diff, aiEnabled) },
                                label = { Text(if (language == AppLanguage.HI) diff.labelHi else diff.labelEn) },
                            )
                        }
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BroadcastSlateElevated)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.aiCommentaryToggle, style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.weight(1f))
                    Switch(
                        checked = aiEnabled,
                        onCheckedChange = { onSaveSettings(language, difficulty, it) },
                    )
                }
            }

            Spacer(Modifier.weight(1f))
            Button(
                onClick = { signOut(credentialManager, scope) },
                colors = ButtonDefaults.buttonColors(containerColor = WicketRed, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut, fontWeight = FontWeight.Bold)
            }
        }
    }
}
