package cl.duoc.cmqsalud.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://6b21ab6f41ba3cb43e8fe872.mockapi.io/"

    val apiService: CmqApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CmqApiService::class.java)
    }
}