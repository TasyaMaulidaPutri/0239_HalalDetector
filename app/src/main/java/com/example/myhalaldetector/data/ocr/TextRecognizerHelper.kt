package com.example.myhalaldetector.data.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Membaca teks dari foto label komposisi memakai ML Kit Text Recognition.
 * Proses berjalan di perangkat (on-device), tanpa internet.
 */
class TextRecognizerHelper(private val context: Context) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /** Mengembalikan seluruh teks yang terbaca dari foto. */
    suspend fun recognize(imageUri: Uri): String {
        // fromFilePath juga membaca rotasi foto (EXIF) agar teks tidak terbaca miring
        val image = InputImage.fromFilePath(context, imageUri)
        return suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { result -> cont.resume(result.text) }
                .addOnFailureListener { error -> cont.resumeWithException(error) }
        }
    }
}