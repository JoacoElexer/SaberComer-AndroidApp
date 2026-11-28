package vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.views

import vrz.JoacoVrz.sabercomer_androidapp.ui.theme.coloresApp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.AvisoDialog
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.InputComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.PwInputComponent
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.components.MensajesDeEspera
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.navigation.Screen
import vrz.JoacoVrz.sabercomer_androidapp.FrontEnd.viewModels.LoginViewModel
import vrz.JoacoVrz.sabercomer_androidapp.R
import androidx.navigation.NavController

@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel, onLoginSuccess: () -> Unit) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") } // TODO: eliminar datos de login por defecto

    var mostrarDialogError by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf("") }

    val buttonBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF396BC2),
            Color(0xFF2153A7)
        )
    )

    LaunchedEffect(state) {
        if (state is LoginViewModel.LoginState.Success) {
            onLoginSuccess()
            viewModel.resetState()
        }
        if (state is LoginViewModel.LoginState.Error) {
            mensajeError = (state as LoginViewModel.LoginState.Error).mensaje
            mostrarDialogError = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.coloresApp.fondo)
    ){
        Column (
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ){
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color.Transparent
                        ),
                    contentAlignment = Alignment.Center
                ){
                    Image(
                        painter = painterResource(R.drawable.isologotipo_color_sin_letras),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.padding(top = 35.dp)
                    )
                }
            }
            Box (
                modifier = Modifier
                    .weight(2f)
                    .fillMaxSize()
                    .background(
                        color = MaterialTheme.coloresApp.fondoAcceso,
                        shape = RoundedCornerShape(
                            topStart = 60.dp,
                            topEnd = 0.dp,
                            bottomStart = 0.dp,
                            bottomEnd = 0.dp
                        )
                    ),
                contentAlignment = Alignment.Center
            ){
                Column (
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text(
                        "Iniciar Sesión",
                        fontSize = 40.sp,
                        color = Color.White
                    )
                    Spacer(Modifier.height(50.dp))
                    InputComponent("Email", "ejemplo@correo.com", correo, onValueChange = { correo = it })
                    Spacer(modifier = Modifier
                        .height(30.dp))
                    PwInputComponent("Contraseña", password, onValueChange = { password = it })
                    Spacer(modifier = Modifier
                        .height(30.dp))
                    Button(
                        onClick = { viewModel.login(correo, password) },
                        modifier = Modifier
                            .width(300.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                brush = buttonBackground
                            ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        elevation = null,
                        enabled = state !is LoginViewModel.LoginState.Loading
                    ) {
                        if(state is LoginViewModel.LoginState.Loading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Login",
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    MensajesDeEspera(
                        activo = state is LoginViewModel.LoginState.Loading,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        Text(
                            "¿No estás registrado?",
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = "registrate",
                            color = MaterialTheme.coloresApp.enlace,
                            modifier = Modifier
                                .clickable {
                                    navController.navigate(Screen.Registro.route)
                                }
                        )
                    }
                }
            }
        }
        if (mostrarDialogError) {
            AvisoDialog(
                titulo = "Error al iniciar sesión",
                mensaje = mensajeError,
                esError = true,
                onDismiss = {
                    mostrarDialogError = false
                    viewModel.resetState()
                }
            )
        }
    }
}