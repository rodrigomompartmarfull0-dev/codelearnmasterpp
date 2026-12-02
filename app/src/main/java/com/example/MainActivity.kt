package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.auth.signOutFromGoogle
import com.example.data.CodeLearnRepository
import com.example.data.CurriculumLessons
import com.example.data.UserPreferencesStore
import com.example.localization.AppLanguage
import com.example.localization.Translations
import com.example.model.ExecutionResult
import com.example.model.Lesson
import com.example.model.TrackType
import com.example.model.UserProfile
import com.example.model.UserProject
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LearnDashboardScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectWorkspaceScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SandboxScreen
import com.example.ui.theme.CodeLearnMasterTheme
import com.example.viewmodel.CodeLearnViewModel
import com.example.viewmodel.GuestViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private object Routes {
    const val LEARN = "learn"
    const val SANDBOX = "sandbox"
    const val PROJECTS = "projects"
    const val PROFILE = "profile"
    const val LESSON = "lesson/{lessonId}"
    const val PROJECT = "project/{projectId}"

    fun lesson(lessonId: String) = "lesson/$lessonId"
    fun project(projectId: String) = "project/$projectId"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CodeLearnRoot()
        }
    }
}

@Composable
fun CodeLearnRoot() {
    val context = LocalContext.current
    val preferencesStore = remember { UserPreferencesStore(context.applicationContext) }
    val preAuthLang by preferencesStore.languageFlow.collectAsStateWithLifecycle(
        initialValue = AppLanguage.defaultFromSystem()
    )
    val preAuthDark by preferencesStore.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)
    val isGuestMode by preferencesStore.guestModeFlow.collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user != null) {
        LaunchedEffect(user.uid, isGuestMode) {
            if (isGuestMode) {
                preferencesStore.setGuestMode(false)
            }
        }
        key(user.uid) {
            AuthenticatedCodeLearnApp(
                currentUser = user,
                preferencesStore = preferencesStore
            )
        }
    } else if (isGuestMode) {
        key("guest") {
            GuestCodeLearnApp(preferencesStore = preferencesStore)
        }
    } else {
        CodeLearnMasterTheme(darkTheme = preAuthDark) {
            AuthScreen(
                selectedLanguage = preAuthLang,
                onLanguageSelected = { lang ->
                    scope.launch { preferencesStore.setLanguage(lang) }
                },
                onAuthSuccess = {},
                onContinueAsGuest = {
                    scope.launch { preferencesStore.setGuestMode(true) }
                }
            )
        }
    }
}

@Composable
fun AuthenticatedCodeLearnApp(
    currentUser: FirebaseUser,
    preferencesStore: UserPreferencesStore
) {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    val viewModel: CodeLearnViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CodeLearnViewModel(
                    repository = CodeLearnRepository(db),
                    preferencesStore = preferencesStore,
                    currentUserId = currentUser.uid,
                    firebaseUser = currentUser
                )
            }
        }
    )

    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val executionResult by viewModel.executionResult.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    CodeLearnAppShell(
        isGuest = false,
        language = language,
        isDarkMode = isDarkMode,
        profileState = profileState,
        projectsState = projectsState,
        executionResult = executionResult,
        isRunning = isRunning,
        isSaving = isSaving,
        snackbarMessage = snackbarMessage,
        onClearSnackbar = { viewModel.clearSnackbar() },
        onRetryProfile = { viewModel.retryProfileBootstrap() },
        onLanguageSelected = { viewModel.setLanguage(it) },
        onDarkModeChanged = { viewModel.setDarkMode(it) },
        onExecuteCode = { track, code -> viewModel.executeCode(track, code) },
        onClearOutput = { viewModel.clearExecutionResult() },
        onMarkLessonCompleted = { viewModel.markLessonCompleted(it) },
        onCreateProject = { title, track, code, templateId, lastOutput, onCreated ->
            viewModel.createProject(
                title = title,
                track = track,
                code = code,
                templateId = templateId,
                lastOutput = lastOutput,
                onCreated = onCreated
            )
        },
        onUpdateProject = { projectId, title, track, code, notes, lastOutput, steps, savedBanner ->
            viewModel.updateProject(
                projectId = projectId,
                title = title,
                track = track,
                code = code,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = steps,
                savedBannerText = savedBanner
            )
        },
        onDeleteProject = { viewModel.deleteProject(it) },
        onSignOut = {
            signOutFromGoogle(
                credentialManager = credentialManager,
                scope = scope
            )
        },
        onGuestSignInSuccess = {}
    )
}

@Composable
fun GuestCodeLearnApp(
    preferencesStore: UserPreferencesStore
) {
    val scope = rememberCoroutineScope()
    val viewModel: GuestViewModel = viewModel(
        key = "guest",
        factory = viewModelFactory {
            initializer {
                GuestViewModel(preferencesStore = preferencesStore)
            }
        }
    )

    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val projectsState by viewModel.projectsState.collectAsStateWithLifecycle()
    val executionResult by viewModel.executionResult.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    CodeLearnAppShell(
        isGuest = true,
        language = language,
        isDarkMode = isDarkMode,
        profileState = profileState,
        projectsState = projectsState,
        executionResult = executionResult,
        isRunning = isRunning,
        isSaving = isSaving,
        snackbarMessage = snackbarMessage,
        onClearSnackbar = { viewModel.clearSnackbar() },
        onRetryProfile = {},
        onLanguageSelected = { viewModel.setLanguage(it) },
        onDarkModeChanged = { viewModel.setDarkMode(it) },
        onExecuteCode = { track, code -> viewModel.executeCode(track, code) },
        onClearOutput = { viewModel.clearExecutionResult() },
        onMarkLessonCompleted = { viewModel.markLessonCompleted(it) },
        onCreateProject = { title, track, code, templateId, lastOutput, onCreated ->
            viewModel.createProject(
                title = title,
                track = track,
                code = code,
                templateId = templateId,
                lastOutput = lastOutput,
                onCreated = onCreated
            )
        },
        onUpdateProject = { projectId, title, track, code, notes, lastOutput, steps, savedBanner ->
            viewModel.updateProject(
                projectId = projectId,
                title = title,
                track = track,
                code = code,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = steps,
                savedBannerText = savedBanner
            )
        },
        onDeleteProject = { viewModel.deleteProject(it) },
        onSignOut = { viewModel.exitGuestMode() },
        onGuestSignInSuccess = {
            scope.launch { preferencesStore.setGuestMode(false) }
        }
    )
}

@Composable
private fun CodeLearnAppShell(
    isGuest: Boolean,
    language: AppLanguage,
    isDarkMode: Boolean,
    profileState: UiState<UserProfile?>,
    projectsState: UiState<List<UserProject>>,
    executionResult: ExecutionResult?,
    isRunning: Boolean,
    isSaving: Boolean,
    snackbarMessage: String?,
    onClearSnackbar: () -> Unit,
    onRetryProfile: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDarkModeChanged: (Boolean) -> Unit,
    onExecuteCode: (TrackType, String) -> Unit,
    onClearOutput: () -> Unit,
    onMarkLessonCompleted: (Lesson) -> Unit,
    onCreateProject: (
        title: String,
        track: TrackType,
        code: String,
        templateId: String?,
        lastOutput: String,
        onCreated: (String) -> Unit
    ) -> Unit,
    onUpdateProject: (
        projectId: String,
        title: String,
        track: TrackType,
        code: String,
        notes: String,
        lastOutput: String,
        completedSteps: List<Long>,
        savedBannerText: String
    ) -> Unit,
    onDeleteProject: (String) -> Unit,
    onSignOut: () -> Unit,
    onGuestSignInSuccess: () -> Unit
) {
    val strings = remember(language) { Translations.of(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearSnackbar()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = remember(strings) {
        listOf(
            BottomTab(Routes.LEARN, strings.navLearn, Icons.Rounded.School, Icons.Outlined.School, "nav_learn"),
            BottomTab(Routes.SANDBOX, strings.navSandbox, Icons.Rounded.Terminal, Icons.Outlined.Terminal, "nav_sandbox"),
            BottomTab(Routes.PROJECTS, strings.navProjects, Icons.Rounded.FolderCopy, Icons.Outlined.FolderCopy, "nav_projects"),
            BottomTab(Routes.PROFILE, strings.navProfile, Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle, "nav_profile")
        )
    }

    val showTopLevelNav = currentRoute in listOf(Routes.LEARN, Routes.SANDBOX, Routes.PROJECTS, Routes.PROFILE)

    CodeLearnMasterTheme(darkTheme = isDarkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showTopLevelNav && !useNavigationRail) {
                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentRoute != tab.route) {
                                            navController.navigate(tab.route) {
                                                popUpTo(Routes.LEARN) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelNav && useNavigationRail) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentRoute != tab.route) {
                                            navController.navigate(tab.route) {
                                                popUpTo(Routes.LEARN) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (val pState = profileState) {
                            is UiState.Loading -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(strings.loadingCloudData, style = MaterialTheme.typography.bodyMedium)
                                }
                            }

                            is UiState.Error -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(pState.message, color = MaterialTheme.colorScheme.error)
                                    Button(onClick = onRetryProfile) {
                                        Text(strings.retryButton)
                                    }
                                }
                            }

                            is UiState.Success -> {
                                val profile = pState.data
                                if (!isGuest && profile == null) {
                                    Column(
                                        modifier = Modifier.align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator()
                                        Text(strings.loadingCloudData, style = MaterialTheme.typography.bodyMedium)
                                    }
                                } else {
                                    val projectsCount = (projectsState as? UiState.Success)?.data?.size ?: 0

                                    NavHost(
                                        navController = navController,
                                        startDestination = Routes.LEARN,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                    composable(Routes.LEARN) {
                                        LearnDashboardScreen(
                                            profile = profile,
                                            projectsCount = projectsCount,
                                            language = language,
                                            strings = strings,
                                            onLanguageSelected = onLanguageSelected,
                                            onOpenLesson = { lessonId ->
                                                navController.navigate(Routes.lesson(lessonId))
                                            },
                                            isGuest = isGuest
                                        )
                                    }

                                    composable(Routes.SANDBOX) {
                                        SandboxScreen(
                                            language = language,
                                            strings = strings,
                                            executionResult = executionResult,
                                            isRunning = isRunning,
                                            isSaving = isSaving,
                                            onRunCode = onExecuteCode,
                                            onClearOutput = onClearOutput,
                                            onSaveAsProject = { title, track, code, lastOutput ->
                                                onCreateProject(title, track, code, null, lastOutput) { newId ->
                                                    navController.navigate(Routes.project(newId))
                                                }
                                            }
                                        )
                                    }

                                    composable(Routes.PROJECTS) {
                                        ProjectsScreen(
                                            projectsState = projectsState,
                                            language = language,
                                            strings = strings,
                                            isSaving = isSaving,
                                            onOpenProject = { projectId ->
                                                navController.navigate(Routes.project(projectId))
                                            },
                                            onStartTemplate = { template ->
                                                onCreateProject(
                                                    template.title.get(language),
                                                    template.track,
                                                    template.starterCode,
                                                    template.id,
                                                    ""
                                                ) { newId ->
                                                    navController.navigate(Routes.project(newId))
                                                }
                                            },
                                            onCreateBlankProject = { title, track ->
                                                onCreateProject(title, track, "", null, "") { newId ->
                                                    navController.navigate(Routes.project(newId))
                                                }
                                            },
                                            onDeleteProject = onDeleteProject
                                        )
                                    }

                                    composable(Routes.PROFILE) {
                                        ProfileScreen(
                                            profile = profile,
                                            language = language,
                                            isDarkMode = isDarkMode,
                                            strings = strings,
                                            onLanguageSelected = onLanguageSelected,
                                            onDarkModeChanged = onDarkModeChanged,
                                            onSignOut = onSignOut,
                                            isGuest = isGuest,
                                            onGuestSignInSuccess = onGuestSignInSuccess
                                        )
                                    }

                                    composable(
                                        route = Routes.LESSON,
                                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                                    ) { entry ->
                                        val lessonId = entry.arguments?.getString("lessonId") ?: "py_1"
                                        val lesson = CurriculumLessons.findById(lessonId)
                                            ?: CurriculumLessons.allLessons.first()
                                        val completed = lesson.id in (profile?.completedLessonIds ?: emptyList())

                                        LessonScreen(
                                            lesson = lesson,
                                            isAlreadyCompleted = completed,
                                            language = language,
                                            strings = strings,
                                            executionResult = executionResult,
                                            isRunning = isRunning,
                                            onRunCode = { code -> onExecuteCode(lesson.track, code) },
                                            onClearOutput = onClearOutput,
                                            onLessonPassed = { onMarkLessonCompleted(lesson) },
                                            onNavigateNextLesson = { nextId ->
                                                navController.navigate(Routes.lesson(nextId)) {
                                                    popUpTo(Routes.LEARN)
                                                }
                                            },
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(
                                        route = Routes.PROJECT,
                                        arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                                    ) { entry ->
                                        val projectId = entry.arguments?.getString("projectId") ?: ""
                                        val projects = (projectsState as? UiState.Success)?.data ?: emptyList()
                                        val project = projects.firstOrNull { it.id == projectId }

                                        if (project != null) {
                                            ProjectWorkspaceScreen(
                                                project = project,
                                                language = language,
                                                strings = strings,
                                                executionResult = executionResult,
                                                isRunning = isRunning,
                                                isSaving = isSaving,
                                                isGuest = isGuest,
                                                onRunCode = onExecuteCode,
                                                onClearOutput = onClearOutput,
                                                onSaveProject = { title, track, code, notes, lastOutput, steps ->
                                                    onUpdateProject(
                                                        project.id,
                                                        title,
                                                        track,
                                                        code,
                                                        notes,
                                                        lastOutput,
                                                        steps,
                                                        if (isGuest) strings.savedLocally else strings.savedToCloud
                                                    )
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        } else if (projectsState is UiState.Success) {
                                            LaunchedEffect(projectId) {
                                                navController.popBackStack()
                                            }
                                        } else {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                CircularProgressIndicator()
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
