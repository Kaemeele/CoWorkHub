package org.example

import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class CoWorkHubTest {

    @Test
    fun `calculo de tarifas cumple reglas de negocio e IVA`() {
        val ahora = LocalDateTime.now()
        val hdMiembro = HotDesk("HD12CD", "Zona A", ahora, TipoUsuario.Miembro)
        val hdVisitante = HotDesk("HD99ZA", "Zona B", ahora, TipoUsuario.Visitante)
        val sala = SalaReunion("SR22TO", "Sala Coliseo", ahora, TipoUsuario.Visitante)
        val oficinaPremiumCorp = OficinaPrivada("OP44RG", "Cumbre", ahora, TipoUsuario.Corporativo, true)
        val oficinaNormal = OficinaPrivada("OP77RG", "Vista", ahora, TipoUsuario.Visitante, false)

        assertEquals(1428.0, hdMiembro.calcularTotal(75L), 0.01)
        assertEquals(4284.0, hdVisitante.calcularTotal(180L), 0.01)
        assertEquals(0.0, sala.calcularTotal(25L), 0.01)
        assertEquals(4165.0, sala.calcularTotal(60L), 0.01)
        assertEquals(9282.0, oficinaPremiumCorp.calcularTotal(120L), 0.01)
        assertEquals(5355.0, oficinaNormal.calcularTotal(45L), 0.01)
    }

    @Test
    fun `validarCodigo acepta formato valido y rechaza invalido`() {
        val hub = CoWorkHub()
        hub.validarCodigo("HD12CD")

        assertFailsWith<CodigoInvalidoException> {
            hub.validarCodigo("123ABC")
        }
    }

    @Test
    fun `registrarSalida de codigo inexistente lanza EspacioNoEncontradoException`() = runBlocking {
        val hub = CoWorkHub()
        assertFailsWith<EspacioNoEncontradoException> {
            hub.registrarSalida("XX99XX", 60L)
        }
        Unit
    }

    @Test
    fun `flujo completo de entrada salida tarifa invalida y consultas`() = runBlocking {
        val hub = CoWorkHub()
        val hd = HotDesk("HD12CD", "Zona A", LocalDateTime.now(), TipoUsuario.Miembro)

        hub.registrarEntrada(hd)
        assertEquals(9, hub.cantidadDisponibles())

        assertFailsWith<TarifaInvalidaException> {
            hub.registrarSalida("HD12CD", 0L)
        }

        val ticket = hub.registrarSalida("HD12CD", 75L)
        assertEquals(1428.0, ticket.montoPagado, 0.01)
        assertEquals(10, hub.cantidadDisponibles())
        assertEquals(1, hub.ticketsDeMiembros().size)
        assertEquals(1428.0, hub.ingresoPromedio(), 0.01)
        assertEquals(listOf("HD12CD"), hub.codigosFinalizados())
        assertNotNull(hub.mayorTiempoUso())
        assertEquals("HotDesk", hub.tipoConMayorIngreso())
    }

    @Test
    fun `rechaza codigo duplicado y tiempo negativo en SalaReunion`() = runBlocking {
        val hub = CoWorkHub()
        val sala = SalaReunion("SR22TO", "Sala Coliseo", LocalDateTime.now(), TipoUsuario.Visitante)

        hub.registrarEntrada(sala)

        assertFailsWith<CodigoInvalidoException> {
            hub.registrarEntrada(SalaReunion("SR22TO", "Otra Sala", LocalDateTime.now(), TipoUsuario.Visitante))
        }

        assertFailsWith<TarifaInvalidaException> {
            hub.registrarSalida("SR22TO", -5L)
        }

        val ticket = hub.registrarSalida("SR22TO", 25L)
        assertEquals(0.0, ticket.montoPagado, 0.01)
    }

    @Test
    fun `marcarFueraDeServicio y habilitarEspacio actualizan disponibilidad`() {
        val hub = CoWorkHub()
        assertEquals(10, hub.cantidadDisponibles())

        hub.marcarFueraDeServicio(1, "Mantenimiento eléctrico")
        assertEquals(9, hub.cantidadDisponibles())

        hub.habilitarEspacio(1)
        assertEquals(10, hub.cantidadDisponibles())
    }
}
