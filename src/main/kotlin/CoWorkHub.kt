package org.example

import kotlinx.coroutines.delay

class CoWorkHub {
    val nombre = "CoWorkHub"
    private val espacios = MutableList<EstadoEspacio>(10) { EstadoEspacio.Libre }
    private val historial = mutableListOf<Ticket>()
    private val recaudacionPorTipo = mutableMapOf<String, Double>()
    private var recaudacionTotal = 0.0
    private var siguienteTicket = 1

    fun validarCodigo(codigo: String) {
        val patron = Regex("^[A-Za-z]{2}\\d{2}[A-Za-z]{2}$")
        if (!patron.matches(codigo)) {
            throw CodigoInvalidoException("Código inválido: $codigo")
        }
    }
    suspend fun registrarEntrada(espacio: Espacio) {
        validarCodigo(espacio.codigo)

        val yaExiste = espacios.any {
            it is EstadoEspacio.Ocupado && it.espacio.codigo == espacio.codigo
        }
        if (yaExiste) {
            throw CodigoInvalidoException("Ya existe un espacio ocupado con código ${espacio.codigo}")
        }

        val indice = espacios.indexOfFirst { it is EstadoEspacio.Libre }
        if (indice == -1) {
            throw SinCapacidadException("No hay espacios libres disponibles")
        }
        
        espacios[indice] = EstadoEspacio.EnProceso("Registrando entrada")
        delay(3000)
        espacios[indice] = EstadoEspacio.Ocupado(espacio)
        println("Entrada registrada en la posición ${indice + 1}")
    }
    
    suspend fun registrarSalida(codigo: String, minutosUso: Long): Ticket {
        val indice = espacios.indexOfFirst { estado ->
            estado is EstadoEspacio.Ocupado && estado.espacio.codigo == codigo
        }
        if (indice == -1) {
            throw EspacioNoEncontradoException("No se encontró un espacio ocupado con código $codigo")
        }
        
        val estadoOcupado = espacios[indice] as EstadoEspacio.Ocupado
        val espacio = estadoOcupado.espacio


        espacios[indice] = EstadoEspacio.EnProceso("Calculando tarifa")
        delay(6500)

        val monto = espacio.calcularTotal(minutosUso)
        if (minutosUso < 0 || (monto <= 0.0 && espacio !is SalaReunion)) {
            espacios[indice] = estadoOcupado
            throw TarifaInvalidaException("El cálculo de la tarifa arrojó un monto inválido")
        }

        val ticket = Ticket(
            numero = siguienteTicket++,
            tipoEspacio = espacio::class.simpleName ?: "Espacio",
            codigoEspacio = espacio.codigo,
            tipoUsuario = espacio.tipoUsuario,
            minutosUso = minutosUso,
            montoPagado = monto
        )

        historial.add(ticket)
        recaudacionTotal += monto
        recaudacionPorTipo[ticket.tipoEspacio] = recaudacionPorTipo.getOrDefault(ticket.tipoEspacio, 0.0) + monto
        espacios[indice] = EstadoEspacio.Libre

        return ticket
    }
    fun marcarFueraDeServicio(posicion: Int, motivo: String) {
        val indice = posicion - 1
        if (indice !in espacios.indices) {
            throw EspacioNoEncontradoException("Posición inválida: $posicion. Debe estar entre 1 y ${espacios.size}")
        }
        if (espacios[indice] !is EstadoEspacio.Libre) {
            throw IllegalStateException("Solo se puede inhabilitar un espacio que esté Libre")
        }
        espacios[indice] = EstadoEspacio.FueraDeServicio(motivo)
    }

    fun habilitarEspacio(posicion: Int) {
        val indice = posicion - 1
        if (indice !in espacios.indices) {
            throw EspacioNoEncontradoException("Posición inválida: $posicion. Debe estar entre 1 y ${espacios.size}")
        }
        if (espacios[indice] !is EstadoEspacio.FueraDeServicio) {
            throw IllegalStateException("El espacio en la posición $posicion no está fuera de servicio")
        }
        espacios[indice] = EstadoEspacio.Libre
    }

    fun cantidadDisponibles(): Int = espacios.count { it is EstadoEspacio.Libre }

    fun ticketsDeMiembros(): List<Ticket> = historial.filter { it.tipoUsuario is TipoUsuario.Miembro }

    fun ingresoPromedio(): Double = if (historial.isEmpty()) 0.0 else recaudacionTotal / historial.size

    fun codigosFinalizados(): List<String> = historial.map { it.codigoEspacio }

    fun mayorTiempoUso(): Ticket? = historial.maxByOrNull { it.minutosUso }

    fun tipoConMayorIngreso(): String? = recaudacionPorTipo.maxByOrNull { it.value }?.key

    fun mostrarReporteCierre() {
        println("====================================")
        println("REPORTE DE CIERRE - $nombre")
        println("====================================")
        historial.forEach { ticket ->
            println("Ticket #${ticket.numero}")
            println("Tipo: ${ticket.tipoEspacio}")
            println("Código: ${ticket.codigoEspacio}")
            println("Tiempo: ${ticket.minutosUso} minutos")
            println("Monto: $${ticket.montoPagado}")
            println("------------------------------------")
        }
        println("Total recaudado: $$recaudacionTotal")
        println("Espacios atendidos: ${historial.size}")
        println("Ingreso promedio: $${ingresoPromedio()}")
        println("Mayor ingreso por tipo: ${tipoConMayorIngreso() ?: "Sin datos"}")
        println("Disponibles al cierre: ${cantidadDisponibles()}")
    }
}