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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Shayari
import com.example.ui.ShayariUiState
import com.example.ui.components.ShayariCard
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.FinaleGoldStart
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.UrduUiFontFamily

@Composable
fun DiwanScreen(
    state: ShayariUiState.Success,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onOpenReader: (Int) -> Unit,
    onOpenRandom: () -> Unit,
    onOpenQamarFinale: () -> Unit,
    onOpenJumpDialog: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCopyShayari: (Shayari) -> Unit,
    onShareShayari: (Shayari) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("diwan_list")
        ) {
            // Editorial Mughal Hero Banner
            item(key = "hero_banner") {
                MushairaHeroCard(
                    totalCount = state.allShayari.size,
                    lastReadId = state.lastReadId,
                    onResumeClick = { onOpenReader(state.lastReadId) },
                    onRandomClick = onOpenRandom,
                    onQamarFinaleClick = onOpenQamarFinale
                )
            }

            // Search Bar + Jump-to-Number Button
            item(key = "search_bar") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = "تلاش کریں: شعر، قمر زمان یا نمبر (1-2000)...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = UrduUiFontFamily
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "تلاش"
                                )
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = "تلاش صاف کریں"
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_input")
                        )

                        Surface(
                            onClick = onOpenJumpDialog,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(54.dp)
                                .testTag("jump_dialog_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatListNumbered,
                                    contentDescription = "شعر نمبر پر جائیں",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "#",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = DisplayLatinFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item(key = "category_chips") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(state.categories, key = { it }) { category ->
                            val selected = category == state.selectedCategory
                            val count = state.categoryCounts[category] ?: 0
                            FilterChip(
                                selected = selected,
                                onClick = { onCategorySelected(category) },
                                label = {
                                    Text(
                                        text = "$category ($count)",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = UrduUiFontFamily
                                        )
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("category_chip_$category")
                            )
                        }
                    }
                }
            }

            // Count Summary Header
            item(key = "count_header") {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "موجودہ اشعار: ${state.filteredShayari.size} / ${state.allShayari.size}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrduUiFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "آخری شعر #2000: قمر زمان",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrduUiFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Empty search result state
            if (state.filteredShayari.isEmpty()) {
                item(key = "empty_search") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(42.dp)
                            )
                            Text(
                                text = "کوئی شعر نہیں ملا",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "کوئی دوسرا لفظ، موضوع یا 1 سے 2000 کے درمیان نمبر تلاش کریں۔",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    onSearchQueryChange("")
                                    onCategorySelected(Shayari.ALL_CATEGORY)
                                }
                            ) {
                                Text("تمام 2000 اشعار دکھائیں")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = state.filteredShayari,
                    key = { it.id }
                ) { shayari ->
                    ShayariCard(
                        shayari = shayari,
                        isFavorite = state.favoriteIds.contains(shayari.id),
                        fontScale = state.fontScale,
                        onCardClick = { onOpenReader(shayari.id) },
                        onToggleFavorite = { onToggleFavorite(shayari.id) },
                        onCopy = { onCopyShayari(shayari) },
                        onShare = { onShareShayari(shayari) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MushairaHeroCard(
    totalCount: Int,
    lastReadId: Int,
    onResumeClick: () -> Unit,
    onRandomClick: () -> Unit,
    onQamarFinaleClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(226.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mushaira_hero),
                contentDescription = "مشاعرہ پس منظر",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC0A181B),
                                Color(0x990D2227),
                                Color(0xEE081417)
                            )
                        )
                    )
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = FinaleGoldStart.copy(alpha = 0.22f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = FinaleGoldStart,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$totalCount منتخب اردو اشعار",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrduUiFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = FinaleGoldStart
                                )
                            }
                        }

                        Surface(
                            onClick = onResumeClick,
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.testTag("resume_last_read_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "جاری: #$lastReadId",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = UrduUiFontFamily
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "دیوانِ اردو شاعری",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = UrduNastaliqFontFamily,
                                fontSize = 26.spCompat()
                            ),
                            color = Color(0xFFFDF8EC)
                        )
                        Text(
                            text = "محبت، وفا، حکمت اور خودی کے دو ہزار لازوال اشعار — اختتام بنام قمر زمان",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrduUiFontFamily
                            ),
                            color = Color(0xFFDCE4E2),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onQamarFinaleClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FinaleGoldStart,
                                contentColor = Color(0xFF1A1404)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .minimumInteractiveComponentSize()
                                .testTag("hero_qamar_finale_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NightsStay,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "آخری شعر #2000 قمر زمان",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrduUiFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onRandomClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .minimumInteractiveComponentSize()
                                .testTag("hero_random_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "بے ترتیب",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrduUiFontFamily
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.unit.TextUnit.Companion.letSize(): androidx.compose.ui.unit.TextUnit =
    androidx.compose.ui.unit.TextUnit(26f, androidx.compose.ui.unit.TextUnitType.Sp)

private fun Int.spCompat(): androidx.compose.ui.unit.TextUnit =
    androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
