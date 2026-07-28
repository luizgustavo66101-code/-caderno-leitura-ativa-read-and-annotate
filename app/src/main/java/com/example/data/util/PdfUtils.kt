package com.example.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import com.example.data.db.BookEntity
import com.example.data.db.NoteEntity
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.DecimalFormat

object PdfUtils {

    private const val TAG = "PdfUtils"

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val index = digitGroups.coerceAtMost(units.size - 1)
        return DecimalFormat("#,##0.#").format(bytes / Math.pow(1024.0, index.toDouble())) + " " + units[index]
    }

    /**
     * Create realistic sample PDF documents if they don't exist yet
     */
    fun createSamplePdfsIfNeeded(context: Context): List<Pair<BookEntity, List<NoteEntity>>> {
        val sampleList = mutableListOf<Pair<BookEntity, List<NoteEntity>>>()

        // Book 1: Sêneca
        val file1 = File(context.filesDir, "seneca_brevidade_vida.pdf")
        if (!file1.exists()) {
            generateSamplePdf(
                file = file1,
                title = "Sobre a Brevidade da Vida",
                author = "Sêneca",
                pagesText = listOf(
                    "Capítulo I - A Ilusão do Tempo\n\nA maioria dos mortais, Paulino, queixa-se da maldade da natureza, porque fomos gerados para uma vida curta e porque o espaço de tempo que nos é dado corre tão veloz e rapidamente que, com exceção de poucos, a vida abandona os demais em plena preparação para ela.",
                    "Capítulo II - O Uso Sábio do Presente\n\nNão temos um tempo curto, mas perdemos muito dele. A vida é suficientemente longa e nos foi dada em abundância para a realização das maiores coisas, se toda ela for bem aplicada.",
                    "Capítulo III - Ocupações Fútil e Foco\n\nPor que nos queixamos da natureza? Ela se portou generosamente: a vida, se souberes usá-la, é longa. Contudo, a ganância insaciável domina um, a dedicação trabalhosa a tarefas inúteis domina outro.",
                    "Capítulo IV - A Sabedoria da Leitura Ativa\n\nNenhum dos filósofos te forçará a morrer, mas todos te ensinarão a viver. Nenhum deles consumirá teus anos, mas te dará os seus. Conversar com eles diariamente é adquirir a imortalidade."
                )
            )
        }

        val book1 = BookEntity(
            title = "Sobre a Brevidade da Vida",
            author = "Sêneca",
            fileSizeFormatted = formatFileSize(file1.length()),
            filePath = file1.absolutePath,
            pageCount = 4,
            coverColorHex = "#D97706"
        )

        val notes1 = listOf(
            NoteEntity(
                bookId = 0,
                bookTitle = "Sobre a Brevidade da Vida",
                chapter = "Capítulo II - O Uso Sábio do Presente",
                pageNumber = 2,
                directQuote = "Não temos um tempo curto, mas perdemos muito dele. A vida é suficientemente longa se toda ela for bem aplicada.",
                summary = "Entendi que o tempo não é escasso por si só, mas sim desperdiçado em tarefas sem propósito claro.",
                practicalApplication = "Definir blocos ininterruptos de foco profundo (Deep Work) de 50 minutos para estudos sem celular.",
                isApplied = true,
                tags = "#filosofia,#foco,#gestao_tempo"
            ),
            NoteEntity(
                bookId = 0,
                bookTitle = "Sobre a Brevidade da Vida",
                chapter = "Capítulo IV - A Sabedoria da Leitura Ativa",
                pageNumber = 4,
                directQuote = "Nenhum dos filósofos te forçará a morrer, mas todos te ensinarão a viver. Conversar com eles diariamente é adquirir a imortalidade.",
                summary = "Ler ativamente grandes autores é dialogar diretamente com os melhores mentores da história da humanidade.",
                practicalApplication = "Criar um fichamento diário de 15 minutos ao final de cada sessão de leitura.",
                isApplied = false,
                tags = "#filosofia,#leitura_ativa,#aprendizado"
            )
        )
        sampleList.add(book1 to notes1)

        // Book 2: Hábitos Atômicos
        val file2 = File(context.filesDir, "habitos_atomicos_guia.pdf")
        if (!file2.exists()) {
            generateSamplePdf(
                file = file2,
                title = "Hábitos Atômicos - Guia Prático",
                author = "James Clear",
                pagesText = listOf(
                    "Capítulo 1 - As Mudanças de 1%\n\nMudanças que parecem pequenas e sem importância no início se somam em resultados notáveis se você estiver disposto a manter o ritmo ao longo de anos.",
                    "Capítulo 2 - Mudando sua Identidade\n\nO verdadeiro motivo pelo qual é tão difícil mudar seus hábitos não é porque você está tentando mudar da maneira errada, mas porque não mudou quem você é.",
                    "Capítulo 3 - A Regra da Facilidade\n\nReduza o atrito associado a bons comportamentos. Quando o atrito é baixo, os hábitos são fáceis de criar.",
                    "Capítulo 4 - Rastreamento de Hábitos\n\nA forma mais satisfatória de acompanhar o progresso é não quebrar a corrente. Cada ação concluída é um voto em quem você quer se tornar."
                )
            )
        }

        val book2 = BookEntity(
            title = "Hábitos Atômicos - Guia Prático",
            author = "James Clear",
            fileSizeFormatted = formatFileSize(file2.length()),
            filePath = file2.absolutePath,
            pageCount = 4,
            coverColorHex = "#2563EB"
        )

        val notes2 = listOf(
            NoteEntity(
                bookId = 0,
                bookTitle = "Hábitos Atômicos - Guia Prático",
                chapter = "Capítulo 1 - As Mudanças de 1%",
                pageNumber = 1,
                directQuote = "Mudanças que parecem pequenas e sem importância se somam em resultados notáveis se mantidas ao longo do tempo.",
                summary = "Melhorias diárias minúsculas de 1% geram juros compostos de hábitos no longo prazo.",
                practicalApplication = "Ler 5 páginas de um livro PDF por dia logo após tomar o café da manhã.",
                isApplied = true,
                tags = "#produtividade,#habitos,#desenvolvimento"
            )
        )
        sampleList.add(book2 to notes2)

        // Book 3: O Monge e o Executivo
        val file3 = File(context.filesDir, "monge_executivo_lideranca.pdf")
        if (!file3.exists()) {
            generateSamplePdf(
                file = file3,
                title = "O Monge e o Executivo - Liderança",
                author = "James C. Hunter",
                pagesText = listOf(
                    "Capítulo 1 - A Definição de Liderança\n\nLiderança é a habilidade de influenciar pessoas para trabalharem entusiasticamente visando atingir os objetivos identificados como sendo para o bem comum.",
                    "Capítulo 2 - O Paradigma do Serviço\n\nLiderar é servir. O líder de sucesso satisfaz as necessidades legítimas de seus liderados, removendo obstáculos do caminho.",
                    "Capítulo 3 - Amor em Ação e Vontade\n\nAmor não é um sentimento passivo na liderança, mas um comportamento intencional baseado em compromisso, paciência, bondade e humildade."
                )
            )
        }

        val book3 = BookEntity(
            title = "O Monge e o Executivo - Liderança",
            author = "James C. Hunter",
            fileSizeFormatted = formatFileSize(file3.length()),
            filePath = file3.absolutePath,
            pageCount = 3,
            coverColorHex = "#059669"
        )

        val notes3 = listOf(
            NoteEntity(
                bookId = 0,
                bookTitle = "O Monge e o Executivo - Liderança",
                chapter = "Capítulo 2 - O Paradigma do Serviço",
                pageNumber = 2,
                directQuote = "Liderar é servir. O líder de sucesso satisfaz as necessidades legítimas de seus liderados, removendo obstáculos.",
                summary = "A liderança autêntica se fundamenta na inversão da pirâmide: ajudar a equipe a ter o que precisa para desempenhar um trabalho de excelência.",
                practicalApplication = "Fazer reuniões 1-on-1 semanais focando na pergunta: 'O que posso remover do seu caminho hoje?'",
                isApplied = false,
                tags = "#lideranca,#gestao,#trabalho_em_equipe"
            )
        )
        sampleList.add(book3 to notes3)

        return sampleList
    }

    private fun generateSamplePdf(
        file: File,
        title: String,
        author: String,
        pagesText: List<String>
    ) {
        val document = PdfDocument()

        val pageWidth = 595 // A4 dimensions in points
        val pageHeight = 842

        val titlePaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 22f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        val authorPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 14f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }

        val bodyPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }

        val headerPaint = Paint().apply {
            color = Color.rgb(37, 99, 235)
            textSize = 10f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val footerPaint = Paint().apply {
            color = Color.rgb(148, 163, 184)
            textSize = 10f
            isAntiAlias = true
        }

        pagesText.forEachIndexed { index, text ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            // Background
            canvas.drawColor(Color.rgb(252, 252, 253))

            // Header line
            canvas.drawText("CADERNO DE LEITURA ATIVA  •  $title", 40f, 40f, headerPaint)
            val linePaint = Paint().apply {
                color = Color.rgb(226, 232, 240)
                strokeWidth = 1f
            }
            canvas.drawLine(40f, 48f, (pageWidth - 40).toFloat(), 48f, linePaint)

            var yPos = 90f

            if (index == 0) {
                canvas.drawText(title, 40f, yPos, titlePaint)
                yPos += 28f
                canvas.drawText("Autor: $author", 40f, yPos, authorPaint)
                yPos += 45f
            }

            // Draw multi-line text
            val lines = text.split("\n")
            for (line in lines) {
                if (line.trim().isEmpty()) {
                    yPos += 16f
                    continue
                }

                // Wrap text if needed
                val words = line.split(" ")
                var currentLine = ""
                for (word in words) {
                    val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                    val measure = bodyPaint.measureText(testLine)
                    if (measure > (pageWidth - 80)) {
                        canvas.drawText(currentLine, 40f, yPos, bodyPaint)
                        yPos += 20f
                        currentLine = word
                    } else {
                        currentLine = testLine
                    }
                }
                if (currentLine.isNotEmpty()) {
                    canvas.drawText(currentLine, 40f, yPos, bodyPaint)
                    yPos += 22f
                }
            }

            // Footer
            canvas.drawLine(40f, (pageHeight - 50).toFloat(), (pageWidth - 40).toFloat(), (pageHeight - 50).toFloat(), linePaint)
            canvas.drawText("Página ${index + 1} de ${pagesText.size}", (pageWidth - 100).toFloat(), (pageHeight - 30).toFloat(), footerPaint)

            document.finishPage(page)
        }

        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
    }

    /**
     * Render a page of a PDF file into a Bitmap
     */
    fun renderPage(filePath: String, pageIndex: Int, zoomScale: Float = 1.0f): Bitmap? {
        val file = File(filePath)
        if (!file.exists()) return null

        return try {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val validIndex = pageIndex.coerceIn(0, renderer.pageCount - 1)
            val page = renderer.openPage(validIndex)

            val baseWidth = (page.width * 1.5f * zoomScale).toInt().coerceAtLeast(300)
            val baseHeight = (page.height * 1.5f * zoomScale).toInt().coerceAtLeast(400)

            val bitmap = Bitmap.createBitmap(baseWidth, baseHeight, Bitmap.Config.ARGB_8888)
            // Fill background with white
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            page.close()
            renderer.close()
            pfd.close()

            bitmap
        } catch (e: Exception) {
            Log.e(TAG, "Error rendering PDF page $pageIndex for $filePath", e)
            null
        }
    }

    /**
     * Get total page count of PDF file
     */
    fun getPageCount(filePath: String): Int {
        val file = File(filePath)
        if (!file.exists()) return 1
        return try {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val count = renderer.pageCount
            renderer.close()
            pfd.close()
            count
        } catch (e: Exception) {
            1
        }
    }

    /**
     * Save an imported URI to local files directory and return BookEntity info
     */
    fun importPdfFromUri(context: Context, uri: Uri): BookEntity? {
        return try {
            val contentResolver = context.contentResolver
            val fileName = getFileNameFromUri(context, uri) ?: "Documento_Importado.pdf"
            val targetFile = File(context.filesDir, "imported_${System.currentTimeMillis()}_$fileName")

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            val pageCount = getPageCount(targetFile.absolutePath)
            val cleanTitle = fileName.removeSuffix(".pdf").replace("_", " ")

            BookEntity(
                title = cleanTitle,
                author = "Autor Desconhecido",
                fileSizeFormatted = formatFileSize(targetFile.length()),
                filePath = targetFile.absolutePath,
                pageCount = pageCount,
                coverColorHex = "#4F46E5"
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error importing PDF from URI $uri", e)
            null
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (index != -1) result = it.getString(index)
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }

    /**
     * Export a local PDF file to an external Uri selected by the user
     */
    fun exportFileToUri(context: Context, sourceFilePath: String, targetUri: Uri): Boolean {
        return try {
            val sourceFile = File(sourceFilePath)
            if (!sourceFile.exists()) return false
            context.contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                sourceFile.inputStream().use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting file $sourceFilePath to URI $targetUri", e)
            false
        }
    }

    /**
     * Export a formatted text report of active reading notes to a target Uri
     */
    fun exportNotesReportToUri(context: Context, notes: List<NoteEntity>, targetUri: Uri): Boolean {
        return try {
            val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale("pt", "BR"))
            val now = dateFormat.format(java.util.Date())

            val reportBuilder = StringBuilder()
            reportBuilder.append("====================================================\n")
            reportBuilder.append("       CADERNO DE LEITURA ATIVA - RELATÓRIO\n")
            reportBuilder.append("       Data de Geração: $now\n")
            reportBuilder.append("       Total de Notas: ${notes.size}\n")
            reportBuilder.append("====================================================\n\n")

            val groupedByBook = notes.groupBy { it.bookTitle }
            groupedByBook.forEach { (bookTitle, bookNotes) ->
                reportBuilder.append("----------------------------------------------------\n")
                reportBuilder.append("📚 LIVRO: $bookTitle\n")
                reportBuilder.append("----------------------------------------------------\n\n")

                bookNotes.forEachIndexed { index, note ->
                    reportBuilder.append("(#${index + 1}) [${note.chapter} - Página ${note.pageNumber}]\n")
                    if (note.directQuote.isNotBlank()) {
                        reportBuilder.append("💬 CITAÇÃO DIRETA:\n")
                        reportBuilder.append("   \"${note.directQuote}\"\n\n")
                    }
                    if (note.summary.isNotBlank()) {
                        reportBuilder.append("💡 O QUE ENTENDI:\n")
                        reportBuilder.append("   ${note.summary}\n\n")
                    }
                    if (note.practicalApplication.isNotBlank()) {
                        val status = if (note.isApplied) "✓ [CONCLUÍDO]" else "⏳ [PENDENTE]"
                        reportBuilder.append("🎯 APLICAÇÃO PRÁTICA ($status):\n")
                        reportBuilder.append("   ${note.practicalApplication}\n\n")
                    }
                    if (note.tags.isNotBlank()) {
                        reportBuilder.append("🏷️ TAGS: ${note.tags}\n")
                    }
                    reportBuilder.append("\n----------------------------------------------------\n\n")
                }
            }

            context.contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                outputStream.write(reportBuilder.toString().toByteArray(Charsets.UTF_8))
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error exporting notes report to URI $targetUri", e)
            false
        }
    }
}
