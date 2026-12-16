package cl.duoc.cmqsalud

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

object ValidacionesCmq {
    fun validarMotivoRechazo(motivo: String): Boolean {
        return motivo.trim().length >= 5
    }

    fun validarFormatoRut(rut: String): Boolean {
        val limpio = rut.trim()
        return limpio.length in 9..12 && limpio.contains("-")
    }
}

class ValidacionesDocumentoTest {

    @Test
    fun motivoRechazoValido_devuelveTrue() {
        assertTrue(ValidacionesCmq.validarMotivoRechazo("Firma ilegible en el documento"))
    }

    @Test
    fun motivoRechazoInvalidoCorto_devuelveFalse() {
        assertFalse(ValidacionesCmq.validarMotivoRechazo("Mal"))
    }

    @Test
    fun motivoRechazoCasoBordeCincoCaracteres_devuelveTrue() {
        assertTrue(ValidacionesCmq.validarMotivoRechazo("Falta"))
    }

    @Test
    fun rutValido_devuelveTrue() {
        assertTrue(ValidacionesCmq.validarFormatoRut("12.345.678-5"))
    }

    @Test
    fun rutSinGuion_devuelveFalse() {
        assertFalse(ValidacionesCmq.validarFormatoRut("123456785"))
    }
}