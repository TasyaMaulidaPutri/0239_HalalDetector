package com.example.myhalaldetector.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- POST /analyze ----------

data class AnalyzeRequest(
    @SerializedName("ocr_text") val ocrText: String,
)

/** Hasil analisis satu bahan dari Gemini (lewat backend). */
data class IngredientResultDto(
    @SerializedName("ingredient_name") val ingredientName: String,
    val status: String, // "halal" | "haram" | "syubhat" | "tidak_dikenal"
    @SerializedName("needs_verification") val needsVerification: Boolean,
    val explanation: String?,
    @SerializedName("is_avoided") val isAvoided: Boolean,
    @SerializedName("avoid_reason") val avoidReason: String?,
)

data class AnalyzeResultDto(
    @SerializedName("overall_status") val overallStatus: String, // "halal" | "haram" | "syubhat"
    @SerializedName("has_avoided") val hasAvoided: Boolean,
    val ingredients: List<IngredientResultDto>,
    val disclaimer: String?,
)

// ---------- POST /scans (simpan ke riwayat) ----------

data class ScanDetailRequest(
    @SerializedName("ingredient_name") val ingredientName: String,
    val status: String,
    val explanation: String?,
    @SerializedName("is_avoided") val isAvoided: Boolean,
    @SerializedName("avoid_reason") val avoidReason: String?,
)

data class CreateScanRequest(
    @SerializedName("product_name") val productName: String? = null,
    val brand: String? = null,
    val category: String? = null,
    @SerializedName("image_path") val imagePath: String,
    @SerializedName("ocr_text") val ocrText: String,
    val note: String? = null,
    @SerializedName("is_favorite") val isFavorite: Boolean = false,
    val details: List<ScanDetailRequest>,
)

// ---------- Data riwayat dari backend (dipakai juga di tahap 6) ----------

data class ScanDetailDto(
    val id: Int,
    @SerializedName("ingredient_name") val ingredientName: String,
    val status: String,
    val explanation: String?,
    @SerializedName("is_avoided") val isAvoided: Boolean,
    @SerializedName("avoid_reason") val avoidReason: String?,
)

data class ScanDto(
    val id: Int,
    @SerializedName("product_name") val productName: String?,
    val brand: String?,
    val category: String?,
    @SerializedName("image_path") val imagePath: String,
    @SerializedName("ocr_text") val ocrText: String?,
    @SerializedName("overall_status") val overallStatus: String,
    @SerializedName("is_favorite") val isFavorite: Boolean,
    val note: String?,
    @SerializedName("scanned_at") val scannedAt: String?,
    val details: List<ScanDetailDto>?,
)


// ---------- PATCH /scans/{id} & POST /scans/bulk-delete ----------

/** Field null tidak ikut dikirim; string kosong "" berarti field dikosongkan. */
data class UpdateScanRequest(
    @SerializedName("product_name") val productName: String? = null,
    val brand: String? = null,
    val category: String? = null,
    val note: String? = null,
    @SerializedName("is_favorite") val isFavorite: Boolean? = null,
)

data class BulkDeleteRequest(
    val ids: List<Int>,
)

data class BulkDeleteResultDto(
    val deleted: Int,
)