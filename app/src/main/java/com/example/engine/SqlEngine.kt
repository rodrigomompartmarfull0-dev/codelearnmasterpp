package com.example.engine

import android.database.sqlite.SQLiteDatabase
import com.example.model.ExecutionResult
import com.example.model.SqlTableResult

class SqlEngine {

    fun execute(sqlScript: String): ExecutionResult {
        val db = SQLiteDatabase.create(null)
        return try {
            seedSampleDatabase(db)
            val statements = splitSqlStatements(sqlScript)
            if (statements.isEmpty()) {
                return ExecutionResult(
                    isSuccess = false,
                    output = "SQL Error: Please enter a SQL query.",
                    errorMessage = "Empty query"
                )
            }

            var lastTable: SqlTableResult? = null
            val logLines = mutableListOf<String>()

            for (stmt in statements) {
                val upper = stmt.trimStart().uppercase()
                if (upper.startsWith("SELECT") || upper.startsWith("PRAGMA") || upper.startsWith("WITH")) {
                    db.rawQuery(stmt, null).use { cursor ->
                        val cols = cursor.columnNames.toList()
                        val rows = mutableListOf<List<String>>()
                        while (cursor.moveToNext()) {
                            val row = cols.indices.map { idx -> cursor.getString(idx) ?: "NULL" }
                            rows.add(row)
                        }
                        val table = SqlTableResult(
                            columns = cols,
                            rows = rows,
                            message = "${rows.size} row(s)"
                        )
                        lastTable = table
                        logLines.add(formatAsciiTable(cols, rows))
                    }
                } else {
                    db.execSQL(stmt)
                    logLines.add("OK: ${stmt.take(60)}")
                }
            }

            ExecutionResult(
                isSuccess = true,
                output = logLines.joinToString("\n\n"),
                sqlTable = lastTable
            )
        } catch (e: Exception) {
            ExecutionResult(
                isSuccess = false,
                output = "SQLite Error: ${e.message ?: "Invalid SQL syntax"}",
                errorMessage = e.message ?: "Invalid SQL syntax"
            )
        } finally {
            db.close()
        }
    }

    private fun seedSampleDatabase(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE students (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                country TEXT NOT NULL,
                track TEXT NOT NULL,
                xp INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO students (id, name, country, track, xp) VALUES
            (1, 'Elena', 'Spain', 'Python', 420),
            (2, 'Marcus', 'France', 'SQL', 690),
            (3, 'Ivan', 'Russia', 'Linux', 510),
            (4, 'Sofia', 'Mexico', 'HTML', 350),
            (5, 'Lucas', 'USA', 'Python', 780),
            (6, 'Chloe', 'France', 'SQL', 610);
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE courses (
                id INTEGER PRIMARY KEY,
                title TEXT NOT NULL,
                track TEXT NOT NULL,
                lessons_count INTEGER NOT NULL,
                difficulty TEXT NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO courses (id, title, track, lessons_count, difficulty) VALUES
            (1, 'Python Basics', 'Python', 4, 'Beginner'),
            (2, 'Linux Terminal', 'Linux', 4, 'Beginner'),
            (3, 'HTML & CSS Studio', 'HTML', 4, 'Beginner'),
            (4, 'SQL Mastery', 'SQL', 4, 'Intermediate');
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE enrollments (
                id INTEGER PRIMARY KEY,
                student_id INTEGER NOT NULL,
                course_id INTEGER NOT NULL,
                progress_pct INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO enrollments (id, student_id, course_id, progress_pct) VALUES
            (1, 1, 1, 100),
            (2, 1, 2, 75),
            (3, 2, 4, 90),
            (4, 3, 2, 100),
            (5, 4, 3, 80),
            (6, 5, 1, 100);
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE orders (
                id INTEGER PRIMARY KEY,
                customer TEXT NOT NULL,
                product TEXT NOT NULL,
                category TEXT NOT NULL,
                price REAL NOT NULL,
                quantity INTEGER NOT NULL
            );
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO orders (id, customer, product, category, price, quantity) VALUES
            (1, 'Elena', 'Mechanical Keyboard', 'Hardware', 89.50, 1),
            (2, 'Marcus', 'Python Handbook', 'Books', 29.00, 2),
            (3, 'Ivan', 'USB-C Hub', 'Hardware', 45.00, 1),
            (4, 'Sofia', 'CSS Grid Poster', 'Merch', 18.00, 3),
            (5, 'Lucas', 'SQL Pocket Guide', 'Books', 24.50, 1);
            """.trimIndent()
        )
    }

    private fun splitSqlStatements(script: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inSingle = false
        var i = 0
        while (i < script.length) {
            val ch = script[i]
            if (ch == '\'') {
                inSingle = !inSingle
                sb.append(ch)
                i++
            } else if (!inSingle && ch == '-' && i + 1 < script.length && script[i + 1] == '-') {
                while (i < script.length && script[i] != '\n') {
                    i++
                }
            } else if (ch == ';' && !inSingle) {
                val trimmed = sb.toString().trim()
                if (trimmed.isNotEmpty()) {
                    result.add(trimmed)
                }
                sb.clear()
                i++
            } else {
                sb.append(ch)
                i++
            }
        }
        val tail = sb.toString().trim()
        if (tail.isNotEmpty()) {
            result.add(tail)
        }
        return result
    }

    private fun formatAsciiTable(cols: List<String>, rows: List<List<String>>): String {
        if (cols.isEmpty()) return ""
        val widths = cols.mapIndexed { idx, col ->
            val maxRow = rows.maxOfOrNull { it.getOrElse(idx) { "" }.length } ?: 0
            maxOf(col.length, maxRow).coerceAtMost(28)
        }
        val header = cols.mapIndexed { idx, c -> c.padEnd(widths[idx]) }.joinToString(" | ")
        val sep = widths.joinToString("-+-") { "-".repeat(it) }
        val body = rows.joinToString("\n") { row ->
            row.mapIndexed { idx, cell -> cell.take(28).padEnd(widths[idx]) }.joinToString(" | ")
        }
        return if (body.isEmpty()) "$header\n$sep\n(0 rows)" else "$header\n$sep\n$body"
    }
}
