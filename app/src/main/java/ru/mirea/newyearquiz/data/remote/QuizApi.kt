package ru.mirea.newyearquiz.data.remote

import retrofit2.http.GET

/**
 * Сетевой API (Retrofit + Gson, только suspend-функции).
 * BASE_URL подключается в Network.api.
 */
interface QuizApi {

    /** Список «тематических паков» (маппинг Product -> Pack описан в отчёте). */
    @GET("products?limit=20")
    suspend fun getProducts(): ProductsResponseDto
}
