package org.example

import java.time.LocalDateTime

class SalaReunion(
    codigo: String,
    nombre: String,
    fechaIngreso: LocalDateTime,
    tipoUsuario: TipoUsuario
) : Espacio(codigo, nombre, fechaIngreso, tipoUsuario) {

    override fun calcularCosto(minutos: Long): Double {
        if (minutos < 30) {
            return 0.0
        }
        val horas = minutos / 60.0
        return horas * 3500
    }

    override fun mostrarDetalle() {
        super.mostrarDetalle()
        println("Tipo: Sala de Reunión")
        println("Tarifa base: $3500/hr")
    }
}