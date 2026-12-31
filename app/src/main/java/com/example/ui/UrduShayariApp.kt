package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Shayari
import com.example.data.ThemeMode
import com.example.ui.components.JumpToShayariDialog
import com.example.ui.screens.DiwanScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FinaleAndSettingsScreen
import com.example.ui.screens.MushairaReaderScreen
import com.example.ui.theme.FinaleGoldStart
import com.example.ui.theme.UrduUiFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrduShayariApp(viewModel: ShayariViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()

    val isDarkTheme = when (val s = uiState) {
        is ShayariUiState.Success -> when (s.themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        else -> systemDark
    }

    UrduShayariThemeWrapper(darkTheme = isDarkTheme) {
        val context = LocalContext.current
        @Suppress("DEPRECATION")
        val clipboardManager = LocalClipboardManager.current
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        val copyShayari: (Shayari) -> Unit = { shayari ->
            val formatted = "${shayari.text}\n— ${shayari.poet} (#${shayari.id})"
            clipboardManager.setText(AnnotatedString(formatted))
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar("شعر #${shayari.id} کاپی ہو گیا")
            }
        }

        val shareShayari: (Shayari) -> Unit = { shayari ->
            val shareText = "${shayari.text}\n\n— ${shayari.poet}\n(اردو شاعری • #${shayari.id})"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "شعر شیئر کریں"))
        }

        when (val state = uiState) {
            ShayariUiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "2000 اشعار لوڈ ہو رہے ہیں...",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrduUiFontFamily
                            )
                        )
                    }
                }
            }

            is ShayariUiState.Error -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(onClick = { viewModel.loadShayari() }) {
                            Text("دوبارہ کوشش کریں")
                        }
                    }
                }
            }

            is ShayariUiState.Success -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    Scaffold(
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        contentWindowInsets = WindowInsets.statusBars,
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = "اردو شاعری",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = UrduUiFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { viewModel.setShowJumpDialog(true) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("topbar_jump_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FormatListNumbered,
                                            contentDescription = "شعر نمبر پر جائیں"
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.openQamarZamanFinale() },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("topbar_qamar_finale_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NightsStay,
                                            contentDescription = "آخری شعر #2000 قمر زمان",
                                            tint = FinaleGoldStart
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                )
                            )
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    NavigationBarItem(
                                        selected = state.activeTab == AppTab.DIWAN,
                                        onClick = { viewModel.selectTab(AppTab.DIWAN) },
                                        icon = {
                                            Icon(
                                                imageVector = if (state.activeTab == AppTab.DIWAN) {
                                                    Icons.AutoMirrored.Filled.MenuBook
                                                } else {
                                                    Icons.AutoMirrored.Outlined.MenuBook
                                                },
                                                contentDescription = "دیوان"
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "دیوان",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = UrduUiFontFamily
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_tab_diwan")
                                    )

                                    NavigationBarItem(
                                        selected = state.activeTab == AppTab.FAVORITES,
                                        onClick = { viewModel.selectTab(AppTab.FAVORITES) },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (state.favoriteIds.isNotEmpty()) {
                                                        Badge {
                                                            Text(state.favoriteIds.size.toString())
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (state.activeTab == AppTab.FAVORITES) {
                                                        Icons.Filled.Favorite
                                                    } else {
                                                        Icons.Outlined.FavoriteBorder
                                                    },
                                                    contentDescription = "پسندیدہ"
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = "پسندیدہ",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = UrduUiFontFamily
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_tab_favorites")
                                    )

                                    NavigationBarItem(
                                        selected = state.activeTab == AppTab.FINALE,
                                        onClick = { viewModel.selectTab(AppTab.FINALE) },
                                        icon = {
                                            Icon(
                                                imageVector = if (state.activeTab == AppTab.FINALE) {
                                                    Icons.Filled.NightsStay
                                                } else {
                                                    Icons.Outlined.NightsStay
                                                },
                                                contentDescription = Shayari.QAMAR_ZAMAN
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = Shayari.QAMAR_ZAMAN,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = UrduUiFontFamily
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_tab_qamar")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    NavigationRailItem(
                                        selected = state.activeTab == AppTab.DIWAN,
                                        onClick = { viewModel.selectTab(AppTab.DIWAN) },
                                        icon = {
                                            Icon(
                                                imageVector = if (state.activeTab == AppTab.DIWAN) {
                                                    Icons.AutoMirrored.Filled.MenuBook
                                                } else {
                                                    Icons.AutoMirrored.Outlined.MenuBook
                                                },
                                                contentDescription = "دیوان"
                                            )
                                        },
                                        label = { Text("دیوان") }
                                    )
                                    NavigationRailItem(
                                        selected = state.activeTab == AppTab.FAVORITES,
                                        onClick = { viewModel.selectTab(AppTab.FAVORITES) },
                                        icon = {
                                            Icon(
                                                imageVector = if (state.activeTab == AppTab.FAVORITES) {
                                                    Icons.Filled.Favorite
                                                } else {
                                                    Icons.Outlined.FavoriteBorder
                                                },
                                                contentDescription = "پسندیدہ"
                                            )
                                        },
                                        label = { Text("پسندیدہ") }
                                    )
                                    NavigationRailItem(
                                        selected = state.activeTab == AppTab.FINALE,
                                        onClick = { viewModel.selectTab(AppTab.FINALE) },
                                        icon = {
                                            Icon(
                                                imageVector = if (state.activeTab == AppTab.FINALE) {
                                                    Icons.Filled.NightsStay
                                                } else {
                                                    Icons.Outlined.NightsStay
                                                },
                                                contentDescription = Shayari.QAMAR_ZAMAN
                                            )
                                        },
                                        label = { Text(Shayari.QAMAR_ZAMAN) }
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                when (state.activeTab) {
                                    AppTab.DIWAN -> DiwanScreen(
                                        state = state,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onCategorySelected = viewModel::selectCategory,
                                        onOpenReader = viewModel::openReader,
                                        onOpenRandom = viewModel::openRandomShayari,
                                        onOpenQamarFinale = viewModel::openQamarZamanFinale,
                                        onOpenJumpDialog = { viewModel.setShowJumpDialog(true) },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onCopyShayari = copyShayari,
                                        onShareShayari = shareShayari
                                    )

                                    AppTab.FAVORITES -> FavoritesScreen(
                                        state = state,
                                        onOpenReader = viewModel::openReader,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onCopyShayari = copyShayari,
                                        onShareShayari = shareShayari,
                                        onBrowseDiwan = { viewModel.selectTab(AppTab.DIWAN) }
                                    )

                                    AppTab.FINALE -> FinaleAndSettingsScreen(
                                        state = state,
                                        onOpenReader = viewModel::openReader,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onCopyShayari = copyShayari,
                                        onShareShayari = shareShayari,
                                        onThemeModeChange = viewModel::setThemeMode,
                                        onFontScaleChange = viewModel::setFontScale,
                                        onOpenJumpDialog = { viewModel.setShowJumpDialog(true) }
                                    )
                                }
                            }
                        }
                    }

                    // Full-screen Mushaira Reader overlay
                    AnimatedVisibility(
                        visible = state.readerStartId != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        state.readerStartId?.let { startId ->
                            MushairaReaderScreen(
                                allShayari = state.allShayari,
                                initialShayariId = startId,
                                favoriteIds = state.favoriteIds,
                                fontScale = state.fontScale,
                                onClose = viewModel::closeReader,
                                onPageChanged = viewModel::onReaderPageChanged,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCopyShayari = copyShayari,
                                onShareShayari = shareShayari,
                                onOpenJumpDialog = { viewModel.setShowJumpDialog(true) }
                            )
                        }
                    }

                    // Jump-to-Shayari Dialog
                    if (state.showJumpDialog) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            JumpToShayariDialog(
                                currentId = state.readerStartId ?: state.lastReadId,
                                onDismiss = { viewModel.setShowJumpDialog(false) },
                                onJumpToId = { targetId ->
                                    viewModel.openReader(targetId)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UrduShayariThemeWrapper(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    com.example.ui.theme.UrduShayariTheme(
        darkTheme = darkTheme,
        content = content
    )
}
