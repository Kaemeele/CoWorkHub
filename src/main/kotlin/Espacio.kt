package org.example

import java.time.LocalDateTime

open class Espacio(
    val codigo: String,
    val nombre: String,
    val fechaIngreso: LocalDateTime,
    val tipoUsuario: TipoUsuario
) {

    open fun calcularCosto(minutos: Long): Double {
        return 0.0
    }

    open fun mostrarDetalle() {
        println("Código: $codigo")
        println("Nombre: $nombre")
    }

    fun calcularTotal(minutos: Long): Double {
        var total = calcularCosto(minutos)
        
        if (total == 0.0) {
            return 0.0
        }
        
        total *= 1.19
        
        if (tipoUsuario is TipoUsuario.Corporativo) {
            total *= 0.50
        }
        return total
    }
}