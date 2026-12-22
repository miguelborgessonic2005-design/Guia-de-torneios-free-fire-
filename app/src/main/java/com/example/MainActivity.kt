package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.GppBad
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.TournamentAiVerifier
import com.example.ai.configureAppCheck
import com.example.auth.signOutWithCleanup
import com.example.data.TournamentRepository
import com.example.data.UiState
import com.example.ui.MainViewModel
import com.example.ui.components.PermanentBanBanner
import com.example.ui.components.PermanentBanNoticeDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportScamScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.ArenaBorderSubtle
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.FireOrange
import com.example.ui.theme.FireOrangeContainer
import com.example.ui.theme.GuiaFFTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Início", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    SEARCH("Buscar", Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
    SAFETY("Golpes", Icons.Rounded.GppBad, Icons.Outlined.GppBad, "nav_safety"),
    REPORT("Denúncia", Icons.Rounded.ReportProblem, Icons.Outlined.ReportProblem, "nav_report"),
    COMMUNITY("Guildas", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_community")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before setContent / ViewModels / Firebase calls
        configureAppCheck(this, intent)

        setContent {
            GuiaFFTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            GuiaFFMainShell(
                currentUserId = user.uid,
                displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Jogador FF"
            )
        }
    }
}

@Composable
private fun GuiaFFMainShell(
    currentUserId: String,
    displayName: String
) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = TournamentRepository(db),
                    aiVerifier = TournamentAiVerifier(),
                    currentUserId = currentUserId,
                    currentUserName = displayName
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableStateOf(AppDestination.HOME) }

    BackHandler(enabled = activeTab != AppDestination.HOME) {
        activeTab = AppDestination.HOME
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val verifiedState by viewModel.verifiedTournaments.collectAsStateWithLifecycle()
    val publicDerbysState by viewModel.publicDerbys.collectAsStateWithLifecycle()
    val myDerbysState by viewModel.myDerbys.collectAsStateWithLifecycle()
    val myOrganizerBan by viewModel.myOrganizerBan.collectAsStateWithLifecycle()
    val bannedOrganizers by viewModel.bannedOrganizers.collectAsStateWithLifecycle()
    val bannedAlertsState by viewModel.bannedAlerts.collectAsStateWithLifecycle()
    val showBanModal by viewModel.showBanModal.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val filteredTournaments by viewModel.filteredTournaments.collectAsStateWithLifecycle()
    val safetyCheckedIds by viewModel.safetyCheckedIds.collectAsStateWithLifecycle()
    val scamReportsState by viewModel.myScamReports.collectAsStateWithLifecycle()
    val derbyAiState by viewModel.derbyAiState.collectAsStateWithLifecycle()
    val reportAiState by viewModel.reportAiState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val communityCount = (publicDerbysState as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = ObsidianBg, tonalElevation = 0.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Text(
                        text = "GUIA FF",
                        style = MaterialTheme.typography.titleLarge,
                        color = FireOrange
                    )
                    Text(
                        text = " • ${displayName.substringBefore(" ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { signOutWithCleanup(credentialManager, scope) },
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.action_sign_out),
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = ArenaSurface,
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, ArenaBorderSubtle)
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    AppDestination.entries.forEach { dest ->
                        val selected = activeTab == dest
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = dest },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FireOrange,
                                selectedTextColor = FireOrange,
                                indicatorColor = FireOrangeContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                val activeBan = myOrganizerBan
                if (activeBan != null && activeTab != AppDestination.COMMUNITY) {
                    PermanentBanBanner(
                        ban = activeBan,
                        onReadDetails = viewModel::reopenBanModal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        AppDestination.HOME -> HomeScreen(
                            tournamentsState = verifiedState,
                            bookmarks = bookmarks,
                            communityCount = communityCount,
                            onBookmarkToggle = { tournament, saved ->
                                viewModel.toggleBookmark(
                                    tournamentId = tournament.id,
                                    title = tournament.title,
                                    prizeLabel = tournament.prizeLabel,
                                    sourceType = "VERIFIED",
                                    currentlySaved = saved
                                )
                            },
                            onOpenSearch = { activeTab = AppDestination.SEARCH },
                            onOpenSafety = { activeTab = AppDestination.SAFETY },
                            onOpenCommunity = { activeTab = AppDestination.COMMUNITY }
                        )
                        AppDestination.SEARCH -> SearchScreen(
                            filterState = filterState,
                            results = filteredTournaments,
                            bookmarks = bookmarks,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSelectMode = viewModel::selectMode,
                            onSelectRegion = viewModel::selectRegion,
                            onSelectDateBucket = viewModel::selectDateBucket,
                            onSelectPrizeRange = viewModel::selectPrizeRange,
                            onToggleSavedOnly = viewModel::toggleSavedOnly,
                            onClearFilters = viewModel::clearFilters,
                            onBookmarkToggle = { tournament, saved ->
                                viewModel.toggleBookmark(
                                    tournamentId = tournament.id,
                                    title = tournament.title,
                                    prizeLabel = tournament.prizeLabel,
                                    sourceType = "VERIFIED",
                                    currentlySaved = saved
                                )
                            }
                        )
                        AppDestination.SAFETY -> SafetyScreen(
                            bannedAlertsState = bannedAlertsState,
                            bannedOrganizers = bannedOrganizers,
                            checkedRuleIds = safetyCheckedIds,
                            onToggleRule = viewModel::toggleSafetyRule,
                            onOpenReportPage = { activeTab = AppDestination.REPORT }
                        )
                        AppDestination.REPORT -> ReportScamScreen(
                            reportsState = scamReportsState,
                            aiState = reportAiState,
                            isSubmitting = isSubmitting,
                            onAnalyzeAndSubmit = viewModel::analyzeAndSubmitScamReport,
                            onResetAiState = viewModel::resetReportAiState
                        )
                        AppDestination.COMMUNITY -> CommunityScreen(
                            currentUserId = currentUserId,
                            myOrganizerBan = myOrganizerBan,
                            publicDerbysState = publicDerbysState,
                            myDerbysState = myDerbysState,
                            bookmarks = bookmarks,
                            derbyAiState = derbyAiState,
                            isSubmitting = isSubmitting,
                            onReadBanDetails = viewModel::reopenBanModal,
                            onResetAiState = viewModel::resetDerbyAiState,
                            onBookmarkToggle = { derby, saved ->
                                viewModel.toggleBookmark(
                                    tournamentId = derby.id,
                                    title = derby.title,
                                    prizeLabel = derby.prizeLabel,
                                    sourceType = "COMMUNITY",
                                    currentlySaved = saved
                                )
                            },
                            onPublishDerby = viewModel::publishDerbyWithAi,
                            onEditDerby = viewModel::editDerbyWithAi,
                            onCloseDerby = viewModel::closeDerby,
                            onDeleteDerby = viewModel::deleteDerby
                        )
                    }
                }
            }
        }
    }

    val banDialogData = myOrganizerBan
    if (showBanModal && banDialogData != null) {
        PermanentBanNoticeDialog(
            ban = banDialogData,
            onDismiss = viewModel::dismissBanModal
        )
    }
}
