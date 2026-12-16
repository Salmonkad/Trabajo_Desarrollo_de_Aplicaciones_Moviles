package cl.duoc.cmqsalud.data.remote

import com.google.gson.annotations.SerializedName

data class DocumentoDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("titulo") val titulo: String,
    @SerializedName("categoria") val categoria: String,
    @SerializedName("sucursal") val sucursal: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("rutFuncionario") val rutFuncionario: String,
    @SerializedName("observaciones") val observaciones: String = "",
    @SerializedName("motivoRechazo") val motivoRechazo: String = "",
    @SerializedName("revisadoPor") val revisadoPor: String = "",
    @SerializedName("version") val version: Int = 1
)