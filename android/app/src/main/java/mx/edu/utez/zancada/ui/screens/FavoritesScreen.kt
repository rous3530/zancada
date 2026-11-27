package mx.edu.utez.zancada.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.zancada.ui.components.RecorridoCard
import mx.edu.utez.zancada.ui.viewmodels.ZancadaViewModel

@Composable
fun FavoritesScreen(zancadaViewModel: ZancadaViewModel = viewModel(factory = ZancadaViewModel.Factory)) {
    val favoritos by zancadaViewModel.favoritos.collectAsState()
    val todos by zancadaViewModel.recorridos.collectAsState()
    var soloFavoritos by remember { mutableStateOf(true) }

    val listaMostrar = if (soloFavoritos) favoritos else todos

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mis Recorridos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = soloFavoritos,
                onClick = { soloFavoritos = true },
                label = { Text("Favoritos (${favoritos.size})") }
            )
            FilterChip(
                selected = !soloFavoritos,
                onClick = { soloFavoritos = false },
                label = { Text("Historial (${todos.size})") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (listaMostrar.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (soloFavoritos) "Aún no tienes recorridos favoritos" else "No hay recorridos registrados",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaMostrar, key = { it.idLocal }) { recorrido ->
                    RecorridoCard(
                        recorrido = recorrido,
                        onToggleFavorite = { zancadaViewModel.alternarFavorito(recorrido) }
                    )
                }
            }
        }
    }
}