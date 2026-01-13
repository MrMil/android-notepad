package com.notepad.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.notepad.data.FileRepository
import com.notepad.data.NoteFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FileListState(
    val files: List<NoteFile> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class EditorState(
    val fileName: String? = null,      // null for new file
    val originalFileName: String? = null,
    val content: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saveSuccess: Boolean = false
)

class NotepadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FileRepository(application)

    // File List State
    private val _fileListState = MutableStateFlow(FileListState())
    val fileListState: StateFlow<FileListState> = _fileListState.asStateFlow()

    // Editor State
    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    init {
        loadFiles()
    }

    /**
     * Load all files from storage
     */
    fun loadFiles() {
        viewModelScope.launch {
            _fileListState.value = _fileListState.value.copy(isLoading = true, error = null)
            try {
                val files = repository.getFiles()
                _fileListState.value = FileListState(files = files, isLoading = false)
            } catch (e: Exception) {
                _fileListState.value = FileListState(
                    isLoading = false,
                    error = e.message ?: "Failed to load files"
                )
            }
        }
    }

    /**
     * Delete a file
     */
    fun deleteFile(fileName: String) {
        viewModelScope.launch {
            repository.deleteFile(fileName)
            loadFiles()
        }
    }

    /**
     * Prepare editor for a new file
     */
    fun newFile() {
        _editorState.value = EditorState()
    }

    /**
     * Open an existing file for editing
     */
    fun openFile(fileName: String) {
        viewModelScope.launch {
            _editorState.value = EditorState(isLoading = true)
            repository.readFile(fileName).fold(
                onSuccess = { content ->
                    _editorState.value = EditorState(
                        fileName = fileName.removeSuffix(".txt"),
                        originalFileName = fileName,
                        content = content,
                        isLoading = false
                    )
                },
                onFailure = { error ->
                    _editorState.value = EditorState(
                        isLoading = false,
                        error = error.message ?: "Failed to open file"
                    )
                }
            )
        }
    }

    /**
     * Update the content in the editor
     */
    fun updateContent(content: String) {
        _editorState.value = _editorState.value.copy(content = content)
    }

    /**
     * Save the current file
     */
    fun saveFile(fileName: String) {
        viewModelScope.launch {
            _editorState.value = _editorState.value.copy(isSaving = true, error = null)

            val content = _editorState.value.content
            repository.saveFile(fileName, content).fold(
                onSuccess = {
                    _editorState.value = _editorState.value.copy(
                        fileName = fileName,
                        originalFileName = "$fileName.txt",
                        isSaving = false,
                        saveSuccess = true
                    )
                    loadFiles()
                },
                onFailure = { error ->
                    _editorState.value = _editorState.value.copy(
                        isSaving = false,
                        error = error.message ?: "Failed to save file"
                    )
                }
            )
        }
    }

    /**
     * Check if a file name already exists
     */
    suspend fun fileExists(fileName: String): Boolean {
        return repository.fileExists(fileName)
    }

    /**
     * Reset save success flag
     */
    fun resetSaveSuccess() {
        _editorState.value = _editorState.value.copy(saveSuccess = false)
    }

    /**
     * Clear any error messages
     */
    fun clearError() {
        _editorState.value = _editorState.value.copy(error = null)
        _fileListState.value = _fileListState.value.copy(error = null)
    }
}
