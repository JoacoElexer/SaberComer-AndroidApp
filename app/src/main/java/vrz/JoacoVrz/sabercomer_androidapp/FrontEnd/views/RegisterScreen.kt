package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.InputComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.PwInputComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.RegisterViewModel

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: RegisterViewModel,
    onRegisterSuccess: () -> Unit
) {
    val state by viewModel.registerState.collectAsStateWithLifecycle()

    var usuario by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmarPin by remember { mutableStateOf("") }
    var rolSeleccionado by remember { mutableStateOf("user") }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var mensajeDialogo by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    val buttonBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF396BC2), Color(0xFF2153A7))
    )

    LaunchedEffect(state) {
        when (state) {
            is RegisterViewModel.RegisterState.Success -> {
                mensajeDialogo = "Usuario registrado correctamente."
                esError = false
                mostrarDialogo = true
            }
            is RegisterViewModel.RegisterState.Error -> {
                mensajeDialogo = (state as RegisterViewModel.RegisterState.Error).mensaje
                esError = true
                mostrarDialogo = true
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF292929))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Crear cuenta",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Completa los datos para registrarte",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(40.dp))

            InputComponent(
                text = "Usuario",
                placeholder = "nombre_usuario",
                t = usuario,
                onValueChange = { usuario = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            InputComponent(
                text = "Correo",
                placeholder = "ejemplo@correo.com",
                t = correo,
                onValueChange = { correo = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            PwInputComponent(
                text = "Contraseña",
                t = pin,
                onValueChange = { pin = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            PwInputComponent(
                text = "Confirmar contraseña",
                t = confirmarPin,
                onValueChange = { confirmarPin = it }
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Rol",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, bottom = 8.dp)
            )
            RolSelector(
                rolSeleccionado = rolSeleccionado,
                onRolChange = { rolSeleccionado = it }
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.registrar(
                        usuario = usuario,
                        correo = correo,
                        pin = pin,
                        confirmarPin = confirmarPin,
                        rol = rolSeleccionado
                    )
                },
                modifier = Modifier
                    .width(300.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(brush = buttonBackground),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                elevation = null,
                enabled = state !is RegisterViewModel.RegisterState.Loading
            ) {
                if (state is RegisterViewModel.RegisterState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Registrarse", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row {
                Text("¿Ya tienes cuenta?", color = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Inicia sesión",
                    color = Color(0xFF2153A7),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        navController.popBackStack()
                    }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }

        // Diálogo de aviso
        if (mostrarDialogo) {
            AvisoDialog(
                titulo = if (esError) "Atención" else "¡Éxito!",
                mensaje = mensajeDialogo,
                esError = esError,
                onDismiss = {
                    mostrarDialogo = false
                    viewModel.resetState()
                    if (!esError) {
                        onRegisterSuccess()
                    }
                }
            )
        }
    }
}

@Composable
private fun RolSelector(
    rolSeleccionado: String,
    onRolChange: (String) -> Unit
) {
    val roles = listOf("user", "admin", "dev")
    val primaryColor = Color(0xFF2153A7)

    Row(
        modifier = Modifier.width(300.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        roles.forEach { rol ->
            val seleccionado = rolSeleccionado == rol
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50.dp))
                    .background(
                        if (seleccionado) primaryColor
                        else Color(0xFF3A3A3A)
                    )
                    .clickable { onRolChange(rol) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rol.replaceFirstChar { it.uppercase() },
                    color = if (seleccionado) Color.White else Color.Gray,
                    fontSize = 13.sp,
                    fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}