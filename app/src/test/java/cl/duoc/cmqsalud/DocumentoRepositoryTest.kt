package cl.duoc.cmqsalud

import cl.duoc.cmqsalud.data.local.DocumentoDao
import cl.duoc.cmqsalud.data.remote.CmqApiService
import cl.duoc.cmqsalud.data.remote.DocumentoDto
import cl.duoc.cmqsalud.data.repositorio.DocumentoRepository
import cl.duoc.cmqsalud.model.CategoriaDocumento
import cl.duoc.cmqsalud.model.DocumentoFuncionario
import cl.duoc.cmqsalud.model.EstadoDocumento
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.kotlin.times

class DocumentoRepositoryTest {

    @Mock
    private lateinit var daoMock: DocumentoDao

    @Mock
    private lateinit var apiMock: CmqApiService

    private lateinit var repository: DocumentoRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        repository = DocumentoRepository(daoMock, apiMock)
    }

    @Test
    fun guardarDocumento_invocaApiYInsertarEnDao() = runTest {
        val docPrueba = DocumentoFuncionario(
            id = 1,
            titulo = "Contrato Indefinido",
            centroSalud = "CESFAM Quilpué",
            categoria = CategoriaDocumento.CONTRATO,
            autor = "12.345.678-5",
            fecha = "15/12/2026 10:00",
            observaciones = "Documento de prueba",
            estado = EstadoDocumento.PENDIENTE,
            rutaFoto = null,
            fechaModificacion = "15/12/2026 10:00",
            version = 1
        )
        val dtoRespuesta = DocumentoDto(
            id = "1",
            titulo = "Contrato Indefinido",
            categoria = "Contrato",
            sucursal = "CESFAM Quilpué",
            fecha = "15/12/2026 10:00",
            estado = "Pendiente de Revisión",
            rutFuncionario = "12.345.678-5"
        )

        whenever(apiMock.crearDocumento(any())).thenReturn(dtoRespuesta)
        whenever(daoMock.insertar(any())).thenReturn(1L)

        repository.guardarDocumento(docPrueba)

        verify(apiMock).crearDocumento(any())
        verify(daoMock).insertar(any())
    }

    @Test
    fun aprobarDocumento_actualizaEstadoEnApiYDao() = runTest {
        val docAprobado = DocumentoFuncionario(
            id = 2,
            titulo = "Certificado Título",
            centroSalud = "CESFAM Quilpué",
            categoria = CategoriaDocumento.CERTIFICADO,
            autor = "12.345.678-5",
            fecha = "15/12/2026 10:15",
            observaciones = "",
            estado = EstadoDocumento.VALIDADO,
            rutaFoto = null,
            fechaModificacion = "15/12/2026 11:00",
            version = 1
        )
        val dtoRespuesta = DocumentoDto(
            id = "2",
            titulo = "Certificado Título",
            categoria = "Certificado",
            sucursal = "CESFAM Quilpué",
            fecha = "15/12/2026 10:15",
            estado = "Validado",
            rutFuncionario = "12.345.678-5"
        )

        whenever(apiMock.actualizarDocumento(any(), any())).thenReturn(dtoRespuesta)

        repository.actualizarDocumento(docAprobado)

        verify(apiMock).actualizarDocumento(any(), any())
        verify(daoMock).actualizar(docAprobado)
        assertEquals(EstadoDocumento.VALIDADO, docAprobado.estado)
    }

    @Test
    fun sincronizarDesdeApi_convierteDtoAModeloLocal() = runTest {
        val listaRemota = listOf(
            DocumentoDto(
                id = "5",
                titulo = "Certificado Antecedentes",
                categoria = "Antecedentes",
                sucursal = "CESFAM Quilpué",
                fecha = "15/12/2026 12:00",
                estado = "Validado",
                rutFuncionario = "12.345.678-5"
            )
        )
        whenever(apiMock.obtenerDocumentos()).thenReturn(listaRemota)

        val resultado = repository.sincronizarDesdeApi()

        assertEquals(1, resultado.size)
        assertEquals(5, resultado[0].id)
        assertEquals(EstadoDocumento.VALIDADO, resultado[0].estado)
    }
    @Test
    fun sincronizarDesdeApi_soportaGranVolumenDeDocumentos() = runTest {
        val listaMasivaDto = List(500) { i ->
            DocumentoDto(
                id = (i + 1).toString(),
                titulo = "Certificado Médico #${i + 1}",
                categoria = "Licencia Médica",
                sucursal = "CESFAM Quilpué",
                fecha = "16/12/2026",
                estado = if (i % 2 == 0) "Pendiente de Revisión" else "Validado",
                rutFuncionario = "12.345.678-5",
                observaciones = "Registro de carga masiva $i"
            )
        }

        whenever(apiMock.obtenerDocumentos()).thenReturn(listaMasivaDto)

        val resultado = repository.sincronizarDesdeApi()

        assertEquals(500, resultado.size)
        verify(daoMock, times(500)).insertar(any())
    }

}