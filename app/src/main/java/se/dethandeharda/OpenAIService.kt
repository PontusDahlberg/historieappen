package se.dethandeharda

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.util.concurrent.TimeUnit

object OpenAIService {
    private const val BASE_URL = "https://api.openai.com/"

    fun create(apiKey: String): OpenAIApi {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request: Request = chain.request().newBuilder()
                    .addHeader("Authorization", "Bearer $apiKey")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(30, TimeUnit.SECONDS)      // Tid för att upprätta anslutning
            .readTimeout(120, TimeUnit.SECONDS)        // Tid för att läsa svar (viktigt för OpenAI)
            .writeTimeout(30, TimeUnit.SECONDS)        // Tid för att skicka request
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        return retrofit.create(OpenAIApi::class.java)
    }
} 