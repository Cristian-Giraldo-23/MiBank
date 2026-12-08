package com.example.mibank.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mibank.domain.model.Usuario
import com.example.mibank.presentation.home.HomeView
import com.example.mibank.presentation.home.HomeViewModel
import com.example.mibank.presentation.login.LoginView
import com.example.mibank.presentation.login.LoginViewModel
import com.example.mibank.presentation.registro.RegistroView
import com.example.mibank.presentation.registro.RegistroViewModel
import com.example.mibank.presentation.transferencia.TransferenciaView
import com.example.mibank.presentation.transferencia.TransferenciaViewModel

@Composable
fun MiBankApp(modifier: Modifier = Modifier) {
    val loginViewModel: LoginViewModel = viewModel()
    val registroViewModel: RegistroViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val transferenciaViewModel: TransferenciaViewModel = viewModel()

    // aqui se guarda en que pantalla estoy y la cedula del usuario que inicio sesion
    var pantallaActual by remember { mutableStateOf(Pantalla.LOGIN) }
    var cedulaActual by remember { mutableStateOf("") }

    // se usa tanto en el login como en el registro, por eso quedo en una sola variable
    val abrirHome: (Usuario) -> Unit = { usuario ->
        cedulaActual = usuario.cedula
        loginViewModel.limpiar()
        registroViewModel.limpiar()
        homeViewModel.cargarDatos(usuario.cedula)
        pantallaActual = Pantalla.HOME
    }

    when (pantallaActual) {
        Pantalla.LOGIN -> LoginView(
            viewModel = loginViewModel,
            onLoginExitoso = abrirHome,
            onRegistroClick = { pantallaActual = Pantalla.REGISTRO },
            modifier = modifier
        )

        Pantalla.REGISTRO -> RegistroView(
            viewModel = registroViewModel,
            onRegistroExitoso = abrirHome,
            onVolverClick = {
                registroViewModel.limpiar()
                pantallaActual = Pantalla.LOGIN
            },
            modifier = modifier
        )

        Pantalla.HOME -> HomeView(
            viewModel = homeViewModel,
            cedula = cedulaActual,
            onTransferirClick = { pantallaActual = Pantalla.TRANSFERENCIA },
            onSalirClick = {
                homeViewModel.limpiar()
                cedulaActual = ""
                pantallaActual = Pantalla.LOGIN
            },
            modifier = modifier
        )

        Pantalla.TRANSFERENCIA -> TransferenciaView(
            viewModel = transferenciaViewModel,
            cedulaOrigen = cedulaActual,
            saldoDisponible = homeViewModel.usuario?.saldo ?: 0.0,
            onTransferenciaExitosa = {
                // al volver al home se recarga para ver el saldo nuevo
                homeViewModel.cargarDatos(cedulaActual)
                pantallaActual = Pantalla.HOME
            },
            onVolverClick = {
                transferenciaViewModel.limpiar()
                pantallaActual = Pantalla.HOME
            },
            modifier = modifier
        )
    }
}
