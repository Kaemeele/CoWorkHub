package org.example

sealed class TipoUsuario {
    object Visitante : TipoUsuario()
    object Miembro : TipoUsuario()
    object Corporativo : TipoUsuario()
}