package com.example.data

import com.example.localization.LocalizedText
import com.example.model.GuidedProjectTemplate
import com.example.model.TrackType

object CurriculumProjects {

    val templates: List<GuidedProjectTemplate> = listOf(
        GuidedProjectTemplate(
            id = "proj_py_budget",
            track = TrackType.PYTHON,
            title = LocalizedText(
                es = "Calculadora de Presupuesto",
                en = "Smart Budget Planner",
                ru = "Калькулятор бюджета",
                fr = "Calculateur de budget"
            ),
            description = LocalizedText(
                es = "Calcula gastos mensuales, ahorros y alertas usando listas, bucles y funciones en Python.",
                en = "Calculate monthly expenses, savings, and alerts using Python lists, loops, and functions.",
                ru = "Рассчитывайте ежемесячные расходы и сбережения с помощью списков, циклов и функций Python.",
                fr = "Calculez vos dépenses mensuelles et votre épargne avec des listes, boucles et fonctions Python."
            ),
            starterCode = """
# Proyecto Python: Planificador de Presupuesto
ingresos = 1800
gastos = [450, 220, 140, 95, 180]

def calcular_resumen(total_ingresos, lista_gastos):
    total_gastos = sum(lista_gastos)
    ahorro = total_ingresos - total_gastos
    return ahorro

ahorro_mes = calcular_resumen(ingresos, gastos)
print(f"Ingresos: ${'$'}{ingresos}")
print(f"Gastos totales: ${'$'}{sum(gastos)}")
print(f"Ahorro neto: ${'$'}{ahorro_mes}")

if ahorro_mes >= 500:
    print("Estado: ¡Excelente ahorro mensual!")
else:
    print("Estado: Revisa tus gastos hormiga.")
            """.trimIndent(),
            steps = listOf(
                LocalizedText(
                    es = "Personaliza 'ingresos' y la lista 'gastos' con tus propios números.",
                    en = "Customize 'ingresos' and the 'gastos' list with your own numbers.",
                    ru = "Измените переменные 'ingresos' и список 'gastos' под свои цифры.",
                    fr = "Personnalisez 'ingresos' et la liste 'gastos' avec vos propres chiffres."
                ),
                LocalizedText(
                    es = "Añade un nuevo gasto usando gastos.append(60) antes de calcular.",
                    en = "Add a new expense using gastos.append(60) before calculating.",
                    ru = "Добавьте новую трату через gastos.append(60) до расчёта.",
                    fr = "Ajoutez une dépense avec gastos.append(60) avant le calcul."
                ),
                LocalizedText(
                    es = "Ejecuta el script y guarda tu proyecto en tu cuenta de Google.",
                    en = "Run the script and save your project to your Google account.",
                    ru = "Запустите скрипт и сохраните проект в своём аккаунте Google.",
                    fr = "Exécutez le script et enregistrez votre projet sur votre compte Google."
                )
            )
        ),
        GuidedProjectTemplate(
            id = "proj_linux_ops",
            track = TrackType.LINUX,
            title = LocalizedText(
                es = "Auditoría de Servidor Linux",
                en = "Linux Server Audit Script",
                ru = "Аудит сервера Linux",
                fr = "Audit de serveur Linux"
            ),
            description = LocalizedText(
                es = "Crea un directorio de reportes, filtra errores con grep y genera un informe en archivos.",
                en = "Create a reports directory, filter server errors with grep, and save a report file.",
                ru = "Создайте папку отчётов, отфильтруйте ошибки через grep и сохраните отчёт в файл.",
                fr = "Créez un dossier de rapports, filtrez les erreurs avec grep et générez un fichier."
            ),
            starterCode = """
mkdir -p reports
grep ERROR logs/server.log > reports/errors.txt
echo "--- Resumen de errores ---"
cat reports/errors.txt
echo "Total errores:"
cat reports/errors.txt | wc -l
            """.trimIndent(),
            steps = listOf(
                LocalizedText(
                    es = "Crea la carpeta 'reports' y guarda las líneas ERROR en reports/errors.txt.",
                    en = "Create the 'reports' directory and redirect ERROR lines to reports/errors.txt.",
                    ru = "Создайте папку 'reports' и сохраните строки ERROR в reports/errors.txt.",
                    fr = "Créez le dossier 'reports' et redirigez les lignes ERROR vers reports/errors.txt."
                ),
                LocalizedText(
                    es = "Añade una línea extra filtrando WARN en reports/warnings.txt.",
                    en = "Add another line filtering WARN into reports/warnings.txt.",
                    ru = "Добавьте строку с фильтрацией WARN в reports/warnings.txt.",
                    fr = "Ajoutez une ligne filtrant WARN dans reports/warnings.txt."
                ),
                LocalizedText(
                    es = "Lista el contenido con ls -l reports y guarda el proyecto.",
                    en = "List contents with ls -l reports and save your project.",
                    ru = "Выведите содержимое через ls -l reports и сохраните проект.",
                    fr = "Listez le contenu avec ls -l reports et sauvegardez le projet."
                )
            )
        ),
        GuidedProjectTemplate(
            id = "proj_html_portfolio",
            track = TrackType.HTML,
            title = LocalizedText(
                es = "Tarjeta de Portafolio Web",
                en = "Developer Portfolio Card",
                ru = "Визитка разработчика HTML/CSS",
                fr = "Carte Portfolio Développeur"
            ),
            description = LocalizedText(
                es = "Diseña una tarjeta de presentación moderna con HTML y CSS y visualízala en vivo.",
                en = "Design a modern developer profile card with HTML & CSS and preview it live.",
                ru = "Сверстайте современную карточку профиля на HTML и CSS с живым предпросмотром.",
                fr = "Concevez une carte de profil moderne en HTML & CSS avec aperçu en direct."
            ),
            starterCode = """
<style>
  .profile {
    background: linear-gradient(135deg, #0f172a, #1e293b);
    color: #f8fafc;
    border-radius: 20px;
    padding: 24px;
    border: 1px solid #38bdf8;
    font-family: system-ui, sans-serif;
  }
  .badge {
    display: inline-block;
    background: #10b981;
    color: #022c22;
    padding: 4px 10px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 700;
  }
  .skills { display: flex; gap: 8px; flex-wrap: wrap; padding: 0; list-style: none; }
  .skills li { background: #334155; padding: 6px 12px; border-radius: 8px; font-size: 13px; }
</style>

<div class="profile">
  <span class="badge">Full-Stack Learner</span>
  <h1 style="margin: 12px 0 4px 0;">Alex Developer</h1>
  <p style="color: #94a3b8; margin-top: 0;">Construyendo aplicaciones paso a paso.</p>
  <ul class="skills">
    <li>Python</li>
    <li>Linux</li>
    <li>HTML & CSS</li>
    <li>SQL</li>
  </ul>
</div>
            """.trimIndent(),
            steps = listOf(
                LocalizedText(
                    es = "Cambia el nombre y la descripción por los tuyos.",
                    en = "Update the name and bio text with your own details.",
                    ru = "Замените имя и описание на свои данные.",
                    fr = "Modifiez le nom et la bio avec vos propres informations."
                ),
                LocalizedText(
                    es = "Personaliza los colores del degradado CSS y añade un botón de contacto.",
                    en = "Customize the CSS gradient colors and add a contact button.",
                    ru = "Настройте цвета градиента CSS и добавьте кнопку контакта.",
                    fr = "Personnalisez le dégradé CSS et ajoutez un bouton de contact."
                ),
                LocalizedText(
                    es = "Ejecuta la vista previa en vivo y guarda tu diseño.",
                    en = "Run the live preview and save your design.",
                    ru = "Запустите предпросмотр и сохраните свой проект.",
                    fr = "Lancez l'aperçu en direct et enregistrez votre projet."
                )
            )
        ),
        GuidedProjectTemplate(
            id = "proj_sql_analytics",
            track = TrackType.SQL,
            title = LocalizedText(
                es = "Panel Analítico SQL",
                en = "SQL Sales & Academy Report",
                ru = "SQL-отчёт по продажам и курсам",
                fr = "Rapport Analytique SQL"
            ),
            description = LocalizedText(
                es = "Crea consultas SQL con JOIN, agregaciones y filtros sobre la base de datos integrada.",
                en = "Write SQL analytics queries with JOINs, aggregations, and filters on the built-in database.",
                ru = "Создайте аналитический SQL-запрос с JOIN, агрегацией и фильтрами.",
                fr = "Écrivez des requêtes SQL d'analyse avec JOIN, agrégations et filtres."
            ),
            starterCode = """
-- Analítica de ventas por categoría
SELECT category,
       COUNT(*) AS orders_count,
       SUM(quantity) AS units_sold,
       ROUND(SUM(price * quantity), 2) AS total_revenue
FROM orders
GROUP BY category
ORDER BY total_revenue DESC;
            """.trimIndent(),
            steps = listOf(
                LocalizedText(
                    es = "Ejecuta la consulta inicial para ver las ventas agrupadas por categoría.",
                    en = "Run the starter query to view sales grouped by category.",
                    ru = "Запустите стартовый запрос, чтобы увидеть продажи по категориям.",
                    fr = "Exécutez la requête de départ pour voir les ventes par catégorie."
                ),
                LocalizedText(
                    es = "Prueba a añadir una nueva fila con INSERT INTO orders y vuelve a consultar.",
                    en = "Try inserting a new row with INSERT INTO orders and query again.",
                    ru = "Попробуйте добавить новую строку через INSERT INTO orders и повторить запрос.",
                    fr = "Essayez d'insérer une ligne avec INSERT INTO orders puis ré-exécutez."
                ),
                LocalizedText(
                    es = "Guarda tu informe SQL en tu cuenta de Google.",
                    en = "Save your SQL report to your Google account.",
                    ru = "Сохраните свой SQL-отчёт в аккаунте Google.",
                    fr = "Enregistrez votre rapport SQL sur votre compte Google."
                )
            )
        )
    )

    fun findTemplate(id: String?): GuidedProjectTemplate? =
        if (id == null) null else templates.firstOrNull { it.id == id }
}
