package com.arista.app.data

import android.content.Context
import android.net.Uri
import com.arista.app.data.local.ScanDao
import com.arista.app.data.local.ScanDocument
import com.arista.app.util.OcrPdfProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ScanRepository(
    private val context: Context,
    private val scanDao: ScanDao
) {
    private val scansDir: File
        get() = File(context.filesDir, "scans").apply { mkdirs() }

    private val thumbnailsDir: File
        get() = File(context.filesDir, "thumbnails").apply { mkdirs() }

    fun observeDocuments(query: String): Flow<List<ScanDocument>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            scanDao.observeAll()
        } else {
            scanDao.searchByName(trimmed)
        }
    }

    suspend fun getDocumentById(id: Long): ScanDocument? = withContext(Dispatchers.IO) {
        scanDao.getById(id)
    }

    suspend fun saveScannedPdf(
        pdfUri: Uri,
        rawFileName: String,
        reportedPageCount: Int
    ): Result<ScanDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanName = sanitizeDisplayName(rawFileName)
            val storageKey = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
            val targetPdf = File(scansDir, "$storageKey.pdf")
            val thumbFile = File(thumbnailsDir, "$storageKey.png")

            val ocrResult = OcrPdfProcessor.processToSearchablePdf(
                context = context,
                sourceUri = pdfUri,
                targetPdf = targetPdf,
                thumbFile = thumbFile
            )

            val document = ScanDocument(
                fileName = cleanName,
                createdAt = System.currentTimeMillis(),
                pageCount = ocrResult.pageCount.coerceAtLeast(reportedPageCount.coerceAtLeast(1)),
                filePath = targetPdf.absolutePath,
                thumbnailPath = thumbFile.absolutePath,
                ocrText = ocrResult.ocrText
            )
            val insertedId = scanDao.insert(document)
            document.copy(id = insertedId)
        }
    }

    suspend fun renameDocument(id: Long, newName: String) = withContext(Dispatchers.IO) {
        scanDao.updateName(id, sanitizeDisplayName(newName))
    }

    suspend fun deleteDocument(document: ScanDocument) = withContext(Dispatchers.IO) {
        runCatching { File(document.filePath).delete() }
        runCatching { File(document.thumbnailPath).delete() }
        scanDao.delete(document)
    }

    companion object {
        fun generateDefaultFileName(): String {
            val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
            return "ARISTA_${formatter.format(Date())}"
        }

        fun sanitizeDisplayName(input: String): String {
            val stripped = input.trim()
                .removeSuffix(".pdf")
                .removeSuffix(".PDF")
                .replace(Regex("[\\\\/:*?\"<>|]"), "_")
                .trim()
            return stripped.ifEmpty { generateDefaultFileName() }
        }
    }
}
