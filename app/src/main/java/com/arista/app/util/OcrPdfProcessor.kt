package com.arista.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class OcrPdfResult(
    val pageCount: Int,
    val ocrText: String
)

object OcrPdfProcessor {

    /**
     * Copies the ML Kit scanned PDF, runs offline OCR on every page, and writes a
     * Searchable PDF (crisp scanned image + aligned invisible text layer) plus a page-0 thumbnail.
     */
    suspend fun processToSearchablePdf(
        context: Context,
        sourceUri: Uri,
        targetPdf: File,
        thumbFile: File
    ): OcrPdfResult {
        val tempFile = File.createTempFile("scanin_raw_", ".pdf", context.cacheDir)
        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Cannot open scanned PDF stream")

            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val pdfDocument = PdfDocument()
            val extractedPages = mutableListOf<String>()
            var pageCount = 1

            try {
                ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        pageCount = renderer.pageCount.coerceAtLeast(1)

                        for (index in 0 until renderer.pageCount) {
                            renderer.openPage(index).use { page ->
                                val targetWidth = 1654
                                val targetHeight = ((targetWidth.toFloat() / page.width.coerceAtLeast(1)) * page.height)
                                    .toInt()
                                    .coerceAtLeast(1)

                                val bitmap = Bitmap.createBitmap(
                                    targetWidth,
                                    targetHeight,
                                    Bitmap.Config.ARGB_8888
                                )
                                try {
                                    bitmap.eraseColor(Color.WHITE)
                                    page.render(
                                        bitmap,
                                        null,
                                        null,
                                        PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                                    )

                                    if (index == 0) {
                                        saveThumbnail(bitmap, thumbFile)
                                    }

                                    val recognized = runCatching {
                                        recognizer.process(InputImage.fromBitmap(bitmap, 0)).awaitResult()
                                    }.getOrNull()

                                    val pdfPage = pdfDocument.startPage(
                                        PdfDocument.PageInfo.Builder(
                                            targetWidth,
                                            targetHeight,
                                            index + 1
                                        ).create()
                                    )
                                    pdfPage.canvas.drawBitmap(bitmap, 0f, 0f, null)

                                    if (recognized != null && recognized.text.isNotBlank()) {
                                        drawSearchableTextLayer(pdfPage.canvas, recognized)
                                        extractedPages.add(recognized.text.trim())
                                    }

                                    pdfDocument.finishPage(pdfPage)
                                } finally {
                                    bitmap.recycle()
                                }
                            }
                        }
                    }
                }

                FileOutputStream(targetPdf).use { out ->
                    pdfDocument.writeTo(out)
                }
            } finally {
                pdfDocument.close()
                recognizer.close()
            }

            val combinedText = extractedPages.joinToString(separator = "\n\n").trim()
            return OcrPdfResult(
                pageCount = pageCount,
                ocrText = combinedText
            )
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun saveThumbnail(pageBitmap: Bitmap, thumbFile: File) {
        val thumbWidth = 320
        val thumbHeight = ((thumbWidth.toFloat() / pageBitmap.width.coerceAtLeast(1)) * pageBitmap.height)
            .toInt()
            .coerceIn(180, 520)
        val scaled = Bitmap.createScaledBitmap(pageBitmap, thumbWidth, thumbHeight, true)
        try {
            FileOutputStream(thumbFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 90, out)
            }
        } finally {
            if (scaled != pageBitmap) {
                scaled.recycle()
            }
        }
    }

    private fun drawSearchableTextLayer(canvas: android.graphics.Canvas, text: Text) {
        val paint = Paint().apply {
            // Near-zero alpha ensures Skia writes PDF text operators without showing visually.
            color = Color.argb(1, 0, 0, 0)
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        for (block in text.textBlocks) {
            for (line in block.lines) {
                val box: Rect = line.boundingBox ?: continue
                val content = line.text
                if (content.isBlank() || box.height() <= 0 || box.width() <= 0) continue

                paint.textScaleX = 1f
                paint.textSize = (box.height() * 0.85f).coerceAtLeast(8f)
                val measuredWidth = paint.measureText(content)
                if (measuredWidth > 0f) {
                    paint.textScaleX = (box.width().toFloat() / measuredWidth).coerceIn(0.4f, 2.5f)
                }
                canvas.drawText(content, box.left.toFloat(), box.bottom.toFloat(), paint)
            }
        }
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { error ->
            if (cont.isActive) cont.resumeWithException(error)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }
}
