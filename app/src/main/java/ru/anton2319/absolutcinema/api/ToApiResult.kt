package ru.anton2319.absolutcinema.api

import ru.anton2319.absolutcinema.api.model.ApiResponse
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.serializer

suspend inline fun <reified T> HttpResponse.toApiResult(): ApiResult<T> {
    val text = bodyAsText()
    if (status.isSuccess()) return ApiResult.Ok(ApiJson.decodeFromString(serializer<T>(), text))
    val error = runCatching {
        ApiJson.decodeFromString(ApiResponse.serializer(JsonElement.serializer()), text).error
    }.getOrNull()
    return ApiResult.Rejected(status.value, error ?: text)
}
