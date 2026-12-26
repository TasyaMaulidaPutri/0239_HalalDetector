package com.example.myhalaldetector.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Menyimpan & membaca foto label komposisi di penyimpanan internal aplikasi
 * (filesDir/scans). Lokasi file ini yang dikirim sebagai image_path ke backend.
 */
class ImageStorage(private val context: Context) {

    private val scanDir: File
        get() = File(context.filesDir, "scans").apply { mkdirs() }

    private fun newFile() = File(scanDir, "scan_${System.currentTimeMillis()}.jpg")

    /** Membuat file kosong untuk diisi aplikasi kamera, beserta Uri FileProvider-nya. */
    fun createCameraFile(): Pair<File, Uri> {
        val file = newFile()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    /** Menyalin foto dari galeri ke penyimpanan aplikasi agar tetap ada walau foto aslinya dihapus. */
    suspend fun copyFromGallery(source: Uri): File = withContext(Dispatchers.IO) {
        val file = newFile()
        val input = context.contentResolver.openInputStream(source)
            ?: error("Foto tidak bisa dibuka")
        input.use { stream -> file.outputStream().use { stream.copyTo(it) } }
        file
    }

    /** Menghapus foto, mis. saat hasil scan batal disimpan. */
    suspend fun delete(path: String) = withContext(Dispatchers.IO) {
        File(path).delete()
    }
}