package ru.mirea.newyearquiz.data.remote

import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Ручная сборка Retrofit без Hilt (как требует ПР №5).
 * Объект-синглтон лениво создаёт один экземпляр QuizApi на всё приложение.
 */
object Network {
    private const val BASE_URL = "https://dummyjson.com/"

    val api: QuizApi by lazy {
        // Логгер HTTP-запросов — удобно демонстрировать в отчёте (Logcat, тег "OkHttp")
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(QuizApi::class.java)
    }
}
