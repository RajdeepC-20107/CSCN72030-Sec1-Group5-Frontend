package com.scadahmi.client.api.endpoint.show

import ru.anton2319.absolutcinema.api.ApiResult
import ru.anton2319.absolutcinema.api.model.dto.ShowStateDto
import ru.anton2319.absolutcinema.api.safeApi
import ru.anton2319.absolutcinema.api.toApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class GetShowState(private val client: HttpClient) {
    suspend operator fun invoke(): ApiResult<ShowStateDto> = safeApi {
        client.get("api/show").toApiResult()
    }
}
