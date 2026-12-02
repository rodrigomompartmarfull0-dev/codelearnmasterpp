package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CodeLearnRepository
import com.example.data.UserPreferencesStore
import com.example.engine.CodeExecutionEngine
import com.example.localization.AppLanguage
import com.example.model.ExecutionResult
import com.example.model.Lesson
import com.example.model.TrackType
import com.example.model.UserProfile
import com.example.model.UserProject
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class CodeLearnViewModel(
    private val repository: CodeLearnRepository,
    private val preferencesStore: UserPreferencesStore,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser
) : ViewModel() {

    private val executionEngine = CodeExecutionEngine()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val projectsState: StateFlow<UiState<List<UserProject>>> = repository.observeProjects(currentUserId)
        .map<List<UserProject>, UiState<List<UserProject>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing projects", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load projects"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedLanguage = MutableStateFlow(AppLanguage.defaultFromSystem())
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _executionResult = MutableStateFlow<ExecutionResult?>(null)
    val executionResult: StateFlow<ExecutionResult?> = _executionResult.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var hasAppliedInitialCloudPrefs = false

    init {
        viewModelScope.launch {
            val initialLang = preferencesStore.languageFlow.first()
            val initialDark = preferencesStore.darkModeFlow.first()
            _selectedLanguage.value = initialLang
            _isDarkMode.value = initialDark
            repository.ensureUserProfile(
                user = firebaseUser,
                preferredLanguage = initialLang.code,
                darkMode = initialDark
            )
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (!hasAppliedInitialCloudPrefs && state is UiState.Success && state.data != null) {
                    hasAppliedInitialCloudPrefs = true
                    val cloudLang = AppLanguage.fromCode(state.data.preferredLanguage)
                    _selectedLanguage.value = cloudLang
                    _isDarkMode.value = state.data.darkMode
                    preferencesStore.setLanguage(cloudLang)
                    preferencesStore.setDarkMode(state.data.darkMode)
                }
            }
        }
    }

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
        _selectedLanguage.value = language
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
            repository.updatePreferences(currentUserId, language.code, _isDarkMode.value)
        }
    }

    fun setDarkMode(darkMode: Boolean) {
        _isDarkMode.value = darkMode
        viewModelScope.launch {
            preferencesStore.setDarkMode(darkMode)
            repository.updatePreferences(currentUserId, _selectedLanguage.value.code, darkMode)
        }
    }

    fun markLessonCompleted(lesson: Lesson) {
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        if (lesson.id in currentProfile.completedLessonIds) return
        viewModelScope.launch {
            val res = repository.completeLesson(
                userId = currentUserId,
                lessonId = lesson.id,
                xpReward = lesson.xpReward,
                currentProfile = currentProfile
            )
            res.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to sync progress"
            }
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
            val res = repository.createProject(
                userId = currentUserId,
                title = title,
                track = track,
                code = code,
                templateId = templateId,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = completedSteps
            )
            _isSaving.value = false
            res.onSuccess { newId ->
                onCreated(newId)
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save project"
            }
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
            val res = repository.updateProject(
                userId = currentUserId,
                projectId = projectId,
                title = title,
                track = track,
                code = code,
                notes = notes,
                lastOutput = lastOutput,
                completedSteps = completedSteps
            )
            _isSaving.value = false
            res.onSuccess {
                _snackbarMessage.value = savedBannerText
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update project"
            }
        }
    }

    fun deleteProject(projectId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteProject(currentUserId, projectId)
            res.onSuccess { onDeleted() }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to delete project"
                }
        }
    }

    fun retryProfileBootstrap() {
        viewModelScope.launch {
            repository.ensureUserProfile(
                user = firebaseUser,
                preferredLanguage = _selectedLanguage.value.code,
                darkMode = _isDarkMode.value
            )
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private companion object {
        const val TAG = "CodeLearnVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
