package com.example.myhalaldetector.data.remote.dto

import com.google.gson.annotations.SerializedName

/** Satu bahan dihindari dari backend (tabel avoided_ingredient). */
data class AvoidedDto(
    val id: Int,
    val name: String,
    val reason: String,          // "alergi" | "pribadi" | "lainnya"
    val note: String?,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String?,
)

/** Body POST /avoided-ingredients */
data class AvoidedRequest(
    val name: String,
    val reason: String,
    val note: String?,
)

/** Body PATCH /avoided-ingredients/{id}. Field null tidak ikut dikirim. */
data class AvoidedUpdateRequest(
    val name: String? = null,
    val reason: String? = null,
    val note: String? = null,
    @SerializedName("is_active") val isActive: Boolean? = null,
)