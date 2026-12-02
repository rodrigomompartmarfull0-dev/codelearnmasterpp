package com.example

import com.example.data.CurriculumLessons
import com.example.data.CurriculumProjects
import com.example.engine.CodeExecutionEngine
import com.example.model.TrackType
import org.junit.Assert.assertTrue
import org.junit.Test

class CodeEnginesTest {

    private val engine = CodeExecutionEngine()

    @Test
    fun `all Python, Linux, and HTML lesson solutions execute and pass validators`() {
        val jvmLessons = CurriculumLessons.allLessons.filter { it.track != TrackType.SQL }
        for (lesson in jvmLessons) {
            val result = engine.execute(lesson.track, lesson.solutionCode)
            assertTrue(
                "Lesson ${lesson.id} execution failed: ${result.output}",
                result.isSuccess
            )
            assertTrue(
                "Lesson ${lesson.id} validator failed on output: ${result.output}",
                lesson.validator(result, lesson.solutionCode)
            )
        }
    }

    @Test
    fun `all Python, Linux, and HTML guided project templates execute cleanly`() {
        val jvmTemplates = CurriculumProjects.templates.filter { it.track != TrackType.SQL }
        for (template in jvmTemplates) {
            val result = engine.execute(template.track, template.starterCode)
            assertTrue(
                "Template ${template.id} execution failed: ${result.output}",
                result.isSuccess
            )
        }
    }

    @Test
    fun `python loops and functions execute accurately`() {
        val code = """
            def square(n):
                return n * n
            total = 0
            for i in range(1, 5):
                total += square(i)
            print(total)
        """.trimIndent()
        val result = engine.execute(TrackType.PYTHON, code)
        assertTrue(result.isSuccess)
        assertTrue(result.output.contains("30"))
    }

    @Test
    fun `linux handles quoted redirection, pipes, and combined grep flags`() {
        val script = """
            echo "<div>Hi | Live</div>" > page.html
            cat page.html
            grep -in error logs/server.log
        """.trimIndent()
        val result = engine.execute(TrackType.LINUX, script)
        assertTrue(result.isSuccess)
        assertTrue(result.output.contains("<div>Hi | Live</div>"))
        assertTrue(result.output.contains("4:"))
        assertTrue(result.output.contains("Database connection timeout"))
    }
}
