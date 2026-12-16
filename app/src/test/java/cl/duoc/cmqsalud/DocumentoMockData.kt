package cl.duoc.cmqsalud

import cl.duoc.cmqsalud.data.remote.DocumentoDto
import cl.duoc.cmqsalud.model.CategoriaDocumento
import cl.duoc.cmqsalud.model.DocumentoFuncionario
import cl.duoc.cmqsalud.model.EstadoDocumento

object DocumentoMockData {

    fun crearDocumentoPendiente(
        id: Int = 1,
        titulo: String = "Contrato Indefinido",
        rut: String = "12.345.678-5"
    ) = DocumentoFuncionario(
        id = id,
        titulo = titulo,
        centroSalud = "CESFAM Quilpué",
        categoria = CategoriaDocumento.CONTRATO,
        autor = rut,
        fecha = "15/12/2026 10:00",
        observaciones = "Documento de prueba",
        estado = EstadoDocumento.PENDIENTE,
        rutaFoto = null,
        fechaModificacion = "15/12/2026 10:00",
        version = 1
    )

    fun crearDocumentoAprobado(id: Int = 2) = crearDocumentoPendiente(
        id = id,
        titulo = "Certificado Título"
    ).copy(
        categoria = CategoriaDocumento.CERTIFICADO,
        estado = EstadoDocumento.VALIDADO,
        revisadoPor = "Recursos Humanos",
        fechaModificacion = "15/12/2026 11:00"
    )

    fun crearDocumentoRechazado(id: Int = 3) = crearDocumentoPendiente(
        id = id,
        titulo = "Certificado Antecedentes"
    ).copy(
        categoria = CategoriaDocumento.ANTECEDENTES,
        estado = EstadoDocumento.RECHAZADO,
        motivoRechazo = "Documento vencido",
        revisadoPor = "Jefatura",
        fechaModificacion = "15/12/2026 11:30"
    )

    fun crearDtoRespuesta(
        id: String = "1",
        titulo: String = "Contrato Indefinido",
        estado: String = "Pendiente de Revisión"
    ) = DocumentoDto(
        id = id,
        titulo = titulo,
        categoria = "Contrato",
        sucursal = "CESFAM Quilpué",
        fecha = "15/12/2026 10:00",
        estado = estado,
        rutFuncionario = "12.345.678-5"
    )
}