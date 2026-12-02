package com.example.engine

import com.example.model.ExecutionResult

class LinuxShellSimulator {

    private sealed class FsNode(val name: String, var permissions: String) {
        class Dir(
            name: String,
            permissions: String = "drwxr-xr-x",
            val children: MutableMap<String, FsNode> = linkedMapOf()
        ) : FsNode(name, permissions)

        class File(
            name: String,
            var content: String = "",
            permissions: String = "-rw-r--r--"
        ) : FsNode(name, permissions)
    }

    private val root = FsNode.Dir("/")
    private var currentPath = mutableListOf("home", "learner")

    init {
        resetFilesystem()
    }

    fun resetFilesystem() {
        root.children.clear()
        currentPath = mutableListOf("home", "learner")

        val home = FsNode.Dir("home")
        val learner = FsNode.Dir("learner")
        val projects = FsNode.Dir("projects")
        val logs = FsNode.Dir("logs")
        val scripts = FsNode.Dir("scripts")

        learner.children["README.txt"] = FsNode.File(
            "README.txt",
            "Welcome to CodeLearnMaster Linux Shell!\nPractice pwd, ls, cd, mkdir, cat, grep, and pipes."
        )
        learner.children["notes.md"] = FsNode.File(
            "notes.md",
            "# Linux Notes\n- Use ls -la to inspect hidden files\n- Use grep ERROR logs/server.log"
        )
        learner.children[".bashrc"] = FsNode.File(
            ".bashrc",
            "export PATH=\$PATH:/usr/local/bin\nalias ll='ls -la'"
        )
        logs.children["server.log"] = FsNode.File(
            "server.log",
            listOf(
                "2026-12-02 08:00:01 INFO Server started on port 8080",
                "2026-12-02 08:05:14 INFO User learner authenticated",
                "2026-12-02 08:11:22 WARN Disk usage at 78%",
                "2026-12-02 08:14:09 ERROR Database connection timeout",
                "2026-12-02 08:15:00 INFO Retry connection succeeded",
                "2026-12-02 08:22:47 ERROR Failed to parse config.json"
            ).joinToString("\n")
        )
        scripts.children["deploy.sh"] = FsNode.File(
            "deploy.sh",
            "#!/bin/bash\necho \"Deploying app...\"\nls -la",
            permissions = "-rw-r--r--"
        )
        projects.children["app.py"] = FsNode.File(
            "app.py",
            "print('Hello from Linux workspace!')"
        )

        learner.children["projects"] = projects
        learner.children["logs"] = logs
        learner.children["scripts"] = scripts
        home.children["learner"] = learner
        root.children["home"] = home
    }

    fun executeScript(script: String): ExecutionResult {
        resetFilesystem()
        val outputs = mutableListOf<String>()
        var hasError = false

        val lines = script.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }

        for (line in lines) {
            val promptPath = if (currentPath == listOf("home", "learner")) "~" else "/" + currentPath.joinToString("/")
            outputs.add("learner@codelearn:$promptPath\$ $line")
            val (out, err) = runSingleLine(line)
            if (out.isNotEmpty()) outputs.add(out)
            if (err) hasError = true
        }

        val combined = if (outputs.isEmpty()) "learner@codelearn:~\$ " else outputs.joinToString("\n")
        return ExecutionResult(
            isSuccess = !hasError,
            output = combined,
            errorMessage = if (hasError) combined else null
        )
    }

    private fun runSingleLine(line: String): Pair<String, Boolean> {
        val redir = findUnquotedRedirection(line)
        val cmdPart = redir?.first ?: line
        val redirFile = redir?.second
        val isAppend = redir?.third ?: false

        val pipeSegments = splitUnquotedPipes(cmdPart)
        var pipedInput: String? = null

        for (segment in pipeSegments) {
            val (out, err) = runCommand(segment, pipedInput)
            if (err) return out to true
            pipedInput = out
        }

        val finalOutput = pipedInput ?: ""
        if (redirFile != null) {
            val resolved = resolvePath(redirFile)
            val parent = getDirAt(resolved.dropLast(1))
                ?: return "bash: $redirFile: No such file or directory" to true
            val fileName = resolved.lastOrNull() ?: return "bash: invalid file name" to true
            val existing = parent.children[fileName]
            if (existing is FsNode.Dir) return "bash: $redirFile: Is a directory" to true
            val fileNode = (existing as? FsNode.File) ?: FsNode.File(fileName)
            fileNode.content = if (isAppend && fileNode.content.isNotEmpty()) {
                fileNode.content + "\n" + finalOutput
            } else {
                finalOutput
            }
            parent.children[fileName] = fileNode
            return "" to false
        }

        return finalOutput to false
    }

    private fun findUnquotedRedirection(line: String): Triple<String, String, Boolean>? {
        var inSingle = false
        var inDouble = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '\'' && !inDouble) inSingle = !inSingle
            else if (ch == '"' && !inSingle) inDouble = !inDouble
            else if (!inSingle && !inDouble && ch == '>') {
                val isAppend = i + 1 < line.length && line[i + 1] == '>'
                val cmdPart = line.substring(0, i).trim()
                val fileStart = if (isAppend) i + 2 else i + 1
                val redirFile = line.substring(fileStart).trim().trim('"', '\'')
                if (cmdPart.isNotEmpty() && redirFile.isNotEmpty()) {
                    return Triple(cmdPart, redirFile, isAppend)
                }
            }
            i++
        }
        return null
    }

    private fun splitUnquotedPipes(cmd: String): List<String> {
        val parts = mutableListOf<String>()
        val sb = StringBuilder()
        var inSingle = false
        var inDouble = false
        for (ch in cmd) {
            when {
                ch == '\'' && !inDouble -> {
                    inSingle = !inSingle
                    sb.append(ch)
                }
                ch == '"' && !inSingle -> {
                    inDouble = !inDouble
                    sb.append(ch)
                }
                ch == '|' && !inSingle && !inDouble -> {
                    val seg = sb.toString().trim()
                    if (seg.isNotEmpty()) parts.add(seg)
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        val tail = sb.toString().trim()
        if (tail.isNotEmpty()) parts.add(tail)
        return parts
    }

    private fun runCommand(rawCmd: String, stdin: String?): Pair<String, Boolean> {
        val tokens = tokenize(rawCmd)
        if (tokens.isEmpty()) return "" to false
        val cmd = tokens[0]
        val args = tokens.drop(1)

        return when (cmd) {
            "pwd" -> ("/" + currentPath.joinToString("/")) to false
            "whoami" -> "learner" to false
            "hostname" -> "codelearn-vm" to false
            "uname" -> "Linux codelearn-vm 6.8.0 x86_64 GNU/Linux" to false
            "clear" -> "" to false
            "help" -> (
                "Available commands: pwd, ls, cd, mkdir, touch, cat, echo, grep, head, tail, wc, rm, cp, mv, chmod, whoami, uname"
            ) to false

            "echo" -> args.joinToString(" ") to false

            "ls" -> {
                val flags = args.filter { it.startsWith("-") }.joinToString("")
                val showHidden = flags.contains("a")
                val longFormat = flags.contains("l")
                val targetArg = args.firstOrNull { !it.startsWith("-") }
                val targetPath = if (targetArg == null) currentPath else resolvePath(targetArg)
                val node = getNodeAt(targetPath)
                    ?: return "ls: cannot access '${targetArg ?: ""}': No such file or directory" to true
                when (node) {
                    is FsNode.File -> (if (longFormat) "${node.permissions} 1 learner learner ${node.content.length} ${node.name}" else node.name) to false
                    is FsNode.Dir -> {
                        val entries = node.children.values
                            .filter { showHidden || !it.name.startsWith(".") }
                            .sortedBy { it.name }
                        val formatted = if (longFormat) {
                            entries.joinToString("\n") { child ->
                                val size = if (child is FsNode.File) child.content.length else 4096
                                "${child.permissions} 1 learner learner $size ${child.name}"
                            }
                        } else {
                            entries.joinToString("  ") { if (it is FsNode.Dir) "${it.name}/" else it.name }
                        }
                        formatted to false
                    }
                }
            }

            "cd" -> {
                val target = args.firstOrNull() ?: "~"
                val resolved = resolvePath(target)
                val node = getNodeAt(resolved)
                    ?: return "bash: cd: $target: No such file or directory" to true
                if (node !is FsNode.Dir) return "bash: cd: $target: Not a directory" to true
                currentPath = resolved.toMutableList()
                "" to false
            }

            "mkdir" -> {
                val paths = args.filter { !it.startsWith("-") }
                if (paths.isEmpty()) return "mkdir: missing operand" to true
                val recursive = args.any { it.contains("p") }
                for (p in paths) {
                    val resolved = resolvePath(p)
                    if (recursive) {
                        var cur = root
                        for (part in resolved) {
                            val next = cur.children[part]
                            if (next == null) {
                                val created = FsNode.Dir(part)
                                cur.children[part] = created
                                cur = created
                            } else if (next is FsNode.Dir) {
                                cur = next
                            } else {
                                return "mkdir: cannot create directory '$p': File exists" to true
                            }
                        }
                    } else {
                        val parent = getDirAt(resolved.dropLast(1))
                            ?: return "mkdir: cannot create directory '$p': No such file or directory" to true
                        val dirName = resolved.last()
                        if (parent.children.containsKey(dirName)) {
                            return "mkdir: cannot create directory '$p': File exists" to true
                        }
                        parent.children[dirName] = FsNode.Dir(dirName)
                    }
                }
                "" to false
            }

            "touch" -> {
                if (args.isEmpty()) return "touch: missing file operand" to true
                for (p in args) {
                    val resolved = resolvePath(p)
                    val parent = getDirAt(resolved.dropLast(1))
                        ?: return "touch: cannot touch '$p': No such file or directory" to true
                    val name = resolved.last()
                    if (!parent.children.containsKey(name)) {
                        parent.children[name] = FsNode.File(name, "")
                    }
                }
                "" to false
            }

            "cat" -> {
                if (args.isEmpty()) return (stdin ?: "") to false
                val out = mutableListOf<String>()
                for (p in args) {
                    val node = getNodeAt(resolvePath(p))
                        ?: return "cat: $p: No such file or directory" to true
                    if (node is FsNode.Dir) return "cat: $p: Is a directory" to true
                    out.add((node as FsNode.File).content)
                }
                out.joinToString("\n") to false
            }

            "grep" -> {
                val flags = args.filter { it.startsWith("-") }.joinToString("")
                val ignoreCase = flags.contains("i")
                val lineNums = flags.contains("n")
                val cleanArgs = args.filter { !it.startsWith("-") }
                if (cleanArgs.isEmpty()) return "grep: missing search pattern" to true
                val pattern = cleanArgs[0]
                val content = if (cleanArgs.size >= 2) {
                    val node = getNodeAt(resolvePath(cleanArgs[1]))
                        ?: return "grep: ${cleanArgs[1]}: No such file or directory" to true
                    if (node !is FsNode.File) return "grep: ${cleanArgs[1]}: Is a directory" to true
                    node.content
                } else {
                    stdin ?: ""
                }
                val matched = content.lines().mapIndexedNotNull { idx, line ->
                    val hit = line.contains(pattern, ignoreCase = ignoreCase)
                    if (hit) {
                        if (lineNums) "${idx + 1}:$line" else line
                    } else null
                }
                matched.joinToString("\n") to false
            }

            "head" -> {
                val nArg = args.indexOf("-n").let { if (it >= 0) args.getOrNull(it + 1)?.toIntOrNull() else null } ?: 5
                val fileArg = args.lastOrNull { !it.startsWith("-") && it.toIntOrNull() == null }
                val content = if (fileArg != null) {
                    (getNodeAt(resolvePath(fileArg)) as? FsNode.File)?.content
                        ?: return "head: $fileArg: No such file" to true
                } else stdin ?: ""
                content.lines().take(nArg).joinToString("\n") to false
            }

            "tail" -> {
                val nArg = args.indexOf("-n").let { if (it >= 0) args.getOrNull(it + 1)?.toIntOrNull() else null } ?: 5
                val fileArg = args.lastOrNull { !it.startsWith("-") && it.toIntOrNull() == null }
                val content = if (fileArg != null) {
                    (getNodeAt(resolvePath(fileArg)) as? FsNode.File)?.content
                        ?: return "tail: $fileArg: No such file" to true
                } else stdin ?: ""
                content.lines().takeLast(nArg).joinToString("\n") to false
            }

            "wc" -> {
                val linesOnly = args.contains("-l")
                val fileArg = args.firstOrNull { !it.startsWith("-") }
                val content = if (fileArg != null) {
                    (getNodeAt(resolvePath(fileArg)) as? FsNode.File)?.content
                        ?: return "wc: $fileArg: No such file" to true
                } else stdin ?: ""
                val lineCount = if (content.isEmpty()) 0 else content.lines().size
                val wordCount = if (content.isBlank()) 0 else content.trim().split(Regex("\\s+")).size
                val charCount = content.length
                val out = if (linesOnly) "$lineCount" else "$lineCount  $wordCount  $charCount"
                out to false
            }

            "chmod" -> {
                if (args.size < 2) return "chmod: missing operand" to true
                val mode = args[0]
                val target = args[1]
                val node = getNodeAt(resolvePath(target))
                    ?: return "chmod: cannot access '$target': No such file or directory" to true
                when {
                    mode.contains("+x") || mode == "755" -> {
                        val prefix = if (node is FsNode.Dir) "d" else "-"
                        node.permissions = "${prefix}rwxr-xr-x"
                    }
                    mode == "644" -> {
                        val prefix = if (node is FsNode.Dir) "d" else "-"
                        node.permissions = "${prefix}rw-r--r--"
                    }
                }
                "" to false
            }

            "rm" -> {
                val clean = args.filter { !it.startsWith("-") }
                if (clean.isEmpty()) return "rm: missing operand" to true
                val recursive = args.any { it.contains("r") }
                for (p in clean) {
                    val resolved = resolvePath(p)
                    val parent = getDirAt(resolved.dropLast(1))
                        ?: return "rm: cannot remove '$p': No such file or directory" to true
                    val name = resolved.lastOrNull() ?: return "rm: invalid path" to true
                    val target = parent.children[name]
                        ?: return "rm: cannot remove '$p': No such file or directory" to true
                    if (target is FsNode.Dir && !recursive) {
                        return "rm: cannot remove '$p': Is a directory (use -r)" to true
                    }
                    parent.children.remove(name)
                }
                "" to false
            }

            "mv" -> {
                if (args.size < 2) return "mv: missing file operand" to true
                val srcRes = resolvePath(args[0])
                val dstRes = resolvePath(args[1])
                val srcParent = getDirAt(srcRes.dropLast(1)) ?: return "mv: source not found" to true
                val srcNode = srcParent.children[srcRes.last()] ?: return "mv: cannot stat '${args[0]}'" to true
                val dstExisting = getNodeAt(dstRes)
                if (dstExisting is FsNode.Dir) {
                    srcParent.children.remove(srcRes.last())
                    dstExisting.children[srcNode.name] = srcNode
                } else {
                    val dstParent = getDirAt(dstRes.dropLast(1)) ?: return "mv: destination path missing" to true
                    val newName = dstRes.last()
                    srcParent.children.remove(srcRes.last())
                    val renamed = when (srcNode) {
                        is FsNode.File -> FsNode.File(newName, srcNode.content, srcNode.permissions)
                        is FsNode.Dir -> FsNode.Dir(newName, srcNode.permissions, srcNode.children)
                    }
                    dstParent.children[newName] = renamed
                }
                "" to false
            }

            else -> "bash: $cmd: command not found (try 'help')" to true
        }
    }

    private fun resolvePath(raw: String): List<String> {
        val expanded = when {
            raw == "~" -> "/home/learner"
            raw.startsWith("~/") -> "/home/learner/" + raw.removePrefix("~/")
            else -> raw
        }
        val stack = if (expanded.startsWith("/")) mutableListOf() else currentPath.toMutableList()
        for (part in expanded.split("/")) {
            when (part) {
                "", "." -> Unit
                ".." -> if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
                else -> stack.add(part)
            }
        }
        return stack
    }

    private fun getNodeAt(path: List<String>): FsNode? {
        var cur: FsNode = root
        for (segment in path) {
            cur = (cur as? FsNode.Dir)?.children?.get(segment) ?: return null
        }
        return cur
    }

    private fun getDirAt(path: List<String>): FsNode.Dir? = getNodeAt(path) as? FsNode.Dir

    private fun tokenize(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inSingle = false
        var inDouble = false
        for (ch in line) {
            when {
                ch == '\'' && !inDouble -> inSingle = !inSingle
                ch == '"' && !inSingle -> inDouble = !inDouble
                ch.isWhitespace() && !inSingle && !inDouble -> {
                    if (sb.isNotEmpty()) {
                        tokens.add(sb.toString())
                        sb.clear()
                    }
                }
                else -> sb.append(ch)
            }
        }
        if (sb.isNotEmpty()) tokens.add(sb.toString())
        return tokens
    }
}
