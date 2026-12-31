package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.Shayari
import com.example.ui.ShayariUiState
import com.example.ui.components.ShayariCard
import com.example.ui.theme.UrduUiFontFamily

@Composable
fun FavoritesScreen(
    state: ShayariUiState.Success,
    onOpenReader: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCopyShayari: (Shayari) -> Unit,
    onShareShayari: (Shayari) -> Unit,
    onBrowseDiwan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (state.favoriteShayari.isEmpty()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 500.dp)
                        .padding(32.dp)
                        .testTag("favorites_empty_state")
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.size(92.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "ابھی کوئی شعر پسندیدہ نہیں",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = UrduUiFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "اپنے دل کو بھانے والے اشعار کو محفوظ کرنے کے لیے کسی بھی شعر پر دل کے نشان کو دبائیں۔",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = UrduUiFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = onBrowseDiwan,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorites_explore_button")
                    ) {
                        Text(
                            text = "2000 اشعار دیکھیں",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrduUiFontFamily
                            )
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("favorites_list")
            ) {
                item(key = "favorites_header") {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "پسندیدہ اشعار (${state.favoriteShayari.size})",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = UrduUiFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "آپ کے محفوظ کردہ منتخب اشعار",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrduUiFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(
                    items = state.favoriteShayari,
                    key = { it.id }
                ) { shayari ->
                    ShayariCard(
                        shayari = shayari,
                        isFavorite = true,
                        fontScale = state.fontScale,
                        onCardClick = { onOpenReader(shayari.id) },
                        onToggleFavorite = { onToggleFavorite(shayari.id) },
                        onCopy = { onCopyShayari(shayari) },
                        onShare = { onShareShayari(shayari) }
                    )
                }
            }
        }
    }
}
