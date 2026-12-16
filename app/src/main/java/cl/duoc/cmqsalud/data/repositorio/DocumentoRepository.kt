package cl.duoc.cmqsalud.data.repositorio

import cl.duoc.cmqsalud.data.local.DocumentoDao
import cl.duoc.cmqsalud.data.remote.CmqApiService
import cl.duoc.cmqsalud.data.remote.DocumentoDto
import cl.duoc.cmqsalud.data.remote.RetrofitClient
import cl.duoc.cmqsalud.model.CategoriaDocumento
import cl.duoc.cmqsalud.model.DocumentoFuncionario
import cl.duoc.cmqsalud.model.EstadoDocumento
import kotlinx.coroutines.flow.Flow

class DocumentoRepository(
    private val dao: DocumentoDao,
    private val api: CmqApiService = RetrofitClient.apiService
) {
    val documentos: Flow<List<DocumentoFuncionario>> = dao.obtenerTodos()

    suspend fun guardarDocumento(documento: DocumentoFuncionario) {
        val idRemoto = try {
            val creado = api.crearDocumento(documento.toDto(incluirId = false))
            creado.id?.toIntOrNull() ?: documento.id
        } catch (_: Exception) {
            documento.id
        }
        dao.insertar(documento.copy(id = idRemoto))
    }

    suspend fun actualizarDocumento(documento: DocumentoFuncionario) {
        try {
            if (documento.id > 0) {
                api.actualizarDocumento(documento.id.toString(), documento.toDto(incluirId = true))
            }
        } catch (_: Exception) {
            // Mantiene persistencia local en Room si no hay conexión
        }
        dao.actualizar(documento)
    }

    suspend fun eliminarDocumento(documento: DocumentoFuncionario) {
        try {
            if (documento.id > 0) {
                api.eliminarDocumento(documento.id.toString())
            }
        } catch (_: Exception) {
            // Mantiene operación local si no hay conexión
        }
        dao.eliminar(documento)
    }

    suspend fun obtenerDocumentosRemotos(): List<DocumentoDto> {
        return api.obtenerDocumentos()
    }

    suspend fun sincronizarDesdeApi(): List<DocumentoFuncionario> {
        val remotos = api.obtenerDocumentos()
        val mapeados = remotos.map { dto ->
            DocumentoFuncionario(
                id = dto.id?.toIntOrNull() ?: 0,
                titulo = dto.titulo,
                centroSalud = dto.sucursal,
                categoria = when (dto.categoria.lowercase()) {
                    "contrato", "contratos" -> CategoriaDocumento.CONTRATO
                    "certificado", "certificados" -> CategoriaDocumento.CERTIFICADO
                    else -> CategoriaDocumento.ANTECEDENTES
                },
                autor = dto.rutFuncionario,
                fecha = dto.fecha,
                observaciones = dto.observaciones.ifBlank { "Sincronizado desde API institucional" },
                estado = when {
                    dto.estado.contains("Validado", ignoreCase = true) ||
                            dto.estado.contains(
                                "Aprobado",
                                ignoreCase = true
                            ) -> EstadoDocumento.VALIDADO

                    dto.estado.contains("Rechazado", ignoreCase = true) -> EstadoDocumento.RECHAZADO
                    else -> EstadoDocumento.PENDIENTE
                },
                rutaFoto = null,
                motivoRechazo = dto.motivoRechazo,
                revisadoPor = dto.revisadoPor,
                fechaModificacion = dto.fecha,
                version = dto.version
            )
        }
        mapeados.forEach { dao.insertar(it) }
        return mapeados
    }

    private fun DocumentoFuncionario.toDto(incluirId: Boolean): DocumentoDto {
        return DocumentoDto(
            id = if (incluirId && id > 0) id.toString() else null,
            titulo = titulo,
            categoria = when (categoria) {
                CategoriaDocumento.CONTRATO -> "Contrato"
                CategoriaDocumento.CERTIFICADO -> "Certificado"
                CategoriaDocumento.ANTECEDENTES -> "Antecedentes"
                else -> categoria.name.lowercase().replaceFirstChar { it.uppercase() }
            },
            sucursal = centroSalud,
            fecha = fecha,
            estado = when (estado) {
                EstadoDocumento.PENDIENTE -> "Pendiente de Revisión"
                EstadoDocumento.VALIDADO -> "Validado"
                EstadoDocumento.RECHAZADO -> "Rechazado"
                else -> estado.name.lowercase().replaceFirstChar { it.uppercase() }
            },
            rutFuncionario = autor,
            observaciones = observaciones,
            motivoRechazo = motivoRechazo,
            revisadoPor = revisadoPor,
            version = version
        )
    }
}