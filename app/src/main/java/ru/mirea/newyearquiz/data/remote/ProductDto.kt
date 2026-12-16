package ru.mirea.newyearquiz.data.remote

/**
 * DTO — ответ сети DummyJSON (https://dummyjson.com/products?limit=20).
 * Поля соответствуют JSON, Gson создаёт объекты через no-arg конструктор
 * со значениями по умолчанию, если поле отсутствует в ответе.
 */
data class ProductsResponseDto(
    val products: List<ProductDto> = emptyList(),
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0
)

data class ProductDto(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val thumbnail: String = "",
    val rating: Double = 0.0,
    val tags: List<String> = emptyList()
)
