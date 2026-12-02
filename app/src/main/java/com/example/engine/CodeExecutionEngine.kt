package com.example.engine

import com.example.model.ExecutionResult
import com.example.model.TrackType

class CodeExecutionEngine {
    private val python = PythonInterpreter()
    private val linux = LinuxShellSimulator()
    private val sql = SqlEngine()

    fun execute(track: TrackType, code: String): ExecutionResult {
        return when (track) {
            TrackType.PYTHON -> python.execute(code)
            TrackType.LINUX -> linux.executeScript(code)
            TrackType.HTML -> executeHtml(code)
            TrackType.SQL -> sql.execute(code)
        }
    }

    private fun executeHtml(rawHtml: String): ExecutionResult {
        val trimmed = rawHtml.trim()
        if (trimmed.isEmpty()) {
            return ExecutionResult(
                isSuccess = false,
                output = "HTML Error: Write at least one HTML tag to preview.",
                errorMessage = "Empty HTML"
            )
        }
        val wrapped = if (trimmed.contains("<html", ignoreCase = true)) {
            trimmed
        } else {
            """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <style>
                body { font-family: system-ui, -apple-system, sans-serif; padding: 16px; margin: 0; color: #0f172a; background: #ffffff; line-height: 1.5; }
                h1, h2, h3 { margin-top: 0; }
                button { cursor: pointer; }
              </style>
            </head>
            <body>
            $trimmed
            </body>
            </html>
            """.trimIndent()
        }
        return ExecutionResult(
            isSuccess = true,
            output = "HTML rendered (${trimmed.length} chars)",
            htmlPreview = wrapped
        )
    }
}
