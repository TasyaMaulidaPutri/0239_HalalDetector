package com.example.myhalaldetector.data.repository

import com.example.myhalaldetector.data.remote.ApiService
import com.example.myhalaldetector.data.remote.dto.AnalyzeRequest
import com.example.myhalaldetector.data.remote.dto.AnalyzeResultDto
import com.example.myhalaldetector.data.remote.dto.CreateScanRequest
import com.example.myhalaldetector.data.remote.dto.ScanDetailRequest
import com.example.myhalaldetector.data.remote.dto.ScanDto
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.safeApiCall

/** Sumber data fitur Scan: analisis komposisi & simpan hasil ke riwayat (REQ-SCAN). */
class ScanRepository(private val api: ApiService) {

    suspend fun analyze(ocrText: String): Resource<AnalyzeResultDto> =
        when (val result = safeApiCall { api.analyze(AnalyzeRequest(ocrText.trim())) }) {
            is Resource.Success -> Resource.Success(result.data.data!!, result.data.message)
            is Resource.Error -> result
        }

    suspend fun saveScan(
        imagePath: String,
        ocrText: String,
        productName: String,
        brand: String,
        category: String,
        analysis: AnalyzeResultDto,
    ): Resource<ScanDto> {
        val body = CreateScanRequest(
            productName = productName.trim().ifBlank { null },
            brand = brand.trim().ifBlank { null },
            category = category.trim().ifBlank { null },
            imagePath = imagePath,
            ocrText = ocrText.trim(),
            details = analysis.ingredients.map {
                ScanDetailRequest(
                    ingredientName = it.ingredientName,
                    status = it.status,
                    explanation = it.explanation,
                    isAvoided = it.isAvoided,
                    avoidReason = it.avoidReason,
                )
            },
        )
        return when (val result = safeApiCall { api.createScan(body) }) {
            is Resource.Success -> Resource.Success(result.data.data!!, result.data.message)
            is Resource.Error -> result
        }
    }
}