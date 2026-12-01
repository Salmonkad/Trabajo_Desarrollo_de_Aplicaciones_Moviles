package cl.duoc.cmqsalud

import cl.duoc.cmqsalud.ui.login.validarRutChileno
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RutValidatorTest {

    @Test
    fun rutValido_conPuntosYGuion_retornaTrue() {
        val rutEntrada = "12.345.678-5"
        val resultado = validarRutChileno(rutEntrada)
        assertTrue(resultado)
    }

    @Test
    fun rutInvalido_digitoIncorrecto_retornaFalse() {
        val rutInvalido = "12.345.678-0"
        val resultado = validarRutChileno(rutInvalido)
        assertFalse(resultado)
    }

    @Test
    fun rutBorde_cadenaVacia_retornaFalse() {
        val rutVacio = ""
        val resultado = validarRutChileno(rutVacio)
        assertFalse(resultado)
    }
}