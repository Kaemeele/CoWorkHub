package org.example

sealed class EstadoEspacio {
    object Libre : EstadoEspacio()

    data class Ocupado(val espacio: Espacio) : EstadoEspacio()

    data class EnProceso(val motivo: String) : EstadoEspacio()

    data class FueraDeServicio(val motivo: String) : EstadoEspacio()
}