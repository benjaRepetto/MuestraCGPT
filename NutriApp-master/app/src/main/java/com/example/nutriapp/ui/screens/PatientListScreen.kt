package com.example.nutriapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nutriapp.viewmodel.PatientViewModel

@Composable
fun PatientListScreen(vm: PatientViewModel, onOpen: (Int) -> Unit = {}) {
    val pacientes by vm.pacientes.collectAsState()
    LazyColumn {
        items(pacientes) { p ->
            ListItem(
                headlineContent = { Text(p.nombreCompleto) },
                supportingContent = { Text("Peso ${p.peso} kg • Talla ${p.talla} cm • ${p.sexo}") },
                modifier = Modifier.clickable { onOpen(p.id) }
            )
            Divider(thickness = 0.5.dp)
        }
    }
}
