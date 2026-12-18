package com.scadahmi.client.api.endpoint.show

import ru.anton2319.absolutcinema.api.ApiResult
import ru.anton2319.absolutcinema.api.model.ApiResponse
import ru.anton2319.absolutcinema.api.model.dto.ShowStateDto
import ru.anton2319.absolutcinema.api.safeApi
import ru.anton2319.absolutcinema.api.toApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.post

class PrevTrackShow(private val client: HttpClient) {
    suspend operator fun invoke(): ApiResult<ApiResponse<ShowStateDto>> = safeApi {
        client.post("api/show/prev").toApiResult()
    }
}
