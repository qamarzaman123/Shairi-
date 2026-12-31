package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Shayari
import com.example.data.ThemeMode
import com.example.ui.ShayariUiState
import com.example.ui.components.MughalCardBackdrop
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.FinaleGoldEnd
import com.example.ui.theme.FinaleGoldStart
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.UrduUiFontFamily
import kotlin.math.roundToInt

@Composable
fun FinaleAndSettingsScreen(
    state: ShayariUiState.Success,
    onOpenReader: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCopyShayari: (Shayari) -> Unit,
    onShareShayari: (Shayari) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onOpenJumpDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finale = state.finaleShayari
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // Grand #2000 Qamar Zaman Tribute Card
                if (finale != null) {
                    val isFav = state.favoriteIds.contains(finale.id)
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
                        tonalElevation = 8.dp,
                        shadowElevation = 6.dp,
                        border = BorderStroke(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(FinaleGoldStart, FinaleGoldEnd, FinaleGoldStart))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qamar_zaman_finale_card")
                    ) {
                        Box {
                            MughalCardBackdrop(
                                accentColor = FinaleGoldStart,
                                isFinale = true,
                                modifier = Modifier.matchParentSize()
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = FinaleGoldStart.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NightsStay,
                                            contentDescription = null,
                                            tint = FinaleGoldStart,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "آخری شاعری • #${finale.id} / ${state.allShayari.size}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = UrduUiFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = FinaleGoldStart
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                Text(
                                    text = finale.text,
                                    style = TextStyle(
                                        fontFamily = UrduNastaliqFontFamily,
                                        fontSize = (24f * state.fontScale).sp,
                                        lineHeight = (48f * state.fontScale).sp,
                                        textDirection = TextDirection.Rtl,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = FinaleGoldStart,
                                    shadowElevation = 2.dp
                                ) {
                                    Text(
                                        text = "شاعر: ${finale.poet}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = UrduUiFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color(0xFF1A1404),
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                                HorizontalDivider(color = FinaleGoldStart.copy(alpha = 0.35f))
                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = { onOpenReader(finale.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FinaleGoldStart,
                                            contentColor = Color(0xFF1A1404)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("finale_open_reader_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "ریڈر میں کھولیں",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = UrduUiFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onToggleFavorite(finale.id) },
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("finale_favorite_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = "پسندیدہ",
                                            tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onCopyShayari(finale) },
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("finale_copy_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "کاپی کریں"
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onShareShayari(finale) },
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("finale_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "شیئر کریں"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Diwan Statistics Summary
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatTile(
                        title = "کل اشعار",
                        value = "${state.allShayari.size}",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "پسندیدہ",
                        value = "${state.favoriteIds.size}",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "آخری پڑھا",
                        value = "#${state.lastReadId}",
                        onClick = onOpenJumpDialog,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Reading Comfort & Appearance Settings
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "مطالعہ کی ترتیبات",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = UrduUiFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        // Theme Mode Picker
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "رنگ و انداز (تھیم)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrduUiFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            val modes = listOf(
                                ThemeMode.SYSTEM to Pair("خودکار", Icons.Filled.SettingsBrightness),
                                ThemeMode.DARK to Pair("شبِ غزل", Icons.Filled.DarkMode),
                                ThemeMode.LIGHT to Pair("ورقِ ادب", Icons.Filled.LightMode)
                            )

                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                modes.forEachIndexed { index, (mode, labelAndIcon) ->
                                    SegmentedButton(
                                        selected = state.themeMode == mode,
                                        onClick = { onThemeModeChange(mode) },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                        icon = {
                                            Icon(
                                                imageVector = labelAndIcon.second,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        modifier = Modifier.testTag("theme_mode_${mode.name}")
                                    ) {
                                        Text(
                                            text = labelAndIcon.first,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = UrduUiFontFamily
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Nastaliq Font Size Slider
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.FormatSize,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "نستعلیق خط کا سائز",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = UrduUiFontFamily
                                        )
                                    )
                                }
                                Text(
                                    text = "${(state.fontScale * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = DisplayLatinFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Slider(
                                value = state.fontScale,
                                onValueChange = onFontScaleChange,
                                valueRange = 0.85f..1.35f,
                                steps = 4,
                                modifier = Modifier.testTag("font_size_slider")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = DisplayLatinFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrduUiFontFamily
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
