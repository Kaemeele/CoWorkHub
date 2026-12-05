# CoWorkHub

Sistema de consola en Kotlin para la gestión de espacios de coworking, desarrollado con Programación Orientada a Objetos, colecciones, excepciones personalizadas y corrutinas (`kotlinx-coroutines-core`).

## Funcionalidades

- **Tipos de espacios (`Espacio` + herencia):**
  - `HotDesk`: tarifa base `$1.200/hr` (20% de descuento para usuarios `Miembro`).
  - `SalaReunion`: tarifa base `$3.500/hr` (cobro `$0` si el uso es menor a 30 minutos).
  - `OficinaPrivada`: tarifa base `$6.000/hr` (recargo del 30% si es `ejecutivaPremium`).
- **Cálculo de tarifas:** costo por tipo de espacio -> `+ 19% IVA` -> `50%` de descuento para usuarios `Corporativo`.
- **Control de estados (`EstadoEspacio`):** `Libre`, `Ocupado`, `EnProceso` y `FueraDeServicio` para una capacidad de 10 espacios.
- **Operaciones asíncronas:** `registrarEntrada` (`delay(3000)`) y `registrarSalida` (`delay(6500)`) mediante funciones `suspend`.
- **Manejo de errores:** validación de formato de código (`XX00XX`), capacidad máxima, espacio no encontrado y tarifas inválidas sin interrumpir la ejecución.
- **Consultas y reporte de cierre:** disponibilidad actual, tickets de miembros, ingreso promedio, códigos finalizados, mayor tiempo de uso y tipo de espacio con mayor recaudación.

## Estructura del proyecto

```text
src/
├── main/kotlin/
│   ├── CoWorkHub.kt
│   ├── Espacio.kt
│   ├── EstadoEspacio.kt
│   ├── Excepciones.kt
│   ├── HotDesk.kt
│   ├── Main.kt
│   ├── OficinaPrivada.kt
│   ├── SalaReunion.kt
│   ├── Ticket.kt
│   └── TipoUsuario.kt
└── test/kotlin/
    └── CoWorkHubTest.kt
```

## Requisitos y ejecución

- JDK 25 (configurado en `build.gradle.kts`)
- Gradle Wrapper incluido (`gradlew` / `gradlew.bat`)

Compilar el proyecto:
```bash
./gradlew build
```

Ejecutar las pruebas unitarias:
```bash
./gradlew test
```

Ejecutar la demostración automática:
```bash
./gradlew run
```

Ejecutar en modo menú interactivo:
```bash
./gradlew run --args="--interactivo"
```
