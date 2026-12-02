package com.example.model

import androidx.annotation.Keep
import com.example.localization.AppLanguage
import com.example.localization.LocalizedText
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TrackType(
    val orderIndex: Int,
    val badgeCode: String,
    val quickSymbols: List<String>
) {
    PYTHON(
        orderIndex = 0,
        badgeCode = "PY",
        quickSymbols = listOf("(", ")", "\"", ":", "=", "[", "]", "+", "_", "#")
    ),
    LINUX(
        orderIndex = 1,
        badgeCode = "SH",
        quickSymbols = listOf("ls", "cd ", "mkdir ", "cat ", "grep ", "|", ">", "~", "/", "-")
    ),
    HTML(
        orderIndex = 2,
        badgeCode = "</>",
        quickSymbols = listOf("<", ">", "/", "=", "\"", "<h1>", "<p>", "<div>", "style=", ";")
    ),
    SQL(
        orderIndex = 3,
        badgeCode = "SQL",
        quickSymbols = listOf("SELECT ", "FROM ", "WHERE ", "ORDER BY ", "GROUP BY ", "JOIN ", "*", "=", "'", ";")
    );

    fun title(lang: AppLanguage): String = when (this) {
        PYTHON -> "Python"
        LINUX -> "Linux"
        HTML -> "HTML"
        SQL -> "SQL"
    }

    fun subtitle(lang: AppLanguage): String = when (this) {
        PYTHON -> LocalizedText(
            es = "Lógica, variables, bucles y funciones",
            en = "Logic, variables, loops & functions",
            ru = "Логика, переменные, циклы и функции",
            fr = "Logique, variables, boucles et fonctions"
        ).get(lang)
        LINUX -> LocalizedText(
            es = "Terminal, archivos, permisos y tuberías",
            en = "Terminal, files, permissions & pipes",
            ru = "Терминал, файлы, права и конвейеры",
            fr = "Terminal, fichiers, permissions et pipes"
        ).get(lang)
        HTML -> LocalizedText(
            es = "Estructura web, etiquetas y diseño CSS",
            en = "Web structure, tags & CSS styling",
            ru = "Структура веб-страниц, теги и CSS",
            fr = "Structure web, balises et style CSS"
        ).get(lang)
        SQL -> LocalizedText(
            es = "Consultas, filtros, agregación y JOIN",
            en = "Queries, filtering, aggregation & JOIN",
            ru = "Запросы, фильтрация, агрегация и JOIN",
            fr = "Requêtes, filtres, agrégation et JOIN"
        ).get(lang)
    }

    companion object {
        fun fromName(raw: String?): TrackType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PYTHON
    }
}

data class SqlTableResult(
    val columns: List<String>,
    val rows: List<List<String>>,
    val message: String
)

data class ExecutionResult(
    val isSuccess: Boolean,
    val output: String,
    val htmlPreview: String? = null,
    val sqlTable: SqlTableResult? = null,
    val errorMessage: String? = null
)

data class LessonStep(
    val number: Int,
    val instruction: LocalizedText,
    val codeSnippet: String? = null
)

data class Lesson(
    val id: String,
    val track: TrackType,
    val order: Int,
    val xpReward: Int,
    val title: LocalizedText,
    val summary: LocalizedText,
    val explanation: LocalizedText,
    val steps: List<LessonStep>,
    val starterCode: String,
    val solutionCode: String,
    val hint: LocalizedText,
    val validator: (ExecutionResult, String) -> Boolean
)

data class GuidedProjectTemplate(
    val id: String,
    val track: TrackType,
    val title: LocalizedText,
    val description: LocalizedText,
    val starterCode: String,
    val steps: List<LocalizedText>
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String = "",
    val photoUrl: String? = null,
    val preferredLanguage: String = "es",
    val darkMode: Boolean = true,
    val xp: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val language: String = TrackType.PYTHON.name,
    val code: String = "",
    val templateId: String? = null,
    val notes: String = "",
    val lastOutput: String = "",
    val completedSteps: List<Long> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun trackType(): TrackType = TrackType.fromName(language)
}
