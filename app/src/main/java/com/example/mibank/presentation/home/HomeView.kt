package com.example.mibank.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mibank.domain.model.Transaccion
import com.example.mibank.presentation.common.formatearPesos
import com.example.mibank.presentation.common.formatearFecha

@Composable
fun HomeView(
    viewModel: HomeViewModel,
    cedula: String,
    onTransferirClick: () -> Unit,
    onSalirClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hola, ${viewModel.usuario?.name ?: ""}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSalirClick) {
                Text("Salir")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Saldo disponible", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = formatearPesos(viewModel.usuario?.saldo ?: 0.0),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Cuenta N.º $cedula", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(onClick = onTransferirClick, modifier = Modifier.weight(1f)) {
                Text("Transferir")
            }
            OutlinedButton(
                onClick = { viewModel.cargarDatos(cedula) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Actualizar")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Movimientos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        viewModel.mensajeError?.let { mensaje ->
            Text(text = mensaje, color = MaterialTheme.colorScheme.error)
        }
        if (viewModel.cargando) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (viewModel.transacciones.isEmpty()) {
            Text(text = "Aún no tienes movimientos", style = MaterialTheme.typography.bodyMedium)
        }
        // lista de movimientos, LazyColumn solo dibuja los que se ven en pantalla
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(viewModel.transacciones) { transaccion ->
                ItemTransaccion(transaccion = transaccion, cedula = cedula)
                HorizontalDivider()
            }
        }
    }
}

// cada fila de movimientos, si la cedula origen es la mia es plata que envie
@Composable
private fun ItemTransaccion(transaccion: Transaccion, cedula: String) {
    val esEnviada = transaccion.cedulaOrigen == cedula
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = if (esEnviada) {
                    "Enviado a ${transaccion.cedulaDestino}"
                } else {
                    "Recibido de ${transaccion.cedulaOrigen}"
                },
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = formatearFecha(transaccion.fecha),
                style = MaterialTheme.typography.bodySmall
            )
        }
        Text(
            text = (if (esEnviada) "- " else "+ ") + formatearPesos(transaccion.monto),
            color = if (esEnviada) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}
