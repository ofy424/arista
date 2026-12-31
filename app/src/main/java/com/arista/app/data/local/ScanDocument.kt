package com.arista.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_documents")
data class ScanDocument(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fileName: String,
    val createdAt: Long,
    val pageCount: Int,
    val filePath: String,
    val thumbnailPath: String,
    val ocrText: String = ""
)
