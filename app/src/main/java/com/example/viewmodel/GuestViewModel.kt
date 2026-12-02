package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserPreferencesStore
import com.example.engine.CodeExecutionEngine
import com.example.localization.AppLanguage
import com.example.localization.Translations
import com.example.model.ExecutionResult
import com.example.model.Lesson
import com.example.model.TrackType
import com.example.model.UserProfile
import com.example.model.UserProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GuestViewModel(
    private val preferencesStore: UserPreferencesStore
) : ViewModel() {

    private val executionEngine = CodeExecutionEngine()

    val selectedLanguage: StateFlow<AppLanguage> = preferencesStore.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppLanguage.defaultFromSystem()
        )

    val isDarkMode: StateFlow<Boolean> = preferencesStore.darkModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = true
        )

    val profileState: StateFlow<UiState<UserProfile?>> = combine(
        preferencesStore.guestXpFlow,
        preferencesStore.guestCompletedLessonsFlow,
        selectedLanguage,
        isDarkMode
    ) { xp, completedLessons, lang, dark ->
        val guestLabel = Translations.of(lang).guestName
        UiState.Success(
            UserProfile(
                userId = "guest",
                displayName = guestLabel,
                email = "",
                photoUrl = null,
                preferredLanguage = lang.code,
                darkMode = dark,
                xp = xp,
                completedLessonIds = completedLessons
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    val projectsState: StateFlow<UiState<List<UserProject>>> = preferencesStore.guestProjectsFlow
        .combine(selectedLanguage) { projects, _ ->
            UiState.Success(projects) as UiState<List<UserProject>>
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val _executionResult = MutableStateFlow<ExecutionResult?>(null)
    val executionResult: StateFlow<ExecutionResult?> = _executionResult.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun executeCode(track: TrackType, code: String) {
        viewModelScope.launch {
            _isRunning.value = true
            val result = withContext(Dispatchers.Default) {
                executionEngine.execute(track, code)
            }
            _executionResult.value = result
            _isRunning.value = false
        }
    }

    fun clearExecutionResult() {
        _executionResult.value = null
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
        }
    }

    fun setDarkMode(darkMode: Boolean) {
        viewModelScope.launch {
            preferencesStore.setDarkMode(darkMode)
        }
    }

    fun markLessonCompleted(lesson: Lesson) {
        viewModelScope.launch {
            preferencesStore.completeGuestLesson(lesson.id, lesson.xpReward)
        }
    }

    fun createProject(
        title: String,
        track: TrackType,
        code: String,
        templateId: String? = null,
        notes: String = "",
        lastOutput: String = "",
        completedSteps: List<Long> = emptyList(),
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val newId = preferencesStore.createGuestProject(
                title = title,
                track = track,
                code = code,
                templateId = templateId,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = completedSteps
            )
            _isSaving.value = false
            onCreated(newId)
        }
    }

    fun updateProject(
        projectId: String,
        title: String,
        track: TrackType,
        code: String,
        notes: String,
        lastOutput: String,
        completedSteps: List<Long>,
        savedBannerText: String
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            preferencesStore.updateGuestProject(
                projectId = projectId,
                title = title,
                track = track,
                code = code,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = completedSteps
            )
            _isSaving.value = false
            _snackbarMessage.value = savedBannerText
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            preferencesStore.deleteGuestProject(projectId)
        }
    }

    fun exitGuestMode() {
        viewModelScope.launch {
            preferencesStore.setGuestMode(false)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
