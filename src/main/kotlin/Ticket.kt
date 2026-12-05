package org.example


data class Ticket(
    val numero: Int,
    val tipoEspacio: String,
    val codigoEspacio: String,
    val tipoUsuario: TipoUsuario,
    val minutosUso: Long,
    val montoPagado: Double
)