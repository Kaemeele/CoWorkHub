package org.example

import java.time.LocalDateTime

class HotDesk(
    codigo: String,
    nombre: String,
    fechaIngreso: LocalDateTime,
    tipoUsuario: TipoUsuario
) : Espacio(codigo, nombre, fechaIngreso, tipoUsuario) {

    override fun calcularCosto(minutos: Long): Double {
        val horas = minutos / 60.0
        var costo = horas * 1200
        if (tipoUsuario is TipoUsuario.Miembro) {
            costo *= 0.80
        }
        return costo
    }

    override fun mostrarDetalle() {
        super.mostrarDetalle()
        println("Tipo: HotDesk")
        println("Tarifa base: $1200/hr")
    }
}