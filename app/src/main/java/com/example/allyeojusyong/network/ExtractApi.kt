package com.example.allyeojusyong.network

import com.example.allyeojusyong.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

/** 첨부 1개: type은 "image/jpeg" 또는 "application/pdf", data는 base64 문자열 */
data class AttachmentDto(val type: String, val data: String)

/** 첨부가 있으면 text는 사용자 코멘트 */
data class ExtractRequest(
    val text: String,
    val today: String,
    val attachments: List<AttachmentDto> = emptyList()
)

/** 마감 1개. dueDate가 null이면 마감일 못 찾음(EX-02). */
data class ExtractItem(
    val title: String?,
    val dueDate: String?,   // "YYYY-MM-DD"
    val dueTime: String?,   // "HH:mm"
    val summary: String?
)

/** 서버(api/extract.js) 응답. 마감이 빠른 순서, 최소 1개 */
data class ExtractResponse(val deadlines: List<ExtractItem>?)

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
            .callTimeout(90, TimeUnit.SECONDS) // 사진·PDF 여러 개는 글보다 오래 걸릴 수 있음
            .build()
        Retrofit.Builder()
            .baseUrl(BuildConfig.SERVER_URL.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExtractApi::class.java)
    }
}
