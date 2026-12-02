package com.example.engine

import com.example.model.ExecutionResult
import kotlin.math.pow
import kotlin.math.roundToInt

class PythonInterpreter {

    private class ReturnSignal(val value: Any?) : RuntimeException()

    private data class PyFunction(
        val name: String,
        val params: List<String>,
        val body: List<Pair<Int, String>>
    )

    private val outputLines = mutableListOf<String>()
    private val functions = mutableMapOf<String, PyFunction>()
    private var stepCounter = 0
    private val maxSteps = 5000

    fun execute(source: String): ExecutionResult {
        outputLines.clear()
        functions.clear()
        stepCounter = 0

        return try {
            val lines = preprocessLines(source)
            val globalEnv = mutableMapOf<String, Any?>()
            executeBlock(lines, 0, lines.size, globalEnv)
            val text = if (outputLines.isEmpty()) "(No output printed)" else outputLines.joinToString("\n")
            ExecutionResult(isSuccess = true, output = text)
        } catch (e: Exception) {
            val partial = if (outputLines.isNotEmpty()) outputLines.joinToString("\n") + "\n\n" else ""
            ExecutionResult(
                isSuccess = false,
                output = partial + "PythonError: ${e.message ?: "Execution failed"}",
                errorMessage = e.message ?: "Execution failed"
            )
        }
    }

    private fun preprocessLines(source: String): List<Pair<Int, String>> {
        val result = mutableListOf<Pair<Int, String>>()
        source.lines().forEach { raw ->
            val strippedComment = stripComment(raw)
            if (strippedComment.isNotBlank()) {
                val expanded = strippedComment.replace("\t", "    ")
                val indent = expanded.indexOfFirst { !it.isWhitespace() }
                result.add(indent to expanded.trim())
            }
        }
        return result
    }

    private fun stripComment(line: String): String {
        var inSingle = false
        var inDouble = false
        var escaped = false
        for (i in line.indices) {
            val ch = line[i]
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\') {
                escaped = true
                continue
            }
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (ch == '#' && !inSingle && !inDouble) {
                return line.substring(0, i)
            }
        }
        return line
    }

    private fun tick() {
        stepCounter++
        if (stepCounter > maxSteps) {
            throw IllegalStateException("Execution limit reached (check for infinite loops).")
        }
    }

    private fun executeBlock(
        lines: List<Pair<Int, String>>,
        start: Int,
        end: Int,
        env: MutableMap<String, Any?>
    ) {
        var i = start
        while (i < end) {
            tick()
            val (indent, stmt) = lines[i]
            when {
                stmt.startsWith("def ") && stmt.endsWith(":") -> {
                    val header = stmt.removePrefix("def ").removeSuffix(":").trim()
                    val openParen = header.indexOf('(')
                    val closeParen = header.lastIndexOf(')')
                    if (openParen <= 0 || closeParen < openParen) {
                        throw IllegalArgumentException("Invalid function definition: $stmt")
                    }
                    val fnName = header.substring(0, openParen).trim()
                    val paramsRaw = header.substring(openParen + 1, closeParen).trim()
                    val params = if (paramsRaw.isEmpty()) emptyList() else splitArgs(paramsRaw).map { it.trim() }
                    val blockEnd = findBlockEnd(lines, i + 1, end, indent)
                    functions[fnName] = PyFunction(fnName, params, lines.subList(i + 1, blockEnd))
                    i = blockEnd
                }

                stmt.startsWith("if ") && stmt.endsWith(":") -> {
                    val branches = mutableListOf<Pair<String?, Pair<Int, Int>>>()
                    var curIdx = i
                    var doneIf = false
                    while (curIdx < end && !doneIf) {
                        val (bIndent, bStmt) = lines[curIdx]
                        if (bIndent != indent) break
                        when {
                            curIdx == i && bStmt.startsWith("if ") && bStmt.endsWith(":") -> {
                                val cond = bStmt.removePrefix("if ").removeSuffix(":").trim()
                                val bEnd = findBlockEnd(lines, curIdx + 1, end, indent)
                                branches.add(cond to (curIdx + 1 to bEnd))
                                curIdx = bEnd
                            }
                            bStmt.startsWith("elif ") && bStmt.endsWith(":") -> {
                                val cond = bStmt.removePrefix("elif ").removeSuffix(":").trim()
                                val bEnd = findBlockEnd(lines, curIdx + 1, end, indent)
                                branches.add(cond to (curIdx + 1 to bEnd))
                                curIdx = bEnd
                            }
                            bStmt == "else:" -> {
                                val bEnd = findBlockEnd(lines, curIdx + 1, end, indent)
                                branches.add(null to (curIdx + 1 to bEnd))
                                curIdx = bEnd
                                doneIf = true
                            }
                            else -> doneIf = true
                        }
                    }
                    for ((cond, range) in branches) {
                        if (cond == null || isTruthy(evalExpr(cond, env))) {
                            executeBlock(lines, range.first, range.second, env)
                            break
                        }
                    }
                    i = curIdx
                }

                stmt.startsWith("for ") && stmt.endsWith(":") -> {
                    val header = stmt.removePrefix("for ").removeSuffix(":").trim()
                    val inIdx = header.indexOf(" in ")
                    if (inIdx <= 0) throw IllegalArgumentException("Invalid for loop: $stmt")
                    val varName = header.substring(0, inIdx).trim()
                    val iterableExpr = header.substring(inIdx + 4).trim()
                    val blockEnd = findBlockEnd(lines, i + 1, end, indent)
                    val iterable = toIterable(evalExpr(iterableExpr, env))
                    for (item in iterable) {
                        tick()
                        env[varName] = item
                        executeBlock(lines, i + 1, blockEnd, env)
                    }
                    i = blockEnd
                }

                stmt.startsWith("while ") && stmt.endsWith(":") -> {
                    val condExpr = stmt.removePrefix("while ").removeSuffix(":").trim()
                    val blockEnd = findBlockEnd(lines, i + 1, end, indent)
                    while (isTruthy(evalExpr(condExpr, env))) {
                        tick()
                        executeBlock(lines, i + 1, blockEnd, env)
                    }
                    i = blockEnd
                }

                stmt == "return" || stmt.startsWith("return ") -> {
                    val expr = stmt.removePrefix("return").trim()
                    val value = if (expr.isEmpty()) null else evalExpr(expr, env)
                    throw ReturnSignal(value)
                }

                else -> {
                    executeStatement(stmt, env)
                    i++
                }
            }
        }
    }

    private fun findBlockEnd(
        lines: List<Pair<Int, String>>,
        start: Int,
        end: Int,
        parentIndent: Int
    ): Int {
        var idx = start
        while (idx < end && lines[idx].first > parentIndent) {
            idx++
        }
        if (idx == start) {
            throw IllegalArgumentException("Expected indented block after control statement.")
        }
        return idx
    }

    private fun executeStatement(stmt: String, env: MutableMap<String, Any?>) {
        // Handle +=, -=, *=
        for (op in listOf("+=", "-=", "*=")) {
            val opIdx = findTopLevelToken(stmt, op)
            if (opIdx > 0) {
                val target = stmt.substring(0, opIdx).trim()
                val rhs = evalExpr(stmt.substring(opIdx + op.length).trim(), env)
                val current = env[target] ?: throw IllegalArgumentException("Undefined variable '$target'")
                env[target] = when (op) {
                    "+=" -> applyAdd(current, rhs)
                    "-=" -> applySub(current, rhs)
                    "*=" -> applyMul(current, rhs)
                    else -> current
                }
                return
            }
        }

        // Assignment `name = expr` or `dict["k"] = expr`
        val eqIdx = findAssignmentEquals(stmt)
        if (eqIdx > 0) {
            val lhs = stmt.substring(0, eqIdx).trim()
            val rhsVal = evalExpr(stmt.substring(eqIdx + 1).trim(), env)
            if (lhs.contains("[") && lhs.endsWith("]")) {
                val bracket = lhs.indexOf('[')
                val targetName = lhs.substring(0, bracket).trim()
                val keyExpr = lhs.substring(bracket + 1, lhs.length - 1).trim()
                val key = evalExpr(keyExpr, env)
                val container = env[targetName]
                @Suppress("UNCHECKED_CAST")
                when (container) {
                    is MutableMap<*, *> -> (container as MutableMap<Any?, Any?>)[key] = rhsVal
                    is MutableList<*> -> {
                        val idx = (key as Number).toInt()
                        (container as MutableList<Any?>)[idx] = rhsVal
                    }
                    else -> throw IllegalArgumentException("Cannot assign by index to '$targetName'")
                }
            } else {
                env[lhs] = rhsVal
            }
            return
        }

        // Expression statement (e.g. print(...), list.append(...))
        evalExpr(stmt, env)
    }

    private fun findAssignmentEquals(s: String): Int {
        var inSingle = false
        var inDouble = false
        var depth = 0
        for (i in s.indices) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                    '=' -> if (depth == 0) {
                        val prev = s.getOrNull(i - 1)
                        val next = s.getOrNull(i + 1)
                        if (prev !in listOf('=', '!', '<', '>') && next != '=') {
                            return i
                        }
                    }
                }
            }
        }
        return -1
    }

    private fun evalExpr(raw: String, env: MutableMap<String, Any?>): Any? {
        val expr = raw.trim()
        if (expr.isEmpty()) return null

        // Strip matching outer parentheses
        if (expr.startsWith("(") && expr.endsWith(")") && matchingParenIndex(expr, 0) == expr.length - 1) {
            return evalExpr(expr.substring(1, expr.length - 1), env)
        }

        // Boolean operators: or, and
        findTopLevelKeyword(expr, "or")?.let { idx ->
            val left = evalExpr(expr.substring(0, idx), env)
            return if (isTruthy(left)) left else evalExpr(expr.substring(idx + 4), env)
        }
        findTopLevelKeyword(expr, "and")?.let { idx ->
            val left = evalExpr(expr.substring(0, idx), env)
            return if (!isTruthy(left)) left else evalExpr(expr.substring(idx + 5), env)
        }
        if (expr.startsWith("not ")) {
            return !isTruthy(evalExpr(expr.substring(4), env))
        }

        // Comparisons
        for (op in listOf("==", "!=", "<=", ">=", "<", ">")) {
            val idx = findTopLevelToken(expr, op)
            if (idx > 0) {
                val left = evalExpr(expr.substring(0, idx), env)
                val right = evalExpr(expr.substring(idx + op.length), env)
                return compareValues(left, right, op)
            }
        }
        findTopLevelKeyword(expr, "in")?.let { idx ->
            val left = evalExpr(expr.substring(0, idx), env)
            val right = evalExpr(expr.substring(idx + 4), env)
            return when (right) {
                is List<*> -> right.contains(left)
                is Map<*, *> -> right.containsKey(left)
                is String -> right.contains(pyToString(left))
                else -> false
            }
        }

        // Additive (+, -) from right to left at top level
        val addIdx = findLastTopLevelAdditive(expr)
        if (addIdx > 0) {
            val op = expr[addIdx]
            val left = evalExpr(expr.substring(0, addIdx), env)
            val right = evalExpr(expr.substring(addIdx + 1), env)
            return if (op == '+') applyAdd(left, right) else applySub(left, right)
        }

        // Multiplicative (*, //, /, %)
        val mulMatch = findLastTopLevelMultiplicative(expr)
        if (mulMatch != null) {
            val (idx, op) = mulMatch
            val left = evalExpr(expr.substring(0, idx), env)
            val right = evalExpr(expr.substring(idx + op.length), env)
            return applyMulOp(left, right, op)
        }

        // Power **
        val powIdx = findTopLevelToken(expr, "**")
        if (powIdx > 0) {
            val left = toDouble(evalExpr(expr.substring(0, powIdx), env))
            val right = toDouble(evalExpr(expr.substring(powIdx + 2), env))
            val res = left.pow(right)
            return if (res % 1.0 == 0.0) res.toLong() else res
        }

        // Unary minus
        if (expr.startsWith("-")) {
            val v = evalExpr(expr.substring(1), env)
            return when (v) {
                is Long -> -v
                is Double -> -v
                else -> throw IllegalArgumentException("Cannot negate '$v'")
            }
        }

        // Literals
        if (expr == "True") return true
        if (expr == "False") return false
        if (expr == "None") return null

        // F-string
        if ((expr.startsWith("f\"") && expr.endsWith("\"")) || (expr.startsWith("f'") && expr.endsWith("'"))) {
            val inner = expr.substring(2, expr.length - 1)
            return evalFString(inner, env)
        }

        // String literal
        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) {
            return expr.substring(1, expr.length - 1)
                .replace("\\n", "\n")
                .replace("\\t", "\t")
        }

        // List literal
        if (expr.startsWith("[") && expr.endsWith("]") && matchingBracketIndex(expr, 0, '[', ']') == expr.length - 1) {
            val inner = expr.substring(1, expr.length - 1).trim()
            if (inner.isEmpty()) return mutableListOf<Any?>()
            return splitArgs(inner).map { evalExpr(it, env) }.toMutableList()
        }

        // Dict literal
        if (expr.startsWith("{") && expr.endsWith("}") && matchingBracketIndex(expr, 0, '{', '}') == expr.length - 1) {
            val inner = expr.substring(1, expr.length - 1).trim()
            val map = linkedMapOf<Any?, Any?>()
            if (inner.isNotEmpty()) {
                for (entry in splitArgs(inner)) {
                    val colon = findTopLevelToken(entry, ":")
                    if (colon <= 0) throw IllegalArgumentException("Invalid dict entry: $entry")
                    val k = evalExpr(entry.substring(0, colon), env)
                    val v = evalExpr(entry.substring(colon + 1), env)
                    map[k] = v
                }
            }
            return map
        }

        // Numbers
        expr.toLongOrNull()?.let { return it }
        expr.toDoubleOrNull()?.let { return it }

        // Method call or attribute access or function call or indexing
        val dotIdx = findLastTopLevelDotOutsideCalls(expr)
        if (dotIdx > 0) {
            val receiver = evalExpr(expr.substring(0, dotIdx), env)
            val member = expr.substring(dotIdx + 1).trim()
            return evalMemberCall(receiver, member, env)
        }

        // Indexing e.g. arr[0]
        if (expr.endsWith("]")) {
            val openIdx = findMatchingOpenBracket(expr, expr.length - 1, '[', ']')
            if (openIdx > 0) {
                val target = evalExpr(expr.substring(0, openIdx), env)
                val indexVal = evalExpr(expr.substring(openIdx + 1, expr.length - 1), env)
                return when (target) {
                    is List<*> -> {
                        val rawIdx = (indexVal as Number).toInt()
                        val realIdx = if (rawIdx < 0) target.size + rawIdx else rawIdx
                        target[realIdx]
                    }
                    is Map<*, *> -> target[indexVal]
                    is String -> {
                        val rawIdx = (indexVal as Number).toInt()
                        val realIdx = if (rawIdx < 0) target.length + rawIdx else rawIdx
                        target[realIdx].toString()
                    }
                    else -> throw IllegalArgumentException("Object is not subscriptable")
                }
            }
        }

        // Function call e.g. print(...)
        if (expr.endsWith(")")) {
            val openIdx = findMatchingOpenBracket(expr, expr.length - 1, '(', ')')
            if (openIdx > 0) {
                val fnName = expr.substring(0, openIdx).trim()
                val argsText = expr.substring(openIdx + 1, expr.length - 1).trim()
                val args = if (argsText.isEmpty()) emptyList() else splitArgs(argsText).map { evalExpr(it, env) }
                return callFunction(fnName, args)
            }
        }

        // Variable lookup
        if (env.containsKey(expr)) return env[expr]
        throw IllegalArgumentException("Name '$expr' is not defined")
    }

    private fun evalFString(inner: String, env: MutableMap<String, Any?>): String {
        val sb = StringBuilder()
        var i = 0
        while (i < inner.length) {
            if (inner[i] == '{') {
                val close = inner.indexOf('}', i + 1)
                if (close > i) {
                    val code = inner.substring(i + 1, close)
                    sb.append(pyToString(evalExpr(code, env)))
                    i = close + 1
                    continue
                }
            }
            sb.append(inner[i])
            i++
        }
        return sb.toString()
    }

    private fun evalMemberCall(receiver: Any?, member: String, env: MutableMap<String, Any?>): Any? {
        if (!member.endsWith(")")) throw IllegalArgumentException("Unsupported attribute: .$member")
        val openIdx = member.indexOf('(')
        val name = member.substring(0, openIdx).trim()
        val argsRaw = member.substring(openIdx + 1, member.length - 1).trim()
        val args = if (argsRaw.isEmpty()) emptyList() else splitArgs(argsRaw).map { evalExpr(it, env) }

        return when (receiver) {
            is MutableList<*> -> {
                @Suppress("UNCHECKED_CAST")
                val list = receiver as MutableList<Any?>
                when (name) {
                    "append" -> { list.add(args.firstOrNull()); null }
                    "pop" -> if (list.isNotEmpty()) list.removeAt(list.lastIndex) else null
                    else -> throw IllegalArgumentException("List has no method '$name'")
                }
            }
            is String -> when (name) {
                "upper" -> receiver.uppercase()
                "lower" -> receiver.lowercase()
                "strip" -> receiver.trim()
                "split" -> {
                    val sep = args.firstOrNull()?.toString() ?: " "
                    receiver.split(sep).toMutableList()
                }
                "replace" -> receiver.replace(args[0].toString(), args[1].toString())
                else -> throw IllegalArgumentException("String has no method '$name'")
            }
            is Map<*, *> -> when (name) {
                "get" -> receiver[args.firstOrNull()] ?: args.getOrNull(1)
                "keys" -> receiver.keys.toMutableList()
                "values" -> receiver.values.toMutableList()
                else -> throw IllegalArgumentException("Dict has no method '$name'")
            }
            else -> throw IllegalArgumentException("Cannot call '.$name()' on $receiver")
        }
    }

    private fun callFunction(name: String, args: List<Any?>): Any? {
        return when (name) {
            "print" -> {
                outputLines.add(args.joinToString(" ") { pyToString(it) })
                null
            }
            "len" -> when (val x = args.firstOrNull()) {
                is String -> x.length.toLong()
                is Collection<*> -> x.size.toLong()
                is Map<*, *> -> x.size.toLong()
                else -> throw IllegalArgumentException("len() unsupported on $x")
            }
            "range" -> {
                when (args.size) {
                    1 -> (0L until (args[0] as Number).toLong()).toMutableList()
                    2 -> ((args[0] as Number).toLong() until (args[1] as Number).toLong()).toMutableList()
                    3 -> {
                        val start = (args[0] as Number).toLong()
                        val end = (args[1] as Number).toLong()
                        val step = (args[2] as Number).toLong()
                        val res = mutableListOf<Long>()
                        var cur = start
                        while ((step > 0 && cur < end) || (step < 0 && cur > end)) {
                            res.add(cur)
                            cur += step
                        }
                        res
                    }
                    else -> throw IllegalArgumentException("range() expects 1 to 3 arguments")
                }
            }
            "sum" -> {
                val list = toIterable(args.firstOrNull())
                var hasDouble = false
                var total = 0.0
                for (item in list) {
                    if (item is Double) hasDouble = true
                    total += toDouble(item)
                }
                if (hasDouble) total else total.toLong()
            }
            "min" -> {
                val list = if (args.size == 1 && args[0] is Iterable<*>) toIterable(args[0]) else args
                list.minByOrNull { toDouble(it) }
            }
            "max" -> {
                val list = if (args.size == 1 && args[0] is Iterable<*>) toIterable(args[0]) else args
                list.maxByOrNull { toDouble(it) }
            }
            "int" -> when (val v = args.firstOrNull()) {
                is Number -> v.toLong()
                is String -> v.trim().toLong()
                is Boolean -> if (v) 1L else 0L
                else -> throw IllegalArgumentException("Cannot convert $v to int")
            }
            "float" -> when (val v = args.firstOrNull()) {
                is Number -> v.toDouble()
                is String -> v.trim().toDouble()
                else -> throw IllegalArgumentException("Cannot convert $v to float")
            }
            "str" -> pyToString(args.firstOrNull())
            "abs" -> {
                val v = args.firstOrNull()
                if (v is Double) kotlin.math.abs(v) else kotlin.math.abs((v as Number).toLong())
            }
            "round" -> {
                val v = toDouble(args.firstOrNull())
                val digits = (args.getOrNull(1) as? Number)?.toInt() ?: 0
                if (digits == 0) v.roundToInt().toLong()
                else {
                    val factor = 10.0.pow(digits)
                    kotlin.math.round(v * factor) / factor
                }
            }
            "sorted" -> toIterable(args.firstOrNull()).sortedBy { toDouble(it) }.toMutableList()
            "type" -> when (args.firstOrNull()) {
                is Long -> "<class 'int'>"
                is Double -> "<class 'float'>"
                is String -> "<class 'str'>"
                is Boolean -> "<class 'bool'>"
                is List<*> -> "<class 'list'>"
                is Map<*, *> -> "<class 'dict'>"
                null -> "<class 'NoneType'>"
                else -> "<class 'object'>"
            }
            else -> {
                val fn = functions[name] ?: throw IllegalArgumentException("Function '$name' is not defined")
                val localEnv = mutableMapOf<String, Any?>()
                fn.params.forEachIndexed { index, param ->
                    localEnv[param] = args.getOrNull(index)
                }
                try {
                    executeBlock(fn.body, 0, fn.body.size, localEnv)
                    null
                } catch (ret: ReturnSignal) {
                    ret.value
                }
            }
        }
    }

    private fun applyAdd(a: Any?, b: Any?): Any {
        if (a is String || b is String) return pyToString(a) + pyToString(b)
        if (a is List<*> && b is List<*>) return (a + b).toMutableList()
        return if (a is Double || b is Double) toDouble(a) + toDouble(b)
        else (a as Number).toLong() + (b as Number).toLong()
    }

    private fun applySub(a: Any?, b: Any?): Any {
        return if (a is Double || b is Double) toDouble(a) - toDouble(b)
        else (a as Number).toLong() - (b as Number).toLong()
    }

    private fun applyMul(a: Any?, b: Any?): Any {
        if (a is String && b is Number) return a.repeat(b.toInt().coerceAtLeast(0))
        if (b is String && a is Number) return b.repeat(a.toInt().coerceAtLeast(0))
        return if (a is Double || b is Double) toDouble(a) * toDouble(b)
        else (a as Number).toLong() * (b as Number).toLong()
    }

    private fun applyMulOp(a: Any?, b: Any?, op: String): Any = when (op) {
        "*" -> applyMul(a, b)
        "/" -> toDouble(a) / toDouble(b)
        "//" -> (toDouble(a) / toDouble(b)).toLong()
        "%" -> (a as Number).toLong() % (b as Number).toLong()
        else -> throw IllegalArgumentException("Unknown operator $op")
    }

    private fun compareValues(a: Any?, b: Any?, op: String): Boolean {
        if (op == "==") return a == b || (a is Number && b is Number && toDouble(a) == toDouble(b))
        if (op == "!=") return !compareValues(a, b, "==")
        val cmp = when {
            a is Number && b is Number -> toDouble(a).compareTo(toDouble(b))
            a is String && b is String -> a.compareTo(b)
            else -> throw IllegalArgumentException("Cannot compare $a and $b")
        }
        return when (op) {
            "<" -> cmp < 0
            "<=" -> cmp <= 0
            ">" -> cmp > 0
            ">=" -> cmp >= 0
            else -> false
        }
    }

    private fun isTruthy(v: Any?): Boolean = when (v) {
        null -> false
        is Boolean -> v
        is Long -> v != 0L
        is Double -> v != 0.0
        is String -> v.isNotEmpty()
        is Collection<*> -> v.isNotEmpty()
        is Map<*, *> -> v.isNotEmpty()
        else -> true
    }

    private fun toDouble(v: Any?): Double = when (v) {
        is Number -> v.toDouble()
        is Boolean -> if (v) 1.0 else 0.0
        else -> throw IllegalArgumentException("Expected number, got $v")
    }

    private fun toIterable(v: Any?): List<Any?> = when (v) {
        is List<*> -> v
        is String -> v.map { it.toString() }
        is Map<*, *> -> v.keys.toList()
        else -> throw IllegalArgumentException("Object $v is not iterable")
    }

    private fun pyToString(v: Any?): String = when (v) {
        null -> "None"
        true -> "True"
        false -> "False"
        is List<*> -> "[${v.joinToString(", ") { pyToRepr(it) }}]"
        is Map<*, *> -> "{${v.entries.joinToString(", ") { "${pyToRepr(it.key)}: ${pyToRepr(it.value)}" }}}"
        else -> v.toString()
    }

    private fun pyToRepr(v: Any?): String = if (v is String) "'$v'" else pyToString(v)

    private fun splitArgs(s: String): List<String> {
        val result = mutableListOf<String>()
        var depth = 0
        var inSingle = false
        var inDouble = false
        var start = 0
        for (i in s.indices) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                    ',' -> if (depth == 0) {
                        result.add(s.substring(start, i).trim())
                        start = i + 1
                    }
                }
            }
        }
        if (start <= s.length) {
            val tail = s.substring(start).trim()
            if (tail.isNotEmpty()) result.add(tail)
        }
        return result
    }

    private fun findTopLevelToken(s: String, token: String): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i <= s.length - token.length) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                }
                if (depth == 0 && s.startsWith(token, i)) {
                    if (token == "*" && (s.getOrNull(i + 1) == '*' || s.getOrNull(i - 1) == '*')) {
                        i++
                        continue
                    }
                    return i
                }
            }
            i++
        }
        return -1
    }

    private fun findTopLevelKeyword(s: String, kw: String): Int? {
        val padded = " $kw "
        if (s.length < padded.length) return null
        var depth = 0
        var inSingle = false
        var inDouble = false
        for (i in 0..(s.length - padded.length)) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    '(', '[', '{' -> depth++
                    ')', ']', '}' -> depth--
                }
                if (depth == 0 && s.startsWith(padded, i)) return i
            }
        }
        return null
    }

    private fun findLastTopLevelAdditive(s: String): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        for (i in s.indices.reversed()) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    ')', ']', '}' -> depth++
                    '(', '[', '{' -> depth--
                    '+', '-' -> if (depth == 0 && i > 0) {
                        val prev = s.substring(0, i).trimEnd().lastOrNull()
                        if (prev != null && prev !in listOf('+', '-', '*', '/', '%', '(', '[', '{', ',', '=', '<', '>', '!')) {
                            return i
                        }
                    }
                }
            }
        }
        return -1
    }

    private fun findLastTopLevelMultiplicative(s: String): Pair<Int, String>? {
        var depth = 0
        var inSingle = false
        var inDouble = false
        var i = s.length - 1
        while (i >= 1) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    ')', ']', '}' -> depth++
                    '(', '[', '{' -> depth--
                }
                if (depth == 0) {
                    if (i >= 2 && s[i] == '/' && s[i - 1] == '/') return (i - 1) to "//"
                    if (ch == '*' && s[i - 1] != '*' && s.getOrNull(i + 1) != '*') return i to "*"
                    if (ch == '/' && s[i - 1] != '/') return i to "/"
                    if (ch == '%') return i to "%"
                }
            }
            i--
        }
        return null
    }

    private fun findLastTopLevelDotOutsideCalls(s: String): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        for (i in s.indices.reversed()) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                when (ch) {
                    ')', ']', '}' -> depth++
                    '(', '[', '{' -> depth--
                    '.' -> if (depth == 0) {
                        val before = s.substring(0, i)
                        if (before.toLongOrNull() == null) return i
                    }
                }
            }
        }
        return -1
    }

    private fun matchingParenIndex(s: String, openIdx: Int): Int =
        matchingBracketIndex(s, openIdx, '(', ')')

    private fun matchingBracketIndex(s: String, openIdx: Int, open: Char, close: Char): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        for (i in openIdx until s.length) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                if (ch == open) depth++
                else if (ch == close) {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun findMatchingOpenBracket(s: String, closeIdx: Int, open: Char, close: Char): Int {
        var depth = 0
        var inSingle = false
        var inDouble = false
        for (i in closeIdx downTo 0) {
            val ch = s[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble) {
                if (ch == close) depth++
                else if (ch == open) {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }
}
