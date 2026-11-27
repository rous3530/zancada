package mx.edu.utez.zancada.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.zancada.ui.components.MisionCard
import mx.edu.utez.zancada.ui.viewmodels.ZancadaViewModel

@Composable
fun MissionsScreen(zancadaViewModel: ZancadaViewModel = viewModel(factory = ZancadaViewModel.Factory)) {
    val misiones by zancadaViewModel.misiones.collectAsState()
    val usuario by zancadaViewModel.usuario.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Misiones y Retos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Distancia total acumulada: ${String.format("%.2f km", usuario?.distanciaTotalKm ?: 0.0)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(misiones) { mision ->
                MisionCard(mision = mision)
            }
        }
    }
}