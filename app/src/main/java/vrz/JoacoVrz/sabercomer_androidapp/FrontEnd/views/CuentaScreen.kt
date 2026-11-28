package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.ConfirmacionDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.HeaderComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.models.Usuario
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.CuentaViewModel

private val ColorPrimario = Color(0xFF006192)
private val ColorPeligro = Color(0xFFD32F2F)

@Composable
fun CuentaScreen(
    navController: NavController,
    viewModel: CuentaViewModel,
    onSesionCerrada: () -> Unit
) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val solicitudes by viewModel.solicitudes.collectAsStateWithLifecycle()
    val cargandoSolicitudes by viewModel.cargandoSolicitudes.collectAsStateWithLifecycle()
    val procesandoId by viewModel.procesandoId.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.cargarCuenta()
    }

    var mostrarDialogo by remember { mutableStateOf(false) }
    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            mostrarDialogo = true
        }
    }

    var cuentaARechazar by remember { mutableStateOf<Usuario?>(null) }
    var confirmarCerrarSesion by remember { mutableStateOf(false) }

    val headerBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF006192), Color(0xFF5ABDEF))
    )
    val secondBackground = Color(0xFF5ABDEF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 1. HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    brush = headerBackground,
                    shape = RoundedCornerShape(bottomEnd = 70.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            HeaderComponent("Mi cuenta", usuario?.usuario ?: "")
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 24.dp, start = 4.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
        }

        // 2. CONTENIDO
        Box(
            modifier = Modifier
                .background(color = secondBackground)
                .fillMaxWidth()
                .weight(4f)
        ) {
            Column(
                modifier = Modifier
                    .background(Color.White, shape = RoundedCornerShape(topStart = 50.dp))
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                usuario?.let { DatosCuenta(it) }

                if (usuario?.esAdmin == true) {
                    SolicitudesPendientes(
                        solicitudes = solicitudes,
                        cargando = cargandoSolicitudes,
                        procesandoId = procesandoId,
                        onRecargar = viewModel::cargarSolicitudes,
                        onAprobar = viewModel::aprobarCuenta,
                        onRechazar = { cuentaARechazar = it }
                    )
                }

                // 3. CERRAR SESIÓN
                OutlinedButton(
                    onClick = { confirmarCerrarSesion = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorPeligro),
                    border = BorderStroke(1.dp, ColorPeligro)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cerrar sesión", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (cuentaARechazar != null) {
        ConfirmacionDialog(
            titulo = "Rechazar cuenta",
            mensaje = "¿Rechazar la solicitud de ${cuentaARechazar!!.usuario} (${cuentaARechazar!!.correo})? No podrá iniciar sesión.",
            textoConfirmar = "Rechazar",
            icono = Icons.Default.Block,
            onConfirmar = {
                viewModel.rechazarCuenta(cuentaARechazar!!)
                cuentaARechazar = null
            },
            onCancelar = { cuentaARechazar = null }
        )
    }

    if (confirmarCerrarSesion) {
        ConfirmacionDialog(
            titulo = "Cerrar sesión",
            mensaje = "¿Quieres cerrar sesión? Tendrás que volver a ingresar tu correo y contraseña.",
            textoConfirmar = "Cerrar sesión",
            icono = Icons.AutoMirrored.Filled.Logout,
            onConfirmar = {
                confirmarCerrarSesion = false
                viewModel.cerrarSesion()
                onSesionCerrada()
            },
            onCancelar = { confirmarCerrarSesion = false }
        )
    }

    if (mostrarDialogo) {
        AvisoDialog(
            titulo = if (errorMessage != null) "Atención" else "¡Listo!",
            mensaje = errorMessage ?: successMessage ?: "",
            esError = errorMessage != null,
            onDismiss = {
                mostrarDialogo = false
                viewModel.limpiarMensajes()
            }
        )
    }
}

@Composable
private fun DatosCuenta(usuario: Usuario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Datos de la cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(12.dp))
            FilaDato("Usuario", usuario.usuario)
            FilaDato("Correo", usuario.correo)
            FilaDato("Rol", nombreRol(usuario.rol))
            FilaDato("Estado", usuario.estado.replaceFirstChar { it.uppercase() })
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, color = Color.Gray, fontSize = 14.sp)
        Text(valor, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

private fun nombreRol(rol: String): String = when (rol) {
    "admin" -> "Administrador"
    "dev" -> "Desarrollador"
    else -> "Nutriólogo"
}

@Composable
private fun SolicitudesPendientes(
    solicitudes: List<Usuario>,
    cargando: Boolean,
    procesandoId: String?,
    onRecargar: () -> Unit,
    onAprobar: (Usuario) -> Unit,
    onRechazar: (Usuario) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Solicitudes de cuenta", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            if (solicitudes.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Badge(containerColor = ColorPeligro, contentColor = Color.White) {
                    Text(solicitudes.size.toString())
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onRecargar, enabled = !cargando) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualizar solicitudes", tint = ColorPrimario)
            }
        }

        when {
            cargando && solicitudes.isEmpty() -> {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
            solicitudes.isEmpty() -> {
                Text("No hay solicitudes pendientes.", color = Color.Gray, fontSize = 14.sp)
            }
            else -> {
                solicitudes.forEach { cuenta ->
                    SolicitudCard(
                        cuenta = cuenta,
                        procesando = procesandoId == cuenta.id,
                        bloqueado = procesandoId != null,
                        onAprobar = { onAprobar(cuenta) },
                        onRechazar = { onRechazar(cuenta) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SolicitudCard(
    cuenta: Usuario,
    procesando: Boolean,
    bloqueado: Boolean,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(cuenta.usuario, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(cuenta.correo, fontSize = 14.sp, color = Color.Gray)

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))

            if (procesando) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onRechazar,
                        enabled = !bloqueado,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorPeligro),
                        border = BorderStroke(1.dp, ColorPeligro.copy(alpha = if (bloqueado) 0.3f else 1f))
                    ) {
                        Text("Rechazar")
                    }
                    Button(
                        onClick = onAprobar,
                        enabled = !bloqueado,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimario, contentColor = Color.White)
                    ) {
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}
