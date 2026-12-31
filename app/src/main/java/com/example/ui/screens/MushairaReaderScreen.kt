package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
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
import com.example.ui.components.MughalCardBackdrop
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.FinaleGoldEnd
import com.example.ui.theme.FinaleGoldStart
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.UrduUiFontFamily
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun MushairaReaderScreen(
    allShayari: List<Shayari>,
    initialShayariId: Int,
    favoriteIds: Set<Int>,
    fontScale: Float,
    onClose: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCopyShayari: (Shayari) -> Unit,
    onShareShayari: (Shayari) -> Unit,
    onOpenJumpDialog: () -> Unit
) {
    BackHandler {
        onClose()
    }

    val initialIndex = (allShayari.indexOfFirst { it.id == initialShayariId })
        .coerceAtLeast(0)

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { allShayari.size }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(initialShayariId, allShayari.size) {
        val targetIndex = allShayari.indexOfFirst { it.id == initialShayariId }
        if (targetIndex >= 0 && targetIndex != pagerState.currentPage) {
            pagerState.scrollToPage(targetIndex)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                allShayari.getOrNull(page)?.let { onPageChanged(it.id) }
            }
    }

    val currentShayari = allShayari.getOrNull(pagerState.currentPage)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reader_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "واپس جائیں"
                    )
                }

                Surface(
                    onClick = onOpenJumpDialog,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("reader_counter_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatListNumbered,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${currentShayari?.id ?: 1} / ${allShayari.size}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = {
                        if (allShayari.isNotEmpty()) {
                            val randomPage = Random.nextInt(allShayari.size)
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(randomPage)
                            }
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reader_random_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "بے ترتیب شعر"
                    )
                }
            }
        },
        bottomBar = {
            if (currentShayari != null) {
                val isFav = favoriteIds.contains(currentShayari.id)
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                if (pagerState.currentPage > 0) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                            },
                            enabled = pagerState.currentPage > 0,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "پچھلا شعر"
                            )
                        }

                        IconButton(
                            onClick = { onToggleFavorite(currentShayari.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "پسندیدہ",
                                tint = if (isFav) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        IconButton(
                            onClick = { onCopyShayari(currentShayari) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "کاپی کریں"
                            )
                        }

                        IconButton(
                            onClick = { onShareShayari(currentShayari) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "شیئر کریں"
                            )
                        }

                        FilledTonalIconButton(
                            onClick = {
                                if (pagerState.currentPage < allShayari.lastIndex) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                            enabled = pagerState.currentPage < allShayari.lastIndex,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "اگلا شعر"
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("mushaira_pager")
            ) { page ->
                val shayari = allShayari[page]
                val isFinale = shayari.isFinale

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = if (isFinale) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (isFinale) 10.dp else 4.dp,
                        shadowElevation = if (isFinale) 8.dp else 3.dp,
                        border = if (isFinale) {
                            BorderStroke(
                                2.dp,
                                Brush.linearGradient(listOf(FinaleGoldStart, FinaleGoldEnd, FinaleGoldStart))
                            )
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Box {
                            MughalCardBackdrop(
                                accentColor = if (isFinale) FinaleGoldStart else MaterialTheme.colorScheme.primary,
                                isFinale = isFinale,
                                modifier = Modifier.matchParentSize()
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 36.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isFinale) {
                                        FinaleGoldStart.copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        if (isFinale) {
                                            Icon(
                                                imageVector = Icons.Filled.NightsStay,
                                                contentDescription = null,
                                                tint = FinaleGoldStart,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (isFinale) {
                                                "آخری شاعری • ${shayari.category}"
                                            } else {
                                                shayari.category
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = UrduUiFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (isFinale) FinaleGoldStart else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = shayari.text,
                                        style = TextStyle(
                                            fontFamily = UrduNastaliqFontFamily,
                                            fontSize = (25f * fontScale).sp,
                                            lineHeight = (52f * fontScale).sp,
                                            textDirection = TextDirection.Rtl,
                                            textAlign = TextAlign.Center
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Spacer(modifier = Modifier.height(26.dp))

                                if (isFinale) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = FinaleGoldStart
                                    ) {
                                        Text(
                                            text = "شاعر: ${shayari.poet}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = UrduUiFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color(0xFF1A1404),
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "— ${shayari.poet} —",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = UrduUiFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
