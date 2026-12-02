package com.example.data

import com.example.localization.LocalizedText
import com.example.model.Lesson
import com.example.model.LessonStep
import com.example.model.TrackType

object CurriculumLessons {

    val allLessons: List<Lesson> = listOf(
        // ==================== PYTHON (Track 1) ====================
        Lesson(
            id = "py_1",
            track = TrackType.PYTHON,
            order = 1,
            xpReward = 50,
            title = LocalizedText(
                es = "Hola Python y Variables",
                en = "Hello Python & Variables",
                ru = "Привет, Python и переменные",
                fr = "Bonjour Python et Variables"
            ),
            summary = LocalizedText(
                es = "Guarda datos en variables y muestra mensajes con print().",
                en = "Store data in variables and display messages with print().",
                ru = "Храните данные в переменных и выводите текст через print().",
                fr = "Stockez des données dans des variables et affichez avec print()."
            ),
            explanation = LocalizedText(
                es = "En Python no necesitas declarar tipos manualmente. Escribe nombre = valor y usa print(f\"...\") para combinar texto y variables al instante.",
                en = "In Python you don't need manual type declarations. Write name = value and use print(f\"...\") to combine text and variables instantly.",
                ru = "В Python не нужно объявлять типы вручную. Напишите имя = значение и используйте print(f\"...\") для вывода текста и переменных.",
                fr = "En Python, inutile de déclarer les types. Écrivez nom = valeur et utilisez print(f\"...\") pour combiner texte et variables."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Crea una variable llamada 'nombre' con tu nombre entre comillas.",
                    en = "Create a variable named 'nombre' with your name in quotes.",
                    ru = "Создайте переменную 'nombre' со своим именем в кавычках.",
                    fr = "Créez une variable 'nombre' avec votre prénom entre guillemets."
                ), "nombre = \"Alex\""),
                LessonStep(2, LocalizedText(
                    es = "Crea una variable numérica 'nivel = 1'.",
                    en = "Create a numeric variable 'nivel = 1'.",
                    ru = "Создайте числовую переменную 'nivel = 1'.",
                    fr = "Créez une variable numérique 'nivel = 1'."
                ), "nivel = 1"),
                LessonStep(3, LocalizedText(
                    es = "Imprime un saludo usando print(f\"Hola {nombre}, nivel {nivel}\").",
                    en = "Print a greeting using print(f\"Hola {nombre}, nivel {nivel}\").",
                    ru = "Выведите приветствие с помощью print(f\"Hola {nombre}, nivel {nivel}\").",
                    fr = "Affichez un message avec print(f\"Hola {nombre}, nivel {nivel}\")."
                ))
            ),
            starterCode = "nombre = \"\"\nnivel = 1\n# Escribe tu print abajo:\n",
            solutionCode = "nombre = \"Alex\"\nnivel = 1\nprint(f\"Hola {nombre}, nivel {nivel}\")",
            hint = LocalizedText(
                es = "Asegúrate de escribir un nombre dentro de las comillas y llamar a print(...) con ambas variables.",
                en = "Make sure to put a name inside the quotes and call print(...) with both variables.",
                ru = "Укажите имя в кавычках и вызовите print(...) с обеими переменными.",
                fr = "Mettez un prénom entre guillemets et appelez print(...) avec les deux variables."
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("print(") && res.output.isNotBlank() && !res.output.contains("Hola ,") && res.output != "(No output printed)"
            }
        ),
        Lesson(
            id = "py_2",
            track = TrackType.PYTHON,
            order = 2,
            xpReward = 60,
            title = LocalizedText(
                es = "Condicionales if / else",
                en = "Conditionals if / else",
                ru = "Условия if / else",
                fr = "Conditions if / else"
            ),
            summary = LocalizedText(
                es = "Toma decisiones en tu código comparando valores.",
                en = "Make decisions in your code by comparing values.",
                ru = "Принимайте решения в коде, сравнивая значения.",
                fr = "Prenez des décisions dans votre code en comparant des valeurs."
            ),
            explanation = LocalizedText(
                es = "Con if, elif y else tu programa elige qué bloque ejecutar según una condición. Recuerda dejar 4 espacios de sangría dentro de cada bloque.",
                en = "With if, elif, and else your program chooses which block to run based on a condition. Remember to indent 4 spaces inside each block.",
                ru = "С помощью if, elif и else программа выбирает нужный блок кода. Не забывайте отступ в 4 пробела внутри каждого блока.",
                fr = "Avec if, elif et else, votre programme choisit quel bloc exécuter selon une condition. Gardez 4 espaces d'indentation."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Define 'puntos = 85'.",
                    en = "Set 'puntos = 85'.",
                    ru = "Задайте 'puntos = 85'.",
                    fr = "Définissez 'puntos = 85'."
                )),
                LessonStep(2, LocalizedText(
                    es = "Usa 'if puntos >= 70:' para imprimir \"Aprobado\" y 'else:' para \"Sigue practicando\".",
                    en = "Use 'if puntos >= 70:' to print \"Aprobado\" and 'else:' for \"Sigue practicando\".",
                    ru = "Используйте 'if puntos >= 70:', чтобы вывести \"Aprobado\", и 'else:' иначе.",
                    fr = "Utilisez 'if puntos >= 70:' pour afficher \"Aprobado\" et 'else:' sinon."
                ))
            ),
            starterCode = "puntos = 85\nif puntos >= 70:\n    print(\"Aprobado\")\nelse:\n    print(\"Sigue practicando\")\n",
            solutionCode = "puntos = 85\nif puntos >= 70:\n    print(\"Aprobado\")\nelse:\n    print(\"Sigue practicando\")",
            hint = LocalizedText(
                es = "No olvides los dos puntos (:) al final de if y else, ni la sangría de 4 espacios.",
                en = "Don't forget the colon (:) at the end of if and else, and the 4-space indentation.",
                ru = "Не забудьте двоеточие (:) в конце if и else, а также отступ в 4 пробела.",
                fr = "N'oubliez pas les deux-points (:) à la fin de if et else ainsi que l'indentation."
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("if ") && res.output.contains("Aprobado")
            }
        ),
        Lesson(
            id = "py_3",
            track = TrackType.PYTHON,
            order = 3,
            xpReward = 70,
            title = LocalizedText(
                es = "Listas y Bucles for",
                en = "Lists & for Loops",
                ru = "Списки и циклы for",
                fr = "Listes et boucles for"
            ),
            summary = LocalizedText(
                es = "Recorre colecciones de datos y calcula totales automáticamente.",
                en = "Iterate over collections and calculate totals automatically.",
                ru = "Перебирайте списки данных и вычисляйте итоги автоматически.",
                fr = "Parcourez des listes et calculez des totaux automatiquement."
            ),
            explanation = LocalizedText(
                es = "Una lista guarda varios elementos entre corchetes [10, 20, 30]. Con 'for item in lista:' puedes procesar cada elemento uno por uno.",
                en = "A list stores multiple items inside brackets [10, 20, 30]. With 'for item in list:' you can process each element one by one.",
                ru = "Список хранит элементы в квадратных скобках [10, 20, 30]. Цикл 'for item in list:' обрабатывает каждый элемент по очереди.",
                fr = "Une liste stocke plusieurs éléments entre crochets [10, 20, 30]. Avec 'for item in liste:', traitez chaque élément."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Usa la lista 'notas = [8, 9, 10, 7]'.",
                    en = "Start with 'notas = [8, 9, 10, 7]'.",
                    ru = "Используйте список 'notas = [8, 9, 10, 7]'.",
                    fr = "Utilisez la liste 'notas = [8, 9, 10, 7]'."
                )),
                LessonStep(2, LocalizedText(
                    es = "Suma todas las notas dentro de un bucle for e imprime el total (34).",
                    en = "Sum all grades inside a for loop and print the total (34).",
                    ru = "Сложите все оценки в цикле for и выведите сумму (34).",
                    fr = "Additionnez les notes dans une boucle for et affichez le total (34)."
                ))
            ),
            starterCode = "notas = [8, 9, 10, 7]\ntotal = 0\nfor n in notas:\n    # Suma n a total\n    \nprint(f\"Total: {total}\")",
            solutionCode = "notas = [8, 9, 10, 7]\ntotal = 0\nfor n in notas:\n    total += n\nprint(f\"Total: {total}\")",
            hint = LocalizedText(
                es = "Dentro del bucle escribe: total += n",
                en = "Inside the loop write: total += n",
                ru = "Внутри цикла напишите: total += n",
                fr = "Dans la boucle, écrivez : total += n"
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("for ") && res.output.contains("34")
            }
        ),
        Lesson(
            id = "py_4",
            track = TrackType.PYTHON,
            order = 4,
            xpReward = 80,
            title = LocalizedText(
                es = "Funciones Reutilizables",
                en = "Reusable Functions",
                ru = "Многоразовые функции",
                fr = "Fonctions réutilisables"
            ),
            summary = LocalizedText(
                es = "Crea funciones con def y devuelve resultados con return.",
                en = "Create functions with def and return results with return.",
                ru = "Создавайте функции через def и возвращайте результат с return.",
                fr = "Créez des fonctions avec def et renvoyez un résultat avec return."
            ),
            explanation = LocalizedText(
                es = "Las funciones encapsulan lógica que puedes reutilizar muchas veces. Define una función con 'def nombre(parametro):' y usa 'return'.",
                en = "Functions package reusable logic. Define a function with 'def name(param):' and send back a value using 'return'.",
                ru = "Функции позволяют переиспользовать код. Объявите функцию через 'def name(param):' и верните значение с 'return'.",
                fr = "Les fonctions encapsulent du code réutilisable. Définissez-en une avec 'def nom(param):' et utilisez 'return'."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Completa 'def area_rectangulo(ancho, alto):' para devolver ancho * alto.",
                    en = "Complete 'def area_rectangulo(ancho, alto):' to return ancho * alto.",
                    ru = "Допишите 'def area_rectangulo(ancho, alto):', чтобы вернуть ancho * alto.",
                    fr = "Complétez 'def area_rectangulo(ancho, alto):' pour renvoyer ancho * alto."
                )),
                LessonStep(2, LocalizedText(
                    es = "Llama a area_rectangulo(6, 4) e imprime el resultado (24).",
                    en = "Call area_rectangulo(6, 4) and print the result (24).",
                    ru = "Вызовите area_rectangulo(6, 4) и выведите результат (24).",
                    fr = "Appelez area_rectangulo(6, 4) et affichez le résultat (24)."
                ))
            ),
            starterCode = "def area_rectangulo(ancho, alto):\n    return 0\n\nresultado = area_rectangulo(6, 4)\nprint(resultado)",
            solutionCode = "def area_rectangulo(ancho, alto):\n    return ancho * alto\n\nresultado = area_rectangulo(6, 4)\nprint(resultado)",
            hint = LocalizedText(
                es = "Cambia 'return 0' por 'return ancho * alto'.",
                en = "Change 'return 0' to 'return ancho * alto'.",
                ru = "Замените 'return 0' на 'return ancho * alto'.",
                fr = "Remplacez 'return 0' par 'return ancho * alto'."
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("def ") && res.output.contains("24")
            }
        ),

        // ==================== LINUX (Track 2) ====================
        Lesson(
            id = "linux_1",
            track = TrackType.LINUX,
            order = 1,
            xpReward = 50,
            title = LocalizedText(
                es = "Explorar carpetas (pwd y ls)",
                en = "Explore Folders (pwd & ls)",
                ru = "Навигация в Linux (pwd и ls)",
                fr = "Explorer les dossiers (pwd et ls)"
            ),
            summary = LocalizedText(
                es = "Descubre dónde estás y lista archivos ocultos en la terminal.",
                en = "Find your current directory and list hidden files in the terminal.",
                ru = "Узнайте текущий каталог и просмотрите скрытые файлы в терминале.",
                fr = "Affichez le dossier actuel et listez les fichiers cachés."
            ),
            explanation = LocalizedText(
                es = "En Linux todo se organiza desde la raíz /. 'pwd' muestra tu ruta actual y 'ls -la' lista todos los archivos, incluidos los ocultos que empiezan con punto.",
                en = "In Linux everything starts at root /. 'pwd' prints your current path and 'ls -la' lists all files including hidden dot-files with permissions.",
                ru = "В Linux всё начинается с корня /. Команда 'pwd' показывает текущий путь, а 'ls -la' выводит все файлы, включая скрытые.",
                fr = "Sous Linux, tout part de /. 'pwd' affiche votre chemin et 'ls -la' liste tous les fichiers, y compris les fichiers cachés."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Ejecuta 'pwd' en la primera línea para ver tu directorio actual.",
                    en = "Run 'pwd' on the first line to see your current folder.",
                    ru = "Выполните 'pwd' в первой строке, чтобы увидеть текущий каталог.",
                    fr = "Exécutez 'pwd' sur la première ligne pour voir votre dossier."
                )),
                LessonStep(2, LocalizedText(
                    es = "Ejecuta 'ls -la' en la segunda línea para ver archivos ocultos y permisos.",
                    en = "Run 'ls -la' on the second line to inspect hidden files and permissions.",
                    ru = "Выполните 'ls -la' во второй строке для просмотра скрытых файлов.",
                    fr = "Exécutez 'ls -la' sur la deuxième ligne pour voir les fichiers cachés."
                ))
            ),
            starterCode = "pwd\n",
            solutionCode = "pwd\nls -la",
            hint = LocalizedText(
                es = "Añade 'ls -la' debajo de 'pwd' y pulsa Ejecutar.",
                en = "Add 'ls -la' below 'pwd' and tap Run Code.",
                ru = "Добавьте 'ls -la' ниже 'pwd' и нажмите «Запустить».",
                fr = "Ajoutez 'ls -la' sous 'pwd' et appuyez sur Exécuter."
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("pwd") && code.contains("ls") && res.output.contains("/home/learner") && res.output.contains(".bashrc")
            }
        ),
        Lesson(
            id = "linux_2",
            track = TrackType.LINUX,
            order = 2,
            xpReward = 60,
            title = LocalizedText(
                es = "Crear carpetas y archivos",
                en = "Create Folders & Files",
                ru = "Создание папок и файлов",
                fr = "Créer des dossiers et fichiers"
            ),
            summary = LocalizedText(
                es = "Usa mkdir, cd, echo y > para crear y escribir archivos.",
                en = "Use mkdir, cd, echo, and > to organize and write files.",
                ru = "Используйте mkdir, cd, echo и > для создания и записи файлов.",
                fr = "Utilisez mkdir, cd, echo et > pour créer et écrire des fichiers."
            ),
            explanation = LocalizedText(
                es = "'mkdir nombre' crea una carpeta, 'cd nombre' entra en ella, y 'echo texto > archivo.txt' guarda texto directamente dentro de un archivo.",
                en = "'mkdir name' creates a folder, 'cd name' moves inside it, and 'echo text > file.txt' writes text straight into a file.",
                ru = "'mkdir имя' создаёт папку, 'cd имя' открывает её, а 'echo текст > файл.txt' записывает текст в файл.",
                fr = "'mkdir nom' crée un dossier, 'cd nom' y entre, et 'echo texte > fichier.txt' écrit du texte dans un fichier."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Crea una carpeta llamada 'mi_web' con mkdir mi_web y entra con cd mi_web.",
                    en = "Create a folder named 'mi_web' with mkdir mi_web and enter it with cd mi_web.",
                    ru = "Создайте папку 'mi_web' командой mkdir mi_web и войдите через cd mi_web.",
                    fr = "Créez le dossier 'mi_web' avec mkdir mi_web et entrez avec cd mi_web."
                )),
                LessonStep(2, LocalizedText(
                    es = "Guarda \"Hola Linux\" en index.txt usando echo y lee el archivo con cat index.txt.",
                    en = "Write \"Hola Linux\" to index.txt using echo and read it with cat index.txt.",
                    ru = "Запишите \"Hola Linux\" в index.txt через echo и прочитайте через cat index.txt.",
                    fr = "Écrivez \"Hola Linux\" dans index.txt avec echo puis lisez-le avec cat index.txt."
                ))
            ),
            starterCode = "mkdir mi_web\ncd mi_web\n# Escribe echo y cat abajo:\n",
            solutionCode = "mkdir mi_web\ncd mi_web\necho \"Hola Linux\" > index.txt\ncat index.txt",
            hint = LocalizedText(
                es = "Usa: echo \"Hola Linux\" > index.txt y luego cat index.txt",
                en = "Use: echo \"Hola Linux\" > index.txt and then cat index.txt",
                ru = "Напишите: echo \"Hola Linux\" > index.txt, затем cat index.txt",
                fr = "Utilisez : echo \"Hola Linux\" > index.txt puis cat index.txt"
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("mkdir") && code.contains("cat") && res.output.contains("Hola Linux")
            }
        ),
        Lesson(
            id = "linux_3",
            track = TrackType.LINUX,
            order = 3,
            xpReward = 70,
            title = LocalizedText(
                es = "Buscar en logs con grep",
                en = "Search Logs with grep",
                ru = "Поиск в логах с grep",
                fr = "Chercher dans les logs avec grep"
            ),
            summary = LocalizedText(
                es = "Filtra líneas de error en archivos de registro reales.",
                en = "Filter error lines inside real server log files.",
                ru = "Фильтруйте строки ошибок в файлах журналов сервера.",
                fr = "Filtrez les lignes d'erreur dans des journaux serveur."
            ),
            explanation = LocalizedText(
                es = "'grep PATRON archivo' encuentra al instante las líneas que coinciden. Con -n verás el número de línea. ¡Imprescindible para depurar servidores!",
                en = "'grep PATTERN file' finds matching lines immediately. Add -n to see line numbers—essential for debugging servers!",
                ru = "'grep ШАБЛОН файл' мгновенно находит нужные строки. Флаг -n покажет номера строк — незаменимо для отладки!",
                fr = "'grep MOTIF fichier' trouve les lignes correspondantes. Ajoutez -n pour voir les numéros de ligne."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Busca la palabra ERROR dentro de logs/server.log.",
                    en = "Search for ERROR inside logs/server.log.",
                    ru = "Найдите слово ERROR внутри logs/server.log.",
                    fr = "Recherchez ERROR dans logs/server.log."
                )),
                LessonStep(2, LocalizedText(
                    es = "Añade la opción -n para mostrar el número de línea.",
                    en = "Include the -n flag to display line numbers.",
                    ru = "Добавьте флаг -n для отображения номеров строк.",
                    fr = "Ajoutez l'option -n pour afficher les numéros de ligne."
                ))
            ),
            starterCode = "grep -n ERROR logs/server.log",
            solutionCode = "grep -n ERROR logs/server.log",
            hint = LocalizedText(
                es = "Ejecuta: grep -n ERROR logs/server.log",
                en = "Run: grep -n ERROR logs/server.log",
                ru = "Выполните: grep -n ERROR logs/server.log",
                fr = "Exécutez : grep -n ERROR logs/server.log"
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("grep") && res.output.contains("ERROR") && res.output.contains("Database connection timeout")
            }
        ),
        Lesson(
            id = "linux_4",
            track = TrackType.LINUX,
            order = 4,
            xpReward = 80,
            title = LocalizedText(
                es = "Tuberías (|) y Permisos (chmod)",
                en = "Pipes (|) & Permissions (chmod)",
                ru = "Конвейеры (|) и права (chmod)",
                fr = "Pipes (|) et Permissions (chmod)"
            ),
            summary = LocalizedText(
                es = "Conecta comandos con | y haz scripts ejecutables.",
                en = "Chain commands with | and make shell scripts executable.",
                ru = "Соединяйте команды через | и делайте скрипты исполняемыми.",
                fr = "Chaînez des commandes avec | et rendez des scripts exécutables."
            ),
            explanation = LocalizedText(
                es = "El operador | envía la salida de un comando a otro (ej. grep ERROR logs/server.log | wc -l). Y 'chmod +x archivo' añade permiso de ejecución.",
                en = "The pipe | sends one command's output into another (e.g. grep ERROR logs/server.log | wc -l). And 'chmod +x file' grants execute permission.",
                ru = "Оператор | передаёт вывод одной команды в другую (grep ERROR logs/server.log | wc -l). А 'chmod +x файл' даёт права на запуск.",
                fr = "Le pipe | envoie la sortie d'une commande vers une autre. 'chmod +x fichier' accorde la permission d'exécution."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Haz ejecutable scripts/deploy.sh con chmod +x scripts/deploy.sh.",
                    en = "Make scripts/deploy.sh executable using chmod +x scripts/deploy.sh.",
                    ru = "Сделайте scripts/deploy.sh исполняемым: chmod +x scripts/deploy.sh.",
                    fr = "Rendez scripts/deploy.sh exécutable avec chmod +x scripts/deploy.sh."
                )),
                LessonStep(2, LocalizedText(
                    es = "Verifica los permisos con ls -l scripts/deploy.sh y cuenta los errores con grep ERROR logs/server.log | wc -l.",
                    en = "Check permissions with ls -l scripts/deploy.sh and count errors with grep ERROR logs/server.log | wc -l.",
                    ru = "Проверьте права через ls -l scripts/deploy.sh и посчитайте ошибки: grep ERROR logs/server.log | wc -l.",
                    fr = "Vérifiez avec ls -l scripts/deploy.sh et comptez les erreurs avec grep ERROR logs/server.log | wc -l."
                ))
            ),
            starterCode = "chmod +x scripts/deploy.sh\nls -l scripts/deploy.sh\n# Cuenta líneas ERROR con | wc -l:\n",
            solutionCode = "chmod +x scripts/deploy.sh\nls -l scripts/deploy.sh\ngrep ERROR logs/server.log | wc -l",
            hint = LocalizedText(
                es = "Añade al final: grep ERROR logs/server.log | wc -l",
                en = "Add at the end: grep ERROR logs/server.log | wc -l",
                ru = "Добавьте в конце: grep ERROR logs/server.log | wc -l",
                fr = "Ajoutez à la fin : grep ERROR logs/server.log | wc -l"
            ),
            validator = { res, code ->
                res.isSuccess && code.contains("chmod") && code.contains("|") && res.output.contains("-rwxr-xr-x") && res.output.contains("2")
            }
        ),

        // ==================== HTML (Track 3) ====================
        Lesson(
            id = "html_1",
            track = TrackType.HTML,
            order = 1,
            xpReward = 50,
            title = LocalizedText(
                es = "Encabezados y Párrafos HTML",
                en = "HTML Headings & Paragraphs",
                ru = "Заголовки и абзацы HTML",
                fr = "Titres et Paragraphes HTML"
            ),
            summary = LocalizedText(
                es = "Crea tu primera página web y mírala renderizada en vivo.",
                en = "Build your first webpage and see it rendered live.",
                ru = "Создайте первую веб-страницу с мгновенным предпросмотром.",
                fr = "Créez votre première page web avec aperçu en direct."
            ),
            explanation = LocalizedText(
                es = "HTML usa etiquetas entre < > para estructurar contenido. <h1> crea el título principal y <p> define párrafos de texto.",
                en = "HTML uses tags inside < > to structure content. <h1> creates the main heading and <p> defines text paragraphs.",
                ru = "HTML использует теги в < > для разметки. <h1> создаёт главный заголовок, а <p> — абзац текста.",
                fr = "HTML utilise des balises entre < > pour structurer le contenu. <h1> crée le titre principal et <p> un paragraphe."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Escribe un título principal usando <h1>Mi Primera Web</h1>.",
                    en = "Write a main heading using <h1>Mi Primera Web</h1>.",
                    ru = "Напишите главный заголовок с помощью <h1>...</h1>.",
                    fr = "Écrivez un titre principal avec <h1>...</h1>."
                )),
                LessonStep(2, LocalizedText(
                    es = "Añade un párrafo <p>...</p> describiendo lo que estás aprendiendo.",
                    en = "Add a <p>...</p> paragraph describing what you are learning.",
                    ru = "Добавьте абзац <p>...</p> с описанием того, что вы изучаете.",
                    fr = "Ajoutez un paragraphe <p>...</p> décrivant ce que vous apprenez."
                ))
            ),
            starterCode = "<h1>Hola Mundo</h1>\n<!-- Añade un párrafo <p> abajo -->\n",
            solutionCode = "<h1>Mi Primera Web</h1>\n<p>Estoy aprendiendo HTML en CodeLearnMaster.</p>",
            hint = LocalizedText(
                es = "Asegúrate de incluir tanto <h1>...</h1> como <p>...</p>.",
                en = "Make sure to include both <h1>...</h1> and <p>...</p>.",
                ru = "Убедитесь, что есть и <h1>...</h1>, и <p>...</p>.",
                fr = "Assurez-vous d'inclure <h1>...</h1> et <p>...</p>."
            ),
            validator = { res, code ->
                val lower = code.lowercase()
                res.isSuccess && lower.contains("<h1>") && lower.contains("</h1>") && lower.contains("<p>") && lower.contains("</p>")
            }
        ),
        Lesson(
            id = "html_2",
            track = TrackType.HTML,
            order = 2,
            xpReward = 60,
            title = LocalizedText(
                es = "Listas y Enlaces",
                en = "Lists & Links",
                ru = "Списки и ссылки",
                fr = "Listes et Liens"
            ),
            summary = LocalizedText(
                es = "Organiza elementos con <ul>/<li> y crea enlaces <a>.",
                en = "Organize items with <ul>/<li> and create <a> links.",
                ru = "Организуйте списки через <ul>/<li> и создавайте ссылки <a>.",
                fr = "Organisez des éléments avec <ul>/<li> et créez des liens <a>."
            ),
            explanation = LocalizedText(
                es = "<ul> crea una lista con viñetas y cada elemento va dentro de <li>. Para enlaces usa <a href=\"https://...\">Texto</a>.",
                en = "<ul> creates a bulleted list where each item goes inside <li>. For links use <a href=\"https://...\">Text</a>.",
                ru = "<ul> создаёт маркированный список, а каждый пункт пишется в <li>. Для ссылок используйте <a href=\"...\">Текст</a>.",
                fr = "<ul> crée une liste à puces et chaque élément est dans <li>. Pour les liens, utilisez <a href=\"...\">Texte</a>."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Crea una lista <ul> con al menos 3 elementos <li> (Python, Linux, HTML).",
                    en = "Create a <ul> list with at least 3 <li> items (Python, Linux, HTML).",
                    ru = "Создайте список <ul> минимум с 3 пунктами <li>.",
                    fr = "Créez une liste <ul> avec au moins 3 éléments <li>."
                )),
                LessonStep(2, LocalizedText(
                    es = "Añade un enlace <a href=\"https://developer.mozilla.org\">Documentación</a>.",
                    en = "Add a link <a href=\"https://developer.mozilla.org\">Docs</a>.",
                    ru = "Добавьте ссылку <a href=\"https://developer.mozilla.org\">Документация</a>.",
                    fr = "Ajoutez un lien <a href=\"https://developer.mozilla.org\">Documentation</a>."
                ))
            ),
            starterCode = "<h2>Mis Habilidades</h2>\n<ul>\n  <li>Python</li>\n  <li>Linux</li>\n</ul>\n",
            solutionCode = "<h2>Mis Habilidades</h2>\n<ul>\n  <li>Python</li>\n  <li>Linux</li>\n  <li>HTML & SQL</li>\n</ul>\n<a href=\"https://developer.mozilla.org\">MDN Docs</a>",
            hint = LocalizedText(
                es = "Añade un tercer <li> y una etiqueta <a href=\"...\">...</a>.",
                en = "Add a third <li> and an <a href=\"...\">...</a> tag.",
                ru = "Добавьте третий <li> и тег <a href=\"...\">...</a>.",
                fr = "Ajoutez un troisième <li> et une balise <a href=\"...\">...</a>."
            ),
            validator = { res, code ->
                val lower = code.lowercase()
                res.isSuccess && lower.contains("<ul>") && Regex("<li>").findAll(lower).count() >= 3 && lower.contains("<a ") && lower.contains("href=")
            }
        ),
        Lesson(
            id = "html_3",
            track = TrackType.HTML,
            order = 3,
            xpReward = 70,
            title = LocalizedText(
                es = "Estilo visual con CSS",
                en = "Visual Styling with CSS",
                ru = "Оформление с помощью CSS",
                fr = "Style visuel avec CSS"
            ),
            summary = LocalizedText(
                es = "Da color, bordes redondeados y espaciado usando <style>.",
                en = "Add colors, rounded corners, and spacing using <style>.",
                ru = "Добавляйте цвета, скругления и отступы с помощью <style>.",
                fr = "Ajoutez couleurs, bords arrondis et espacement via <style>."
            ),
            explanation = LocalizedText(
                es = "Dentro de <style> puedes diseñar clases como .card { background: ...; border-radius: 12px; padding: 16px; } para crear tarjetas modernas.",
                en = "Inside <style> you can design classes like .card { background: ...; border-radius: 12px; padding: 16px; } to craft modern cards.",
                ru = "Внутри <style> можно описывать классы, например .card { background: ...; border-radius: 12px; padding: 16px; }.",
                fr = "Dans <style>, créez des classes comme .card { background: ...; border-radius: 12px; padding: 16px; }."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Define una clase .card dentro de <style> con background y border-radius.",
                    en = "Define a .card class inside <style> with background and border-radius.",
                    ru = "Опишите класс .card внутри <style> со свойствами background и border-radius.",
                    fr = "Définissez une classe .card dans <style> avec background et border-radius."
                )),
                LessonStep(2, LocalizedText(
                    es = "Aplica class=\"card\" a un <div> con título y texto.",
                    en = "Apply class=\"card\" to a <div> containing a heading and text.",
                    ru = "Примените class=\"card\" к тегу <div> с заголовком и текстом.",
                    fr = "Appliquez class=\"card\" à un <div> contenant un titre et un texte."
                ))
            ),
            starterCode = "<style>\n  .card {\n    background: #0f172a;\n    color: #f8fafc;\n    padding: 20px;\n    border-radius: 14px;\n  }\n</style>\n<div class=\"card\">\n  <h2>Tarjeta CSS</h2>\n  <p>¡Estilizada al instante!</p>\n</div>",
            solutionCode = "<style>\n  .card {\n    background: linear-gradient(135deg, #0f172a, #1e293b);\n    color: #f8fafc;\n    padding: 20px;\n    border-radius: 16px;\n    border: 1px solid #10b981;\n  }\n</style>\n<div class=\"card\">\n  <h2>Tarjeta CSS</h2>\n  <p>¡Estilizada con CSS moderno!</p>\n</div>",
            hint = LocalizedText(
                es = "Verifica que exista <style>, la propiedad border-radius y un <div class=\"card\">.",
                en = "Check that you have <style>, border-radius, and a <div class=\"card\">.",
                ru = "Проверьте наличие <style>, border-radius и <div class=\"card\">.",
                fr = "Vérifiez que <style>, border-radius et <div class=\"card\"> sont présents."
            ),
            validator = { res, code ->
                val lower = code.lowercase()
                res.isSuccess && lower.contains("<style>") && lower.contains("border-radius") && lower.contains("class=")
            }
        ),
        Lesson(
            id = "html_4",
            track = TrackType.HTML,
            order = 4,
            xpReward = 80,
            title = LocalizedText(
                es = "Formularios y Botones Interactivos",
                en = "Forms & Interactive Buttons",
                ru = "Формы и интерактивные кнопки",
                fr = "Formulaires et Boutons interactifs"
            ),
            summary = LocalizedText(
                es = "Construye un formulario limpio con <input> y <button>.",
                en = "Build a clean form with <input> fields and a <button>.",
                ru = "Создайте аккуратную форму с <input> и <button>.",
                fr = "Créez un formulaire élégant avec <input> et <button>."
            ),
            explanation = LocalizedText(
                es = "Los formularios capturan datos del usuario mediante <label>, <input type=\"text\"> o <input type=\"email\"> y un <button> para enviar.",
                en = "Forms capture user input using <label>, <input type=\"text\"> or <input type=\"email\">, and a <button> to submit.",
                ru = "Формы получают ввод пользователя через <label>, <input> и кнопку <button>.",
                fr = "Les formulaires recueillent les saisies avec <label>, <input> et un <button>."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Crea un <form> con un <input> para el correo o nombre.",
                    en = "Create a <form> containing an <input> for email or name.",
                    ru = "Создайте <form> с полем <input> для имени или email.",
                    fr = "Créez un <form> contenant un <input> pour l'e-mail ou le nom."
                )),
                LessonStep(2, LocalizedText(
                    es = "Añade un <button> con texto claro y estilo CSS.",
                    en = "Add a styled <button> with clear label text.",
                    ru = "Добавьте стилизованную кнопку <button>.",
                    fr = "Ajoutez un <button> stylisé avec un texte clair."
                ))
            ),
            starterCode = "<form style=\"display:flex;flex-direction:column;gap:10px;max-width:300px;\">\n  <label>Email</label>\n  <input type=\"email\" placeholder=\"tu@correo.com\" style=\"padding:10px;border-radius:8px;border:1px solid #cbd5e1;\" />\n  <!-- Añade un <button> abajo -->\n</form>",
            solutionCode = "<form style=\"display:flex;flex-direction:column;gap:10px;max-width:300px;\">\n  <label>Email</label>\n  <input type=\"email\" placeholder=\"tu@correo.com\" style=\"padding:10px;border-radius:8px;border:1px solid #cbd5e1;\" />\n  <button type=\"button\" style=\"padding:12px;border:none;border-radius:8px;background:#10b981;color:white;font-weight:bold;\">Suscribirse</button>\n</form>",
            hint = LocalizedText(
                es = "Incluye las etiquetas <form>, <input y <button>...</button>.",
                en = "Include <form>, <input, and <button>...</button> tags.",
                ru = "Добавьте теги <form>, <input и <button>...</button>.",
                fr = "Incluez les balises <form>, <input et <button>...</button>."
            ),
            validator = { res, code ->
                val lower = code.lowercase()
                res.isSuccess && lower.contains("<form") && lower.contains("<input") && lower.contains("<button")
            }
        ),

        // ==================== SQL (Track 4 - LAST as requested) ====================
        Lesson(
            id = "sql_1",
            track = TrackType.SQL,
            order = 1,
            xpReward = 60,
            title = LocalizedText(
                es = "Consultas básicas SELECT",
                en = "Basic SELECT Queries",
                ru = "Базовые запросы SELECT",
                fr = "Requêtes SELECT de base"
            ),
            summary = LocalizedText(
                es = "Lee datos reales de tablas usando SELECT y FROM.",
                en = "Read real table rows using SELECT and FROM.",
                ru = "Получайте строки из таблиц с помощью SELECT и FROM.",
                fr = "Lisez des données réelles avec SELECT et FROM."
            ),
            explanation = LocalizedText(
                es = "Nuestra base de datos integrada incluye las tablas: students, courses, enrollments y orders. Usa SELECT columnas FROM tabla; para consultarlas.",
                en = "Our built-in database includes tables: students, courses, enrollments, and orders. Use SELECT columns FROM table; to query them.",
                ru = "Встроенная база содержит таблицы: students, courses, enrollments и orders. Используйте SELECT столбцы FROM таблица;.",
                fr = "Notre base intégrée inclut : students, courses, enrollments et orders. Utilisez SELECT colonnes FROM table;."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Selecciona las columnas name, track y xp de la tabla students.",
                    en = "Select the name, track, and xp columns from the students table.",
                    ru = "Выберите столбцы name, track и xp из таблицы students.",
                    fr = "Sélectionnez les colonnes name, track et xp de la table students."
                )),
                LessonStep(2, LocalizedText(
                    es = "Pulsa Ejecutar para ver la tabla de resultados.",
                    en = "Tap Run Code to inspect the resulting table.",
                    ru = "Нажмите «Запустить», чтобы увидеть таблицу результатов.",
                    fr = "Appuyez sur Exécuter pour afficher la table."
                ))
            ),
            starterCode = "-- Consulta los estudiantes:\nSELECT name, track, xp\nFROM students;",
            solutionCode = "SELECT name, track, xp\nFROM students;",
            hint = LocalizedText(
                es = "Escribe: SELECT name, track, xp FROM students;",
                en = "Write: SELECT name, track, xp FROM students;",
                ru = "Напишите: SELECT name, track, xp FROM students;",
                fr = "Écrivez : SELECT name, track, xp FROM students;"
            ),
            validator = { res, code ->
                val table = res.sqlTable
                res.isSuccess && table != null && table.rows.isNotEmpty() && code.uppercase().contains("SELECT") && code.lowercase().contains("students")
            }
        ),
        Lesson(
            id = "sql_2",
            track = TrackType.SQL,
            order = 2,
            xpReward = 70,
            title = LocalizedText(
                es = "Filtrar y Ordenar (WHERE & ORDER BY)",
                en = "Filter & Sort (WHERE & ORDER BY)",
                ru = "Фильтрация и сортировка (WHERE, ORDER BY)",
                fr = "Filtrer et Trier (WHERE & ORDER BY)"
            ),
            summary = LocalizedText(
                es = "Encuentra registros específicos y ordénalos de mayor a menor.",
                en = "Find matching records and sort them from highest to lowest.",
                ru = "Отбирайте нужные записи и сортируйте по убыванию.",
                fr = "Filtrez des enregistrements et triez-les par ordre décroissant."
            ),
            explanation = LocalizedText(
                es = "WHERE filtra filas según una condición (ej. xp >= 500) y ORDER BY columna DESC ordena de mayor a menor.",
                en = "WHERE filters rows matching a condition (e.g. xp >= 500) and ORDER BY column DESC sorts from highest to lowest.",
                ru = "WHERE фильтрует строки по условию (например, xp >= 500), а ORDER BY столбец DESC сортирует по убыванию.",
                fr = "WHERE filtre les lignes (ex. xp >= 500) et ORDER BY colonne DESC trie par ordre décroissant."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Filtra students donde xp >= 500.",
                    en = "Filter students where xp >= 500.",
                    ru = "Отфильтруйте students, где xp >= 500.",
                    fr = "Filtrez students où xp >= 500."
                )),
                LessonStep(2, LocalizedText(
                    es = "Ordena los resultados con ORDER BY xp DESC.",
                    en = "Sort results with ORDER BY xp DESC.",
                    ru = "Отсортируйте результат с помощью ORDER BY xp DESC.",
                    fr = "Triez les résultats avec ORDER BY xp DESC."
                ))
            ),
            starterCode = "SELECT name, country, xp\nFROM students\nWHERE xp >= 500\n-- Ordena por xp descendente abajo:\n;",
            solutionCode = "SELECT name, country, xp\nFROM students\nWHERE xp >= 500\nORDER BY xp DESC;",
            hint = LocalizedText(
                es = "Añade ORDER BY xp DESC antes del punto y coma.",
                en = "Add ORDER BY xp DESC before the semicolon.",
                ru = "Добавьте ORDER BY xp DESC перед точкой с запятой.",
                fr = "Ajoutez ORDER BY xp DESC avant le point-virgule."
            ),
            validator = { res, code ->
                val table = res.sqlTable
                val upper = code.uppercase()
                res.isSuccess && table != null && upper.contains("WHERE") && upper.contains("ORDER BY") && upper.contains("DESC") && table.rows.isNotEmpty()
            }
        ),
        Lesson(
            id = "sql_3",
            track = TrackType.SQL,
            order = 3,
            xpReward = 80,
            title = LocalizedText(
                es = "Agrupación con GROUP BY y COUNT",
                en = "Grouping with GROUP BY & COUNT",
                ru = "Группировка: GROUP BY и COUNT",
                fr = "Regroupement avec GROUP BY & COUNT"
            ),
            summary = LocalizedText(
                es = "Calcula resúmenes y totales por categoría con SQL.",
                en = "Summarize counts and totals per category in SQL.",
                ru = "Считайте количество и суммы по категориям в SQL.",
                fr = "Calculez des totaux par catégorie en SQL."
            ),
            explanation = LocalizedText(
                es = "Funciones como COUNT(*), SUM() y AVG() combinadas con GROUP BY permiten generar reportes estadísticos en una sola consulta.",
                en = "Aggregate functions like COUNT(*), SUM(), and AVG() paired with GROUP BY turn raw rows into summary analytics.",
                ru = "Функции COUNT(*), SUM() и AVG() вместе с GROUP BY превращают строки в аналитические отчёты.",
                fr = "Les fonctions COUNT(*), SUM() et AVG() avec GROUP BY transforment les lignes en statistiques."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Consulta la tabla orders agrupando por category.",
                    en = "Query the orders table grouped by category.",
                    ru = "Сделайте запрос к таблице orders с группировкой по category.",
                    fr = "Interrogez la table orders groupée par category."
                )),
                LessonStep(2, LocalizedText(
                    es = "Muestra category, COUNT(*) AS total_orders y SUM(price * quantity) AS revenue.",
                    en = "Select category, COUNT(*) AS total_orders, and SUM(price * quantity) AS revenue.",
                    ru = "Выведите category, COUNT(*) AS total_orders и SUM(price * quantity) AS revenue.",
                    fr = "Affichez category, COUNT(*) AS total_orders et SUM(price * quantity) AS revenue."
                ))
            ),
            starterCode = "SELECT category,\n       COUNT(*) AS total_orders,\n       SUM(price * quantity) AS revenue\nFROM orders\nGROUP BY category;",
            solutionCode = "SELECT category,\n       COUNT(*) AS total_orders,\n       SUM(price * quantity) AS revenue\nFROM orders\nGROUP BY category;",
            hint = LocalizedText(
                es = "Asegúrate de usar GROUP BY category junto con COUNT o SUM.",
                en = "Make sure to use GROUP BY category together with COUNT or SUM.",
                ru = "Используйте GROUP BY category вместе с COUNT или SUM.",
                fr = "Utilisez GROUP BY category avec COUNT ou SUM."
            ),
            validator = { res, code ->
                val table = res.sqlTable
                val upper = code.uppercase()
                res.isSuccess && table != null && upper.contains("GROUP BY") && (upper.contains("COUNT") || upper.contains("SUM")) && table.rows.size >= 2
            }
        ),
        Lesson(
            id = "sql_4",
            track = TrackType.SQL,
            order = 4,
            xpReward = 90,
            title = LocalizedText(
                es = "Relaciones con INNER JOIN",
                en = "Table Relations with INNER JOIN",
                ru = "Объединение таблиц: INNER JOIN",
                fr = "Relations avec INNER JOIN"
            ),
            summary = LocalizedText(
                es = "Combina estudiantes, cursos e inscripciones en una sola tabla.",
                en = "Combine students, courses, and enrollments in a single query.",
                ru = "Объединяйте данные из таблиц students, courses и enrollments.",
                fr = "Reliez students, courses et enrollments dans une seule requête."
            ),
            explanation = LocalizedText(
                es = "JOIN conecta filas relacionadas mediante claves (enrollments.student_id = students.id) para consultar datos distribuidos en varias tablas.",
                en = "JOIN connects related rows via keys (enrollments.student_id = students.id) so you can query normalized multi-table data.",
                ru = "JOIN связывает строки разных таблиц по ключам (enrollments.student_id = students.id).",
                fr = "JOIN relie les lignes via leurs clés (enrollments.student_id = students.id)."
            ),
            steps = listOf(
                LessonStep(1, LocalizedText(
                    es = "Une students con enrollments usando JOIN enrollments ON students.id = enrollments.student_id.",
                    en = "Join students with enrollments using JOIN enrollments ON students.id = enrollments.student_id.",
                    ru = "Соедините students и enrollments через JOIN enrollments ON students.id = enrollments.student_id.",
                    fr = "Joignez students et enrollments avec JOIN enrollments ON students.id = enrollments.student_id."
                )),
                LessonStep(2, LocalizedText(
                    es = "Une también courses y muestra students.name, courses.title y enrollments.progress_pct.",
                    en = "Also join courses and select students.name, courses.title, and enrollments.progress_pct.",
                    ru = "Также присоедините courses и выведите students.name, courses.title и enrollments.progress_pct.",
                    fr = "Joignez aussi courses et affichez students.name, courses.title et enrollments.progress_pct."
                ))
            ),
            starterCode = "SELECT s.name, c.title, e.progress_pct\nFROM enrollments e\nJOIN students s ON e.student_id = s.id\nJOIN courses c ON e.course_id = c.id\nORDER BY e.progress_pct DESC;",
            solutionCode = "SELECT s.name, c.title, e.progress_pct\nFROM enrollments e\nJOIN students s ON e.student_id = s.id\nJOIN courses c ON e.course_id = c.id\nORDER BY e.progress_pct DESC;",
            hint = LocalizedText(
                es = "Usa JOIN ... ON para enlazar enrollments con students y courses.",
                en = "Use JOIN ... ON to link enrollments with students and courses.",
                ru = "Используйте JOIN ... ON для связи enrollments со students и courses.",
                fr = "Utilisez JOIN ... ON pour lier enrollments avec students et courses."
            ),
            validator = { res, code ->
                val table = res.sqlTable
                val upper = code.uppercase()
                res.isSuccess && table != null && upper.contains("JOIN") && table.columns.size >= 3 && table.rows.isNotEmpty()
            }
        )
    )

    fun lessonsForTrack(track: TrackType): List<Lesson> =
        allLessons.filter { it.track == track }.sortedBy { it.order }

    fun findById(id: String): Lesson? = allLessons.firstOrNull { it.id == id }
}
