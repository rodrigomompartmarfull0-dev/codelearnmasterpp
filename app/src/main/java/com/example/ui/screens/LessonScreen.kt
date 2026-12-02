package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumLessons
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.ExecutionResult
import com.example.model.Lesson
import com.example.ui.components.ExecutionOutputCard
import com.example.ui.components.InteractiveCodeEditor
import com.example.ui.components.TrackBadge
import com.example.ui.components.trackColor
import com.example.ui.theme.CodeFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    lesson: Lesson,
    isAlreadyCompleted: Boolean,
    language: AppLanguage,
    strings: AppStrings,
    executionResult: ExecutionResult?,
    isRunning: Boolean,
    onRunCode: (String) -> Unit,
    onClearOutput: () -> Unit,
    onLessonPassed: () -> Unit,
    onNavigateNextLesson: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var code by rememberSaveable(lesson.id) { mutableStateOf(lesson.starterCode) }
    var showHint by rememberSaveable(lesson.id) { mutableStateOf(false) }
    var justPassed by rememberSaveable(lesson.id) { mutableStateOf(false) }

    val trackLessons = remember(lesson.track) { CurriculumLessons.lessonsForTrack(lesson.track) }
    val nextLesson = remember(lesson.id) {
        val all = CurriculumLessons.allLessons
        val idx = all.indexOfFirst { it.id == lesson.id }
        if (idx >= 0 && idx + 1 < all.size) all[idx + 1] else null
    }
    val accent = trackColor(lesson.track)

    LaunchedEffect(lesson.id) {
        onClearOutput()
    }

    DisposableEffect(lesson.id) {
        onDispose { onClearOutput() }
    }

    LaunchedEffect(lesson.id, executionResult, isRunning) {
        if (!isRunning && executionResult != null && lesson.validator(executionResult, code)) {
            justPassed = true
            onLessonPassed()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.backButton
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = lesson.title.get(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${lesson.track.title(language)} • ${lesson.order}/${trackLessons.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                },
                actions = {
                    Surface(
                        color = if (isAlreadyCompleted || justPassed) MaterialTheme.colorScheme.primaryContainer
                        else accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = if (isAlreadyCompleted || justPassed) strings.completedBadge else "+${lesson.xpReward} XP",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isAlreadyCompleted || justPassed) MaterialTheme.colorScheme.onPrimaryContainer else accent
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step-by-Step Tutorial Explanation Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = strings.stepByStepTutorial,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TrackBadge(track = lesson.track, lang = language)
                        }

                        Text(
                            text = lesson.explanation.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = strings.tutorialStepsTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )

                        lesson.steps.forEach { step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = step.number.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = step.instruction.get(language),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (!step.codeSnippet.isNullOrBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = step.codeSnippet,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                fontFamily = CodeFontFamily,
                                                fontSize = 12.sp,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Helper Buttons: Hint & Solution
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("toggle_hint_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showHint) strings.hideHint else strings.showHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { code = lesson.solutionCode },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("load_solution_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.loadSolution,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AnimatedVisibility(visible = showHint) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = lesson.hint.get(language),
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Interactive Code Editor
                InteractiveCodeEditor(
                    code = code,
                    onCodeChange = { code = it },
                    track = lesson.track,
                    strings = strings,
                    isRunning = isRunning,
                    onRun = { onRunCode(code) },
                    onReset = {
                        code = lesson.starterCode
                        onClearOutput()
                    }
                )

                // Live Output / HTML Preview / SQL Table
                ExecutionOutputCard(
                    result = executionResult,
                    track = lesson.track,
                    strings = strings,
                    onClear = onClearOutput
                )

                // Pass Celebration Banner or Goal Hint
                AnimatedVisibility(visible = justPassed || isAlreadyCompleted) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column {
                                    Text(
                                        text = strings.lessonPassedTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = String.format(strings.lessonPassedBody, lesson.xpReward),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            if (nextLesson != null) {
                                Button(
                                    onClick = { onNavigateNextLesson(nextLesson.id) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_lesson_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "${strings.nextLesson}: ${nextLesson.title.get(language)}",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }

                if (!justPassed && !isAlreadyCompleted) {
                    Text(
                        text = strings.checkGoalHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
