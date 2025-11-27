package com.example.nutriapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val email: String,
    @SerialName("is_admin") val isAdmin: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class PatientRemote(
    val id: Int? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("nombre_completo") val nombreCompleto: String,
    val edad: Int,
    val peso: Double,
    val talla: Double,
    val numero: String,
    val correo: String,
    val sexo: String,
    @SerialName("minutos_actividad") val minutosActividad: Int,
    @SerialName("photo_uri") val photoUri: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class WeightHistoryRemote(
    val id: Int? = null,
    @SerialName("patient_id") val patientId: Int,
    val peso: Double,
    val fecha: String,
    @SerialName("created_at") val createdAt: String? = null
)
