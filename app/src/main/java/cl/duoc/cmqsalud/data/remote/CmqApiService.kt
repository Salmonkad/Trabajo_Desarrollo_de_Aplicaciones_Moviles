package cl.duoc.cmqsalud.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CmqApiService {
    @GET("Documentos")
    suspend fun obtenerDocumentos(): List<DocumentoDto>

    @POST("Documentos")
    suspend fun crearDocumento(@Body documento: DocumentoDto): DocumentoDto

    @PUT("Documentos/{id}")
    suspend fun actualizarDocumento(
        @Path("id") id: String,
        @Body documento: DocumentoDto
    ): DocumentoDto

    @DELETE("Documentos/{id}")
    suspend fun eliminarDocumento(@Path("id") id: String)
}