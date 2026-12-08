package com.example.mibank.presentation.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeColombia = Locale.forLanguageTag("es-CO")

// muestra la plata con puntos de miles, ej: $ 1.000.000
fun formatearPesos(valor: Double): String = String.format(localeColombia, "$ %,.0f", valor)

fun formatearFecha(milisegundos: Long): String =
    SimpleDateFormat("dd/MM/yyyy hh:mm a", localeColombia).format(Date(milisegundos))
