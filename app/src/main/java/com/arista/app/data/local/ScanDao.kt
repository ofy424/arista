package com.arista.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_documents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ScanDocument>>

    @Query(
        "SELECT * FROM scan_documents " +
            "WHERE fileName LIKE '%' || :query || '%' OR ocrText LIKE '%' || :query || '%' " +
            "ORDER BY createdAt DESC"
    )
    fun searchByName(query: String): Flow<List<ScanDocument>>

    @Query("SELECT * FROM scan_documents WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ScanDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: ScanDocument): Long

    @Query("UPDATE scan_documents SET fileName = :newName WHERE id = :id")
    suspend fun updateName(id: Long, newName: String)

    @Delete
    suspend fun delete(document: ScanDocument)
}
