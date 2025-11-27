package com.example.nutriapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nutriapp.data.local.WeightHistoryEntity
import com.example.nutriapp.viewmodel.PatientViewModel
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

import com.example.nutriapp.ui.components.BackButton

@Composable
fun WeightHistoryScreen(vm: PatientViewModel, patientId: Int, onBack: () -> Unit) {
    // Observa historial (más reciente primero)
    val historyDesc by vm.historyFor(patientId).collectAsState(initial = emptyList())
    // Para graficar, lo ordenamos ascendente por fecha
    val historyAsc = remember(historyDesc) {
        historyDesc.sortedBy { LocalDateTime.parse(it.fecha) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        BackButton(onClick = onBack)
        Text("Historial de peso", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        // Gráfico (si hay 2 o más puntos)
        if (historyAsc.size >= 2) {
            WeightLineChart(historyAsc, modifier = Modifier
                .fillMaxWidth()
                .height(180.dp))
            Spacer(Modifier.height(12.dp))
        }

        Divider()
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(historyDesc) { e ->
                HistoryRow(e)
                Divider(thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun HistoryRow(e: WeightHistoryEntity) {
    val dt = LocalDateTime.parse(e.fecha)
    val dateStr = dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(dateStr, modifier = Modifier.weight(1f))
        Text("${e.peso} kg", textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun WeightLineChart(
    points: List<WeightHistoryEntity>,
    modifier: Modifier = Modifier
) {
    val weights = points.map { it.peso }
    val minW = weights.minOrNull() ?: 0.0
    val maxW = weights.maxOrNull() ?: 0.0
    val pad = 8f
    val minY = (minW - 0.5).toFloat()
    val maxY = (maxW + 0.5).toFloat()

    // ✅ Capturamos los colores en contexto Compose
    val outlineColor = MaterialTheme.colorScheme.outline
    val lineColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas

        val w = size.width
        val h = size.height
        val stepX = if (points.size > 1) (w - 2 * pad) / (points.size - 1) else 0f

        // Ejes simples
        drawLine(
            color = outlineColor,
            start = Offset(pad, h - pad),
            end = Offset(w - pad, h - pad),
            strokeWidth = 2f
        )
        drawLine(
            color = outlineColor,
            start = Offset(pad, pad),
            end = Offset(pad, h - pad),
            strokeWidth = 2f
        )

        // Mapea peso -> Y
        fun yFor(value: Float): Float {
            if (maxY == minY) return h / 2f
            val t = (value - minY) / (maxY - minY)
            return (h - pad) - t * (h - 2 * pad)
        }

        // Línea y puntos
        var prev: Offset? = null
        points.forEachIndexed { idx, e ->
            val x = pad + idx * stepX
            val y = yFor(e.peso.toFloat())
            val cur = Offset(x, y)
            prev?.let {
                drawLine(
                    color = lineColor,
                    start = it,
                    end = cur,
                    strokeWidth = 4f
                )
            }
            drawCircle(
                color = lineColor,
                radius = 5f,
                center = cur
            )
            prev = cur
        }
    }
}

