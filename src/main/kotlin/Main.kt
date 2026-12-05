package org.example

import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime

fun main() = runBlocking {
    val sistema = CoWorkHub()

    println("=== INICIANDO SISTEMA CoWorkHub ===")

    val hd1 = HotDesk("HD12CD", "Puesto Zona A", LocalDateTime.now(), TipoUsuario.Miembro)
    val hd2 = HotDesk("HD99ZA", "Puesto Zona B", LocalDateTime.now(), TipoUsuario.Visitante)
    val sala = SalaReunion("SR22TO", "Sala Coliseo", LocalDateTime.now(), TipoUsuario.Visitante)
    val oficina1 = OficinaPrivada("OP44RG", "Oficina Cumbre", LocalDateTime.now(), TipoUsuario.Corporativo, true)
    val oficina2 = OficinaPrivada("OP77RG", "Oficina Vista", LocalDateTime.now(), TipoUsuario.Visitante, false)

    val espacioInvalido = HotDesk("123ABC", "Puesto Inválido", LocalDateTime.now(), TipoUsuario.Visitante)

    val espaciosAProbar = listOf(hd1, hd2, sala, oficina1, oficina2, espacioInvalido)

    for (espacio in espaciosAProbar) {
        try {
            println("\nIntentando registrar entrada para: ${espacio.codigo}")
            sistema.registrarEntrada(espacio)
        } catch (e: Exception) {
            println("[ALERTA DE NEGOCIO] ${e.message}")
        }
    }

    println("\nEspacios disponibles actualmente: ${sistema.cantidadDisponibles()}")

    println("\n--- PRUEBA: LLENANDO CAPACIDAD DEL SISTEMA ---")
    for (i in 1..6) {
        val extra = HotDesk("EX1${i}TR", "Extra $i", LocalDateTime.now(), TipoUsuario.Visitante)
        try {
            sistema.registrarEntrada(extra)
        } catch (e: Exception) {
            println("[ALERTA DE CAPACIDAD] ${e.message}")
        }
    }

    val salidasPrueba = listOf(
        Pair("HD12CD", 75L),
        Pair("HD99ZA", 180L),
        Pair("SR22TO", 25L),
        Pair("OP44RG", 120L),
        Pair("OP77RG", 45L),
        Pair("XX99XX", 60L)
    )

    for ((codigo, minutos) in salidasPrueba) {
        try {
            println("\nProcesando salida para el código: $codigo ($minutos minutos)")
            val ticket = sistema.registrarSalida(codigo, minutos)
            println("-> ¡Ticket #${ticket.numero} emitido con éxito! Monto pagado: $${ticket.montoPagado}")
        } catch (e: Exception) {
            println("[ALERTA DE NEGOCIO] ${e.message}")
        }
    }

    println("\n--- PRUEBA: TARIFA INVÁLIDA ---")
    try {
        sistema.registrarSalida("EX11TR", 0L)
    } catch (e: Exception) {
        println("[ALERTA DE TARIFA] ${e.message}")
    }

    println("\n--- CONSULTAS DE NEGOCIO ---")
    println("Tickets de usuarios miembro: ${sistema.ticketsDeMiembros().size}")
    println("Ingreso promedio por espacio: $${sistema.ingresoPromedio()}")
    println("Códigos finalizados: ${sistema.codigosFinalizados()}")
    val mayor = sistema.mayorTiempoUso()
    println("Espacio con mayor tiempo de uso: ${mayor?.codigoEspacio ?: "Ninguno"} (${mayor?.minutosUso ?: 0} mins)")
    println("Tipo de espacio con mayor ingreso: ${sistema.tipoConMayorIngreso() ?: "Ninguno"}")

    println("\n")
    sistema.mostrarReporteCierre()
}