package org.example

import java.time.LocalDateTime

class OficinaPrivada(
    codigo: String,
    nombre: String,
    fechaIngreso: LocalDateTime,
    tipoUsuario: TipoUsuario,
    val ejecutivaPremium: Boolean
) : Espacio(codigo, nombre, fechaIngreso, tipoUsuario) {

    override fun calcularCosto(minutos: Long): Double {
        val horas = minutos / 60.0
        var costo = horas * 6000
        if (ejecutivaPremium) {
            costo *= 1.30
        }
        return costo
    }

    override fun mostrarDetalle() {
        super.mostrarDetalle()
        println("Tipo: Oficina Privada")
        println("Ejecutiva premium: ${if (ejecutivaPremium) "Sí" else "No"}")
    }
}