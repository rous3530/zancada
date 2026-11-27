package mx.edu.utez.zancada.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.*
import kotlinx.coroutines.delay
import mx.edu.utez.zancada.ui.viewmodels.ZancadaViewModel

@SuppressLint("MissingPermission")
@Composable
fun WalkScreen(zancadaViewModel: ZancadaViewModel = viewModel(factory = ZancadaViewModel.Factory)) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var isTracking by remember { mutableStateOf(false) }
    var distanciaKm by remember { mutableDoubleStateOf(0.0) }
    var segundosTranscurridos by remember { mutableLongStateOf(0L) }
    var ultimaUbicacion by remember { mutableStateOf<Location?>(null) }

    // Estados para la ventana emergente al finalizar
    var mostrarDialogoGuardar by remember { mutableStateOf(false) }
    var nombreRuta by remember { mutableStateOf("") }
    var guardarEnFavoritos by remember { mutableStateOf(false) }

    // Cronómetro en tiempo real mientras camina
    LaunchedEffect(isTracking) {
        while (isTracking) {
            delay(1000L)
            segundosTranscurridos++
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val concedido = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            distanciaKm = 0.0
            segundosTranscurridos = 0L
            ultimaUbicacion = null
            isTracking = true
        }
    }

    DisposableEffect(isTracking) {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            3000L
        ).setMinUpdateDistanceMeters(2f).build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    ultimaUbicacion?.let { anterior ->
                        val metros = anterior.distanceTo(location)
                        if (metros in 2f..100f) {
                            distanciaKm += (metros / 1000.0)
                        }
                    }
                    ultimaUbicacion = location
                }
            }
        }

        if (isTracking) {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        }

        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }


    if (mostrarDialogoGuardar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoGuardar = false },
            title = { Text("Guardar Recorrido", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Se sumarán ${String.format("%.2f km", distanciaKm)} (${segundosTranscurridos / 60} min) a tu historial y misiones.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = nombreRuta,
                        onValueChange = { nombreRuta = it },
                        label = { Text("Nombre de la ruta") },
                        placeholder = { Text("Ej. Caminata matutina") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = if (guardarEnFavoritos) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "¿Te gustó esta ruta?",
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(
                                text = "Destacarla en tu lista de Favoritos",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = guardarEnFavoritos,
                            onCheckedChange = { guardarEnFavoritos = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        zancadaViewModel.guardarRecorrido(
                            nombreRuta = nombreRuta,
                            distanciaKm = distanciaKm,
                            duracionSegundos = segundosTranscurridos,
                            esFavorito = guardarEnFavoritos
                        )
                        mostrarDialogoGuardar = false
                        distanciaKm = 0.0
                        segundosTranscurridos = 0L
                        nombreRuta = ""
                        guardarEnFavoritos = false
                    }
                ) {
                    Text("Guardar Recorrido")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoGuardar = false
                        distanciaKm = 0.0
                        segundosTranscurridos = 0L
                    }
                ) {
                    Text("Descartar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Recorrido Actual",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isTracking) "GPS Activo • ${segundosTranscurridos / 60}m ${segundosTranscurridos % 60}s" else "Listo para iniciar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Surface(
            modifier = Modifier.size(220.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsWalk,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = String.format("%.2f km", distanciaKm),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Distancia recorrida",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Button(
            onClick = {
                if (isTracking) {
                    isTracking = false
                    mostrarDialogoGuardar = true
                } else {
                    val tienePermiso = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    if (tienePermiso) {
                        distanciaKm = 0.0
                        segundosTranscurridos = 0L
                        ultimaUbicacion = null
                        isTracking = true
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTracking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (isTracking) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = if (isTracking) "Detener Recorrido" else "Comenzar Recorrido")
        }
    }
}