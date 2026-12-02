package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.CurriculumProjects
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.ExecutionResult
import com.example.model.TrackType
import com.example.model.UserProject
import com.example.ui.components.ExecutionOutputCard
import com.example.ui.components.InteractiveCodeEditor
import com.example.ui.components.TrackBadge
import com.example.ui.components.trackColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectWorkspaceScreen(
    project: UserProject,
    language: AppLanguage,
    strings: AppStrings,
    executionResult: ExecutionResult?,
    isRunning: Boolean,
    isSaving: Boolean,
    isGuest: Boolean = false,
    onRunCode: (TrackType, String) -> Unit,
    onClearOutput: () -> Unit,
    onSaveProject: (title: String, track: TrackType, code: String, notes: String, lastOutput: String, completedSteps: List<Long>) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val track = project.trackType()
    val template = remember(project.templateId) { CurriculumProjects.findTemplate(project.templateId) }

    var title by rememberSaveable(project.id) { mutableStateOf(project.title) }
    var code by rememberSaveable(project.id) { mutableStateOf(project.code) }
    var notes by rememberSaveable(project.id) { mutableStateOf(project.notes) }
    var completedSteps by rememberSaveable(project.id) { mutableStateOf(project.completedSteps) }

    LaunchedEffect(project.id) {
        onClearOutput()
    }

    DisposableEffect(project.id) {
        onDispose { onClearOutput() }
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
                        modifier = Modifier.testTag("project_back_button")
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
                            text = title.ifBlank { strings.editProjectTitle },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.title(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = trackColor(track)
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            onSaveProject(
                                title,
                                track,
                                code,
                                notes,
                                executionResult?.output ?: project.lastOutput,
                                completedSteps
                            )
                        },
                        enabled = !isSaving && title.isNotBlank(),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .testTag("save_project_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isGuest) Icons.Rounded.Save else Icons.Rounded.CloudDone,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSaving) strings.savingLabel else strings.saveProject)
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.projectTitleLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("project_title_field")
                    )
                    Spacer(Modifier.width(10.dp))
                    TrackBadge(track = track, lang = language)
                }

                // Guided Project Checklist if created from a template
                if (template != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            trackColor(track).copy(alpha = 0.4f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.projectChecklistTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = trackColor(track)
                            )
                            template.steps.forEachIndexed { index, stepText ->
                                val stepId = index.toLong()
                                val checked = stepId in completedSteps
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            completedSteps = if (checked) {
                                                completedSteps - stepId
                                            } else {
                                                completedSteps + stepId
                                            }
                                        }
                                        .padding(vertical = 4.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stepText.get(language),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                InteractiveCodeEditor(
                    code = code,
                    onCodeChange = { code = it },
                    track = track,
                    strings = strings,
                    isRunning = isRunning,
                    onRun = { onRunCode(track, code) },
                    onReset = template?.let { tmpl ->
                        {
                            code = tmpl.starterCode
                            onClearOutput()
                        }
                    }
                )

                ExecutionOutputCard(
                    result = executionResult,
                    track = track,
                    strings = strings,
                    onClear = onClearOutput
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.projectNotesLabel) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("project_notes_field")
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
