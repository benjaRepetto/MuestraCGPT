package com.example.nutriapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.nutriapp.data.local.PatientEntity
import com.example.nutriapp.viewmodel.*
import kotlin.math.roundToInt

import com.example.nutriapp.ui.components.BackButton

@Composable
fun ResultsScreen(
    patient: PatientEntity,
    vm: PatientViewModel,
    onOpenHistory: (Int) -> Unit,
    onDeleted: () -> Unit,
    onOpenCamera: () -> Unit,
    onBack: () -> Unit
) {
    val imc = bmi(patient.peso, patient.talla)
    val clas = bmiClasificacion(imc)
    val tmbVal = tmb(patient.sexo, patient.edad, patient.peso)
    val nafVal = naf(patient.minutosActividad)
    val tmt = tmtAjustado(tmbVal, nafVal, clas)
    val m = macros(tmt)
    val lip = divisionLipidos(tmt)

    var showEdit by rememberSaveable { mutableStateOf(false) }
    var nuevoPeso by rememberSaveable { mutableStateOf(patient.peso.toString()) }

    var showPhoto by rememberSaveable { mutableStateOf(false) }

    fun d(v: Double) = ((v * 100.0).roundToInt() / 100.0).toString()

    val scroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        BackButton(onClick = onBack)
        // FOTO
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable { showPhoto = true }
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (patient.photoUri.isNullOrEmpty()) {
                    Text("Sin foto (toca para agregar)")
                } else {
                    AsyncImage(
                        model = patient.photoUri,
                        contentDescription = "Foto",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Text("Toca la foto para ampliarla")

        // DATOS
        Text("Paciente: ${patient.nombreCompleto}", style = MaterialTheme.typography.titleMedium)
        Text("Edad: ${patient.edad}  |  Sexo: ${patient.sexo}")
        Text("Peso actual: ${patient.peso} kg  |  Talla: ${patient.talla} cm")

        Divider()

        Text("IMC: ${d(imc)}  •  Estado: $clas")
        Text("TMB: ${d(tmbVal)} kcal  •  NAF: ${d(nafVal)}")
        Text("TMT ajustado: ${d(tmt)} kcal")

        Divider()
        Text("Requerimientos (g/día):", style = MaterialTheme.typography.titleMedium)
        Text("CHO: ${d(m.cho)} | PROT: ${d(m.pro)} | LIP: ${d(m.lip)}")

        Divider()
        Text("División de lípidos:", style = MaterialTheme.typography.titleMedium)
        Text("AGS: ${d(lip.ags)} • AGM: ${d(lip.agm)} • AGP: ${d(lip.agp)}")
        Text("Ω6: ${d(lip.omega6)} • Ω3: ${d(lip.omega3)}")

        Spacer(Modifier.height(16.dp))

        // ACCIONES
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { showEdit = true },
                modifier = Modifier.weight(1f)
            ) { Text("Modificar") }

            Button(
                onClick = {
                    vm.eliminar(patient)
                    onDeleted()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f)
            ) { Text("Eliminar") }
        }

        Button(
            onClick = { onOpenHistory(patient.id) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ver historial") }

        // EDICIÓN DE PESO
        if (showEdit) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = nuevoPeso,
                onValueChange = { nuevoPeso = it },
                label = { Text("Nuevo peso (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val np = nuevoPeso.toDoubleOrNull()
                        if (np != null) vm.actualizarPeso(patient, np)
                        showEdit = false
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Guardar cambios") }

                OutlinedButton(
                    onClick = {
                        nuevoPeso = patient.peso.toString()
                        showEdit = false
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Cancelar") }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    // DIALOGO FOTO AMPLIADA
    if (showPhoto) {
        Dialog(onDismissRequest = { showPhoto = false }) {
            Surface(shape = MaterialTheme.shapes.large) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = patient.photoUri,
                        contentDescription = "Foto",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                    Button(
                        onClick = {
                            showPhoto = false
                            onOpenCamera() // abre cámara directamente
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cambiar foto") }
                    OutlinedButton(
                        onClick = { showPhoto = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cerrar") }
                }
            }
        }
    }
}
