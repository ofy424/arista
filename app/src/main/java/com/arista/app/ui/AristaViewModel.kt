package com.arista.app.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.arista.app.data.ScanRepository
import com.arista.app.data.local.ScanDocument
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingScan(
    val pdfUri: Uri,
    val pageCount: Int,
    val defaultFileName: String
)

class AristaViewModel(
    private val repository: ScanRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val documents: StateFlow<List<ScanDocument>> = _searchQuery
        .flatMapLatest { query -> repository.observeDocuments(query) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _pendingScan = MutableStateFlow<PendingScan?>(null)
    val pendingScan: StateFlow<PendingScan?> = _pendingScan.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onScanCompleted(pdfUri: Uri, pageCount: Int) {
        _pendingScan.value = PendingScan(
            pdfUri = pdfUri,
            pageCount = pageCount,
            defaultFileName = ScanRepository.generateDefaultFileName()
        )
    }

    fun dismissPendingScan() {
        _pendingScan.value = null
    }

    fun savePendingScan(
        fileName: String,
        onSuccess: (ScanDocument) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val pending = _pendingScan.value ?: return
        if (_isSaving.value) return

        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveScannedPdf(
                pdfUri = pending.pdfUri,
                rawFileName = fileName,
                reportedPageCount = pending.pageCount
            )
            _isSaving.value = false
            result.onSuccess { saved ->
                _pendingScan.value = null
                onSuccess(saved)
            }.onFailure { err ->
                onError(err)
            }
        }
    }

    fun renameDocument(document: ScanDocument, newName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.renameDocument(document.id, newName)
            onDone()
        }
    }

    fun deleteDocument(document: ScanDocument, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteDocument(document)
            onDone()
        }
    }

    suspend fun getDocumentById(id: Long): ScanDocument? {
        return repository.getDocumentById(id)
    }

    class Factory(private val repository: ScanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AristaViewModel(repository) as T
        }
    }
}
