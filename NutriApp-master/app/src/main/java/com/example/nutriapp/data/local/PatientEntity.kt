package com.example.nutriapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombreCompleto: String,
    val edad: Int,
    val peso: Double,
    val talla: Double,             // en cm
    val numero: String,
    val correo: String,
    val sexo: String,              // "MASCULINO" o "FEMENINO"
    val minutosActividad: Int,
    val photoUri: String? = null
)
