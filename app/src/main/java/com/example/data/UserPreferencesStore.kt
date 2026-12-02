package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import com.example.model.TrackType
import com.example.model.UserProject
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "codelearn_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val GUEST_MODE = booleanPreferencesKey("guest_mode_enabled")
        val GUEST_XP = longPreferencesKey("guest_xp")
        val GUEST_COMPLETED_LESSONS = stringSetPreferencesKey("guest_completed_lessons")
        val GUEST_PROJECTS_JSON = stringPreferencesKey("guest_projects_json")
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: true
    }

    val guestModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.GUEST_MODE] ?: false
    }

    val guestXpFlow: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.GUEST_XP] ?: 0L
    }

    val guestCompletedLessonsFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.GUEST_COMPLETED_LESSONS] ?: emptySet()).toList()
    }

    val guestProjectsFlow: Flow<List<UserProject>> = context.dataStore.data.map { prefs ->
        parseProjectsJson(prefs[Keys.GUEST_PROJECTS_JSON] ?: "[]")
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setDarkMode(darkMode: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = darkMode
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GUEST_MODE] = enabled
        }
    }

    suspend fun completeGuestLesson(lessonId: String, xpReward: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.GUEST_COMPLETED_LESSONS] ?: emptySet()
            if (lessonId !in current) {
                prefs[Keys.GUEST_COMPLETED_LESSONS] = current + lessonId
                val curXp = prefs[Keys.GUEST_XP] ?: 0L
                prefs[Keys.GUEST_XP] = (curXp + xpReward).coerceAtMost(1_000_000L)
            }
        }
    }

    suspend fun createGuestProject(
        title: String,
        track: TrackType,
        code: String,
        templateId: String?,
        notes: String,
        lastOutput: String,
        completedSteps: List<Long>
    ): String {
        val newId = "guest_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val nowMillis = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            val list = parseProjectsJson(prefs[Keys.GUEST_PROJECTS_JSON] ?: "[]").toMutableList()
            val cleanTitle = title.trim().ifEmpty { "${track.name} Project" }.take(80)
            list.add(
                0,
                UserProject(
                    id = newId,
                    userId = "guest",
                    title = cleanTitle,
                    language = track.name,
                    code = code.take(30000),
                    templateId = templateId?.take(80),
                    notes = notes.take(2000),
                    lastOutput = lastOutput.take(10000),
                    completedSteps = completedSteps.take(30),
                    createdAt = Timestamp(Date(nowMillis)),
                    updatedAt = Timestamp(Date(nowMillis))
                )
            )
            prefs[Keys.GUEST_PROJECTS_JSON] = encodeProjectsJson(list)
        }
        return newId
    }

    suspend fun updateGuestProject(
        projectId: String,
        title: String,
        track: TrackType,
        code: String,
        notes: String,
        lastOutput: String,
        completedSteps: List<Long>
    ) {
        val nowMillis = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            val list = parseProjectsJson(prefs[Keys.GUEST_PROJECTS_JSON] ?: "[]").map { existing ->
                if (existing.id == projectId) {
                    existing.copy(
                        title = title.trim().ifEmpty { "${track.name} Project" }.take(80),
                        language = track.name,
                        code = code.take(30000),
                        notes = notes.take(2000),
                        lastOutput = lastOutput.take(10000),
                        completedSteps = completedSteps.take(30),
                        updatedAt = Timestamp(Date(nowMillis))
                    )
                } else existing
            }
            prefs[Keys.GUEST_PROJECTS_JSON] = encodeProjectsJson(list)
        }
    }

    suspend fun deleteGuestProject(projectId: String) {
        context.dataStore.edit { prefs ->
            val list = parseProjectsJson(prefs[Keys.GUEST_PROJECTS_JSON] ?: "[]")
                .filterNot { it.id == projectId }
            prefs[Keys.GUEST_PROJECTS_JSON] = encodeProjectsJson(list)
        }
    }

    private fun parseProjectsJson(raw: String): List<UserProject> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val stepsArr = obj.optJSONArray("completedSteps") ?: JSONArray()
                    val steps = buildList {
                        for (j in 0 until stepsArr.length()) {
                            add(stepsArr.optLong(j))
                        }
                    }
                    val createdMs = obj.optLong("createdAtMs", System.currentTimeMillis())
                    val updatedMs = obj.optLong("updatedAtMs", createdMs)
                    add(
                        UserProject(
                            id = obj.optString("id"),
                            userId = "guest",
                            title = obj.optString("title"),
                            language = obj.optString("language", TrackType.PYTHON.name),
                            code = obj.optString("code"),
                            templateId = obj.optString("templateId").takeIf { it.isNotBlank() },
                            notes = obj.optString("notes"),
                            lastOutput = obj.optString("lastOutput"),
                            completedSteps = steps,
                            createdAt = Timestamp(Date(createdMs)),
                            updatedAt = Timestamp(Date(updatedMs))
                        )
                    )
                }
            }.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeProjectsJson(projects: List<UserProject>): String {
        val arr = JSONArray()
        projects.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("language", p.language)
                put("code", p.code)
                if (!p.templateId.isNullOrBlank()) put("templateId", p.templateId)
                put("notes", p.notes)
                put("lastOutput", p.lastOutput)
                put("completedSteps", JSONArray(p.completedSteps))
                put("createdAtMs", p.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                put("updatedAtMs", p.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
            }
            arr.put(obj)
        }
        return arr.toString()
    }
}
