package com.example.data.rag

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.DocumentChunk
import com.example.data.model.LibraryDocument
import com.example.data.model.QaEntry
import com.example.data.model.QualityTopic
import com.example.data.model.RagRetrievedItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipInputStream

data class ExtractedFileContent(
    val fileName: String,
    val fileType: String,
    val extractedText: String,
    val pageBitmapsForOcr: List<Bitmap> = emptyList(),
    val extractionNote: String = ""
)

object DocumentParserAndRag {

    fun getFileName(context: Context, uri: Uri): String {
        var name = "document.txt"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIdx) ?: name
            }
        }
        return name
    }

    fun detectFileType(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").uppercase()
        return when (ext) {
            "PDF", "DOC", "DOCX", "XLS", "XLSX", "PPT", "PPTX", "TXT" -> ext
            "MD", "CSV" -> "TXT"
            else -> "TXT"
        }
    }

    suspend fun extractFileContent(context: Context, uri: Uri): ExtractedFileContent =
        withContext(Dispatchers.IO) {
            val fileName = getFileName(context, uri)
            val fileType = detectFileType(fileName)

            when (fileType) {
                "TXT" -> {
                    val text = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(StandardCharsets.UTF_8).readText()
                    }.orEmpty()
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = fileType,
                        extractedText = text.trim()
                    )
                }
                "DOCX" -> {
                    val bytes = readBytes(context, uri)
                    val text = extractFromZipXml(bytes, targetPrefix = "word/document", textTag = "t")
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = fileType,
                        extractedText = text.trim()
                    )
                }
                "XLSX" -> {
                    val bytes = readBytes(context, uri)
                    val shared = extractFromZipXml(bytes, targetPrefix = "xl/sharedStrings", textTag = "t")
                    val sheets = extractFromZipXml(bytes, targetPrefix = "xl/worksheets/sheet", textTag = "v")
                    val combined = listOf(shared, sheets).filter { it.isNotBlank() }.joinToString("\n")
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = fileType,
                        extractedText = combined.trim()
                    )
                }
                "PPTX" -> {
                    val bytes = readBytes(context, uri)
                    val text = extractFromZipXml(bytes, targetPrefix = "ppt/slides/slide", textTag = "t")
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = fileType,
                        extractedText = text.trim()
                    )
                }
                "PDF" -> {
                    val bitmaps = renderPdfPages(context, uri, maxPages = 6)
                    val rawFallback = readBytes(context, uri).let { extractPrintableTextFallback(it) }
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = "PDF",
                        extractedText = rawFallback,
                        pageBitmapsForOcr = bitmaps,
                        extractionNote = if (bitmaps.isNotEmpty()) {
                            "سيتم استخراج النص من صفحات PDF عبر القراءة البصرية الذكية."
                        } else {
                            "تعذر فتح صفحات PDF بالمعاينة المباشرة، يمكنك مراجعة أو لصق النص قبل الفهرسة."
                        }
                    )
                }
                else -> {
                    // Legacy binary formats: DOC, XLS, PPT
                    val bytes = readBytes(context, uri)
                    val fallback = extractPrintableTextFallback(bytes)
                    ExtractedFileContent(
                        fileName = fileName,
                        fileType = fileType,
                        extractedText = fallback,
                        extractionNote = "ملف $fileType قديم: تم استخراج النصوص المتاحة، ويمكنك استكمال أو تعديل النص قبل الفهرسة."
                    )
                }
            }
        }

    private fun readBytes(context: Context, uri: Uri): ByteArray {
        return context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
    }

    private fun renderPdfPages(context: Context, uri: Uri, maxPages: Int): List<Bitmap> {
        val result = mutableListOf<Bitmap>()
        try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = minOf(renderer.pageCount, maxPages)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val scale = 2
                            val width = (page.width * scale).coerceAtMost(1400)
                            val height = (page.height * scale).coerceAtMost(2000)
                            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            Canvas(bmp).drawColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            result.add(bmp)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Return whatever pages were rendered cleanly
        }
        return result
    }

    private fun extractFromZipXml(
        zipBytes: ByteArray,
        targetPrefix: String,
        textTag: String
    ): String {
        if (zipBytes.isEmpty()) return ""
        val sb = StringBuilder()
        try {
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory && entry.name.startsWith(targetPrefix) && entry.name.endsWith(".xml")) {
                        val xmlBytes = zis.readBytes()
                        sb.append(parseXmlText(ByteArrayInputStream(xmlBytes), textTag)).append('\n')
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } catch (_: Exception) {
            return ""
        }
        return sb.toString()
    }

    private fun parseXmlText(input: InputStream, textTag: String): String {
        val out = StringBuilder()
        try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = true
            val parser = factory.newPullParser()
            parser.setInput(input, "UTF-8")
            var event = parser.eventType
            var insideTarget = false
            while (event != XmlPullParser.END_DOCUMENT) {
                when (event) {
                    XmlPullParser.START_TAG -> {
                        if (parser.name == textTag) {
                            insideTarget = true
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (insideTarget) {
                            val txt = parser.text.orEmpty()
                            if (txt.isNotBlank()) {
                                out.append(txt).append(' ')
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == textTag) {
                            insideTarget = false
                        } else if (parser.name == "p" || parser.name == "si" || parser.name == "row") {
                            out.append('\n')
                        }
                    }
                }
                event = parser.next()
            }
        } catch (_: Exception) {
            return out.toString()
        }
        return out.toString()
    }

    private fun extractPrintableTextFallback(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        val utf8 = String(bytes, StandardCharsets.UTF_8)
        val regex = Regex("[\\u0600-\\u06FFa-zA-Z0-9\\s.,:;!?()\\-/]{12,}")
        return regex.findAll(utf8)
            .map { it.value.trim() }
            .filter { it.any { ch -> ch in '\u0600'..'\u06FF' || ch.isLetter() } }
            .distinct()
            .take(80)
            .joinToString("\n")
    }

    fun chunkText(text: String, maxChars: Int = 1100, overlap: Int = 160): List<String> {
        val cleaned = text.replace(Regex("\\s+"), " ").trim()
        if (cleaned.isEmpty()) return emptyList()
        if (cleaned.length <= maxChars) return listOf(cleaned)

        val chunks = mutableListOf<String>()
        var start = 0
        while (start < cleaned.length) {
            val end = minOf(start + maxChars, cleaned.length)
            val slice = cleaned.substring(start, end).trim()
            if (slice.isNotEmpty()) chunks.add(slice)
            if (end >= cleaned.length) break
            start = (end - overlap).coerceAtLeast(start + 1)
        }
        return chunks
    }

    fun normalizeArabic(text: String): String {
        return text.lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "") // remove tashkeel
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(Regex("[^\\u0600-\\u06FFa-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun retrieveRelevantContext(
        query: String,
        chunks: List<DocumentChunk>,
        documents: List<LibraryDocument>,
        topics: List<QualityTopic>,
        qaEntries: List<QaEntry>,
        topK: Int = 6
    ): List<RagRetrievedItem> {
        val normalizedQuery = normalizeArabic(query)
        val queryTokens = normalizedQuery.split(" ")
            .filter { it.length >= 2 }
            .distinct()

        if (queryTokens.isEmpty()) return emptyList()

        val scored = mutableListOf<RagRetrievedItem>()

        // 1. Score Official Document Chunks (Highest priority in RAG)
        val docMap = documents.associateBy { it.id }
        for (chunk in chunks) {
            val doc = docMap[chunk.docId]
            val haystack = normalizeArabic("${chunk.docTitle} ${doc?.category.orEmpty()} ${chunk.content}")
            val score = computeScore(queryTokens, normalizedQuery, haystack, boost = 1.6)
            if (score > 0.0) {
                scored.add(
                    RagRetrievedItem(
                        sourceTitle = chunk.docTitle,
                        sourceMeta = "وثيقة رسمية • ${chunk.issuer} (${chunk.issueYear}) • فقرة ${chunk.chunkIndex + 1}",
                        content = chunk.content,
                        score = score,
                        isOfficialDocument = true
                    )
                )
            }
        }

        // 2. Score Library Document previews if chunks weren't loaded yet
        for (doc in documents) {
            if (chunks.none { it.docId == doc.id } && doc.contentPreview.isNotBlank()) {
                val haystack = normalizeArabic("${doc.title} ${doc.category} ${doc.description} ${doc.contentPreview}")
                val score = computeScore(queryTokens, normalizedQuery, haystack, boost = 1.4)
                if (score > 0.0) {
                    scored.add(
                        RagRetrievedItem(
                            sourceTitle = doc.title,
                            sourceMeta = "وثيقة بالمكتبة • ${doc.issuer} (${doc.issueYear})",
                            content = doc.contentPreview,
                            score = score,
                            isOfficialDocument = true
                        )
                    )
                }
            }
        }

        // 3. Score Curated QA Entries
        for (qa in qaEntries) {
            val haystack = normalizeArabic("${qa.question} ${qa.topicCategory} ${qa.answer}")
            val score = computeScore(queryTokens, normalizedQuery, haystack, boost = 1.25)
            if (score > 0.0) {
                scored.add(
                    RagRetrievedItem(
                        sourceTitle = qa.question,
                        sourceMeta = "سؤال وجواب معتمد • ${qa.topicCategory} • المرجع: ${qa.referenceSource.ifBlank { "قاعدة المعرفة الداخلية" }}",
                        content = qa.answer,
                        score = score,
                        isOfficialDocument = false
                    )
                )
            }
        }

        // 4. Score Quality Topics
        for (topic in topics) {
            val haystack = normalizeArabic("${topic.title} ${topic.category} ${topic.officialInfo} ${topic.simplifiedExplanation}")
            val score = computeScore(queryTokens, normalizedQuery, haystack, boost = 1.15)
            if (score > 0.0) {
                scored.add(
                    RagRetrievedItem(
                        sourceTitle = topic.title,
                        sourceMeta = "موضوع جودة • ${topic.category} • المرجع: ${topic.referenceSource.ifBlank { "ملخص توعوي" }}",
                        content = "المعلومة الرسمية: ${topic.officialInfo}\nالشرح التوضيحي: ${topic.simplifiedExplanation}",
                        score = score,
                        isOfficialDocument = false
                    )
                )
            }
        }

        return scored.sortedByDescending { it.score }.take(topK)
    }

    private fun computeScore(
        queryTokens: List<String>,
        normalizedQuery: String,
        haystack: String,
        boost: Double
    ): Double {
        if (haystack.isBlank()) return 0.0
        var hits = 0.0
        for (token in queryTokens) {
            if (haystack.contains(token)) {
                hits += 1.0
                if (token.length >= 4) hits += 0.35
            }
        }
        if (haystack.contains(normalizedQuery)) {
            hits += 2.5
        }
        return hits * boost
    }
}
