package com.example.nutriapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriapp.data.local.PatientEntity
import com.example.nutriapp.data.repository.PatientRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow

data class PatientFormState(
    val nombre: String = "",
    val edad: String = "",
    val peso: String = "",
    val talla: String = "",
    val numero: String = "",
    val correo: String = "",
    val sexo: String = "",
    val minutos: String = "",
    val photoUri: String? = null,
    val errors: Map<String, String> = emptyMap()
)

class PatientViewModel(private val repo: PatientRepository) : ViewModel() {

    private val _form = MutableStateFlow(PatientFormState())
    val form: StateFlow<PatientFormState> = _form.asStateFlow()

    val pacientes = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onChange(transform: (PatientFormState) -> PatientFormState) {
        _form.update(transform)
    }

    fun guardar() = viewModelScope.launch {
        val s = form.value
        val errs = validar(s)
        if (errs.isNotEmpty()) {
            _form.update { it.copy(errors = errs) }
            return@launch
        }
        val entity = PatientEntity(
            nombreCompleto = s.nombre.trim(),
            edad = s.edad.toInt(),
            peso = s.peso.toDouble(),
            talla = s.talla.toDouble(),
            numero = s.numero.trim(),
            correo = s.correo.trim(),
            sexo = s.sexo.trim(),
            minutosActividad = s.minutos.toInt(),
            photoUri = s.photoUri
        )
        repo.save(entity)
        _form.value = PatientFormState()
    }

    private fun validar(s: PatientFormState): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (s.nombre.isBlank()) e["nombre"] = "Requerido"
        val edad = s.edad.toIntOrNull()
        if (edad == null || edad !in 18..120) e["edad"] = "Edad 18–120"
        if (s.peso.toDoubleOrNull() == null) e["peso"] = "Número válido"
        if (s.talla.toDoubleOrNull() == null) e["talla"] = "Número válido"
        if (!s.correo.contains("@")) e["correo"] = "Correo inválido"
        if (s.sexo.isBlank()) e["sexo"] = "Seleccione sexo"
        if (s.minutos.toIntOrNull() == null) e["minutos"] = "Número válido"
        return e
    }

    fun eliminar(p: PatientEntity) = viewModelScope.launch {
        repo.delete(p)
    }

    fun actualizarPeso(p: PatientEntity, nuevoPeso: Double) = viewModelScope.launch {
        // Guarda historial antes de modificar
        repo.addHistory(p.id, nuevoPeso)
        val actualizado = p.copy(peso = nuevoPeso)
        repo.save(actualizado)
    }

    // Flow del historial
    fun historyFor(patientId: Int) = repo.historyFor(patientId)
}

/* =========================
   CÁLCULOS NUTRICIONALES
   ========================= */

// IMC
fun bmi(pesoKg: Double, tallaCm: Double): Double {
    val tallaM = tallaCm / 100.0
    return pesoKg / tallaM.pow(2.0)
}

fun bmiClasificacion(imc: Double): String = when {
    imc < 18.5 -> "Bajo peso"
    imc < 25.0 -> "Normal"
    imc < 30.0 -> "Sobrepeso"
    else -> "Obeso"
}

// TMB (según sexo y edad 18–30 / 30–60)
fun tmb(sexo: String, edad: Int, pesoKg: Double): Double {
    val m = sexo.equals("MASCULINO", true) || sexo.equals("MASCULINO ", true) || sexo.equals("Masculino", true)
    return if (m) {
        if (edad in 18..29) 15.057 * pesoKg + 692.2
        else /*30–60*/ 11.472 * pesoKg + 873.1
    } else {
        if (edad in 18..29) 14.818 * pesoKg + 486.6
        else /*30–60*/ 8.126 * pesoKg + 845.6
    }
}

// NAF por minutos de actividad
fun naf(minutos: Int): Double = when {
    minutos < 150 -> 1.4
    minutos in 150..299 -> 1.55
    minutos in 300..600 -> 1.69
    minutos > 1800 -> 2.1      // vigorosos (alto rendimiento)
    else -> 1.84               // >600 y <=1800
}

// TMT y ajuste por estado nutricional
fun tmtAjustado(tmb: Double, naf: Double, imcClas: String): Double {
    val tmt = tmb * naf
    return when (imcClas) {
        "Sobrepeso" -> (tmt - 500.0).coerceAtLeast(0.0)
        "Obeso" -> (tmt - 1000.0).coerceAtLeast(0.0)
        else -> tmt
    }
}

// Requerimientos de macros (gramos)
data class MacroReq(val cho: Double, val pro: Double, val lip: Double)
fun macros(tmt: Double): MacroReq {
    val cho = tmt * 0.55 / 4.0
    val pro = tmt * 0.15 / 4.0
    val lip = tmt * 0.30 / 9.0
    return MacroReq(cho, pro, lip)
}

// División de lípidos (gramos)
data class LipidosDiv(
    val ags: Double, val agm: Double, val agp: Double,
    val omega6: Double, val omega3: Double
)
fun divisionLipidos(tmt: Double): LipidosDiv = LipidosDiv(
    ags = tmt * 0.07 / 9.0,
    agm = tmt * 0.13 / 9.0,
    agp = tmt * 0.10 / 9.0,
    omega6 = tmt * 0.05 / 9.0,
    omega3 = tmt * 0.01 / 9.0
)



