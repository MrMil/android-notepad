package com.notepad.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NoteFile(
    val name: String,
    val lastModified: Long,
    val size: Long
) {
    val displayName: String
        get() = name.removeSuffix(".txt")

    val formattedDate: String
        get() {
            val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return formatter.format(Date(lastModified))
        }

    val formattedSize: String
        get() = when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            else -> "${size / (1024 * 1024)} MB"
        }
}

class FileRepository(private val context: Context) {

    private val notesDirectory: File
        get() = context.filesDir

    /**
     * Get all text files in the app's directory
     */
    suspend fun getFiles(): List<NoteFile> = withContext(Dispatchers.IO) {
        notesDirectory.listFiles()
            ?.filter { it.isFile && it.extension == "txt" }
            ?.map { file ->
                NoteFile(
                    name = file.name,
                    lastModified = file.lastModified(),
                    size = file.length()
                )
            }
            ?.sortedByDescending { it.lastModified }
            ?: emptyList()
    }

    /**
     * Save content to a file
     * @param fileName The name of the file (without extension)
     * @param content The text content to save
     */
    suspend fun saveFile(fileName: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val sanitizedName = sanitizeFileName(fileName)
            val file = File(notesDirectory, "$sanitizedName.txt")
            file.writeText(content)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Read content from a file
     * @param fileName The full name of the file (with extension)
     */
    suspend fun readFile(fileName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val file = File(notesDirectory, fileName)
            if (!file.exists()) {
                return@withContext Result.failure(Exception("File not found"))
            }
            Result.success(file.readText())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a file
     * @param fileName The full name of the file (with extension)
     */
    suspend fun deleteFile(fileName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(notesDirectory, fileName)
            if (file.exists()) {
                file.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Check if a file with the given name exists
     * @param fileName The name of the file (without extension)
     */
    suspend fun fileExists(fileName: String): Boolean = withContext(Dispatchers.IO) {
        val sanitizedName = sanitizeFileName(fileName)
        File(notesDirectory, "$sanitizedName.txt").exists()
    }

    /**
     * Sanitize file name to remove invalid characters
     */
    private fun sanitizeFileName(name: String): String {
        return name
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim()
            .take(100) // Limit file name length
    }
}
