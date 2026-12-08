package com.example.mibank.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AzulClaro,
    secondary = VerdeClaro
)

private val LightColorScheme = lightColorScheme(
    primary = AzulBanco,
    secondary = VerdeBanco,
    background = FondoBanco
)

// le quite el color dinamico para que la app siempre salga con los colores del banco
@Composable
fun MiBankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
