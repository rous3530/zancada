package mx.edu.utez.zancada.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.zancada.ui.viewmodels.AuthViewModel
import mx.edu.utez.zancada.ui.viewmodels.ZancadaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onLogout: () -> Unit,
    zancadaViewModel: ZancadaViewModel = viewModel(factory = ZancadaViewModel.Factory)
) {
    val authUser = viewModel.currentUser
    val roomUser by zancadaViewModel.usuario.collectAsState()

    val nombre = roomUser?.nombre ?: authUser?.nombre
    val correo = roomUser?.correo ?: authUser?.correo
    val edad = roomUser?.edad ?: authUser?.edad ?: 0
    val pesoKg = roomUser?.pesoKg ?: authUser?.pesoKg ?: 0f
    val distanciaTotal = roomUser?.distanciaTotalKm ?: authUser?.distanciaTotalKm ?: 0.0
    val misionesCompletadas = roomUser?.misionesCompletadas ?: authUser?.misionesCompletadas ?: 0

    // Estado para abrir/cerrar el formulario de perfil
    var mostrarFormulario by remember { mutableStateOf(false) }

    // Si es la primera vez y la edad o el peso están en 0, abre el formulario automáticamente
    LaunchedEffect(roomUser, authUser) {
        if ((nombre != null) && (edad == 0 || pesoKg == 0f)) {
            mostrarFormulario = true
        }
    }

    if (mostrarFormulario && nombre != null) {
        FormularioPerfilDialog(
            nombreInicial = nombre,
            edadInicial = if (edad > 0) edad.toString() else "",
            pesoInicial = if (pesoKg > 0f) pesoKg.toString() else "",
            onDismiss = { mostrarFormulario = false },
            onGuardar = { nuevoNombre, nuevaEdad, nuevoPeso ->
                zancadaViewModel.guardarDatosPerfil(nuevoNombre, nuevaEdad, nuevoPeso)
                mostrarFormulario = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                actions = {
                    if (nombre != null) {
                        IconButton(onClick = { mostrarFormulario = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar perfil"
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (nombre == null || correo == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay sesión activa")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(90.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = nombre,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = correo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Distancia",
                    value = String.format("%.2f km", distanciaTotal),
                    icon = Icons.Default.Route,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Misiones",
                    value = "$misionesCompletadas",
                    icon = Icons.Default.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos Personales",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { mostrarFormulario = true }) {
                            Text("Editar")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoRow(label = "Edad", value = if (edad > 0) "$edad años" else "Sin registrar")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    InfoRow(label = "Peso actual", value = if (pesoKg > 0f) "$pesoKg kg" else "Sin registrar")
                }
            }
        }
    }
}

@Composable
private fun FormularioPerfilDialog(
    nombreInicial: String,
    edadInicial: String,
    pesoInicial: String,
    onDismiss: () -> Unit,
    onGuardar: (String, Int, Float) -> Unit
) {
    var nombreInput by remember { mutableStateOf(nombreInicial) }
    var edadInput by remember { mutableStateOf(edadInicial) }
    var pesoInput by remember { mutableStateOf(pesoInicial) }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Configurar Perfil", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Completa tus datos físicos para personalizar tus recorridos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = nombreInput,
                    onValueChange = { nombreInput = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = edadInput,
                    onValueChange = { edadInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Edad (años)") },
                    placeholder = { Text("Ej. 21") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pesoInput,
                    onValueChange = { pesoInput = it },
                    label = { Text("Peso (kg)") },
                    placeholder = { Text("Ej. 68.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMensaje != null) {
                    Text(
                        text = errorMensaje!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val edadNum = edadInput.toIntOrNull()
                    val pesoNum = pesoInput.toFloatOrNull()

                    when {
                        nombreInput.isBlank() -> errorMensaje = "Ingresa tu nombre"
                        edadNum == null || edadNum !in 5..120 -> errorMensaje = "Ingresa una edad válida (5 - 120)"
                        pesoNum == null || pesoNum !in 20f..300f -> errorMensaje = "Ingresa un peso válido (20 - 300 kg)"
                        else -> onGuardar(nombreInput, edadNum, pesoNum)
                    }
                }
            ) {
                Text("Guardar Perfil")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}