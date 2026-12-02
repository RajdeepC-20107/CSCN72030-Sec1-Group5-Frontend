package com.scadahmi.client.api.endpoint.devices

import ru.anton2319.absolutcinema.api.ApiResult
import ru.anton2319.absolutcinema.api.model.dto.DeviceSnapshotDto
import ru.anton2319.absolutcinema.api.safeApi
import ru.anton2319.absolutcinema.api.toApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode

class GetDevices(private val client: HttpClient) {
    suspend operator fun invoke(since: Int = 0): ApiResult<DeviceSnapshotDto?> =
        safeApi<DeviceSnapshotDto?> {
            val response = client.get("api/devices") { parameter("since", since) }
            if (response.status == HttpStatusCode.NotModified) ApiResult.Ok(null)
            else response.toApiResult<DeviceSnapshotDto>()
        }
}
