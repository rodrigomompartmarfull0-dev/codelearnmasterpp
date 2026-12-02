package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.ExecutionResult
import com.example.model.TrackType
import com.example.ui.components.ExecutionOutputCard
import com.example.ui.components.InteractiveCodeEditor
import com.example.ui.components.trackColor
import com.example.ui.components.trackIcon

private fun defaultSandboxCode(track: TrackType, language: AppLanguage): String = when (track) {
    TrackType.PYTHON -> """
# Python Studio
languages = ["Python", "Linux", "HTML", "SQL"]
for item in languages:
    print(f"-> Learning {item}")
    """.trimIndent()

    TrackType.LINUX -> """
pwd
ls -la
grep ERROR logs/server.log
    """.trimIndent()

    TrackType.HTML -> {
        val hint = when (language) {
            AppLanguage.ES -> "Edita este código HTML y pulsa Ejecutar."
            AppLanguage.EN -> "Edit this HTML code and tap Run Code."
            AppLanguage.RU -> "Отредактируйте этот HTML-код и нажмите «Запустить»."
            AppLanguage.FR -> "Modifiez ce code HTML et appuyez sur Exécuter."
        }
        """
<div style="padding:18px;border-radius:16px;background:#0f172a;color:#f8fafc;">
  <h2 style="color:#10b981;margin:0 0 8px 0;">CodeLearnMaster Live</h2>
  <p style="margin:0;color:#cbd5e1;">$hint</p>
</div>
        """.trimIndent()
    }

    TrackType.SQL -> """
SELECT name, country, track, xp
FROM students
ORDER BY xp DESC;
    """.trimIndent()
}

@Composable
fun SandboxScreen(
    language: AppLanguage,
    strings: AppStrings,
    executionResult: ExecutionResult?,
    isRunning: Boolean,
    isSaving: Boolean,
    onRunCode: (TrackType, String) -> Unit,
    onClearOutput: () -> Unit,
    onSaveAsProject: (title: String, track: TrackType, code: String, lastOutput: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTrack by rememberSaveable { mutableStateOf(TrackType.PYTHON) }
    val codeBuffers = remember {
        mutableStateMapOf(
            TrackType.PYTHON to defaultSandboxCode(TrackType.PYTHON, language),
            TrackType.LINUX to defaultSandboxCode(TrackType.LINUX, language),
            TrackType.HTML to defaultSandboxCode(TrackType.HTML, language),
            TrackType.SQL to defaultSandboxCode(TrackType.SQL, language)
        )
    }
    var showSaveDialog by remember { mutableStateOf(false) }
    var projectTitle by remember { mutableStateOf("") }

    val currentCode = codeBuffers[selectedTrack] ?: ""

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.sandboxTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.sandboxSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = {
                        projectTitle = "${selectedTrack.title(language)} Sandbox"
                        showSaveDialog = true
                    },
                    modifier = Modifier.height(48.dp).testTag("sandbox_save_project_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.saveAsProject)
                }
            }

            // Track Switcher Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrackType.entries.forEach { track ->
                    val isSelected = track == selectedTrack
                    val accent = trackColor(track)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedTrack = track
                                onClearOutput()
                            }
                            .testTag("sandbox_track_${track.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = trackIcon(track),
                                contentDescription = null,
                                tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = track.title(language),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            InteractiveCodeEditor(
                code = currentCode,
                onCodeChange = { codeBuffers[selectedTrack] = it },
                track = selectedTrack,
                strings = strings,
                isRunning = isRunning,
                onRun = { onRunCode(selectedTrack, currentCode) },
                onReset = {
                    codeBuffers[selectedTrack] = defaultSandboxCode(selectedTrack, language)
                    onClearOutput()
                }
            )

            ExecutionOutputCard(
                result = executionResult,
                track = selectedTrack,
                strings = strings,
                onClear = onClearOutput
            )

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(strings.saveAsProject) },
            text = {
                OutlinedTextField(
                    value = projectTitle,
                    onValueChange = { projectTitle = it },
                    label = { Text(strings.projectTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sandbox_project_title_input")
                )
            },
            confirmButton = {
                Button(
                    enabled = projectTitle.isNotBlank() && !isSaving,
                    onClick = {
                        showSaveDialog = false
                        onSaveAsProject(
                            projectTitle.trim(),
                            selectedTrack,
                            currentCode,
                            executionResult?.output ?: ""
                        )
                    }
                ) {
                    Text(strings.saveProject)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
