package com.example.allyeojusyong.network

import com.example.allyeojusyong.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class ExtractRequest(val text: String, val today: String)

/** 서버(api/extract.js) 응답. dueDate가 null이면 마감일 못 찾음(EX-02). */
data class ExtractResponse(
    val title: String?,
    val dueDate: String?,   // "YYYY-MM-DD"
    val dueTime: String?,   // "HH:mm"
    val summary: String?
)

interface ExtractApi {
    @POST("api/extract")
    suspend fun extract(@Body body: ExtractRequest): ExtractResponse
}

object Network {
    /** SERVER_URL이 비어 있으면 호출 시 예외 -> 화면에서 네트워크 오류(EX-03)로 처리 */
    val api: ExtractApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder().header("x-app-key", BuildConfig.APP_KEY).build())
            }
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl(BuildConfig.SERVER_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExtractApi::class.java)
    }
}
