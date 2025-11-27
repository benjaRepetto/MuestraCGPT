package com.example.nutriapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.nutriapp.viewmodel.PatientViewModel

import com.example.nutriapp.ui.components.BackButton

@Composable
fun PatientFormScreen(
    vm: PatientViewModel,
    onOpenCamera: () -> Unit,
    onBack: () -> Unit
) {
    val s by vm.form.collectAsState()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .imePadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BackButton(onClick = onBack)

        // FOTO
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (s.photoUri.isNullOrEmpty()) {
                    Text("Sin foto", style = MaterialTheme.typography.bodyMedium)
                } else {
                    AsyncImage(
                        model = s.photoUri,
                        contentDescription = "Foto",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onOpenCamera,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Tomar foto") }

        // CAMPOS
        Field(
            label = "Nombre completo",
            value = s.nombre,
            error = s.errors["nombre"]
        ) { text -> vm.onChange { it.copy(nombre = text) } }

        NumField(
            label = "Edad (años)",
            value = s.edad,
            error = s.errors["edad"]
        ) { text -> vm.onChange { it.copy(edad = text) } }

        NumField(
            label = "Peso (kg)",
            value = s.peso,
            error = s.errors["peso"]
        ) { text -> vm.onChange { it.copy(peso = text) } }

        NumField(
            label = "Talla (cm)",
            value = s.talla,
            error = s.errors["talla"]
        ) { text -> vm.onChange { it.copy(talla = text) } }

        Field(
            label = "Número",
            value = s.numero,
            error = null
        ) { text -> vm.onChange { it.copy(numero = text) } }

        Field(
            label = "Correo",
            value = s.correo,
            error = s.errors["correo"]
        ) { text -> vm.onChange { it.copy(correo = text) } }

        Field(
            label = "Sexo (Masculino/Femenino)",
            value = s.sexo,
            error = s.errors["sexo"]
        ) { text -> vm.onChange { it.copy(sexo = text) } }

        NumField(
            label = "Minutos de actividad",
            value = s.minutos,
            error = s.errors["minutos"]
        ) { text -> vm.onChange { it.copy(minutos = text) } }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { vm.guardar() },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
        ) { Text("Guardar") }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    error: String?,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { Text(error ?: "") },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun NumField(
    label: String,
    value: String,
    error: String?,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = error != null,
        supportingText = { Text(error ?: "") },
        modifier = Modifier.fillMaxWidth()
    )
}
