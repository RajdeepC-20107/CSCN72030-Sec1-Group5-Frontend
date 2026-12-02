package com.scadahmi.client.api.endpoint.devices

import ru.anton2319.absolutcinema.api.CommandResult
import ru.anton2319.absolutcinema.api.model.Envelope
import ru.anton2319.absolutcinema.api.model.remove.RemoveDevicePayload
import ru.anton2319.absolutcinema.api.newRequestId
import ru.anton2319.absolutcinema.api.safeApi
import ru.anton2319.absolutcinema.api.toApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class RemoveDevice(private val client: HttpClient) {
    suspend operator fun invoke(
        payload: RemoveDevicePayload,
        requestId: String = newRequestId()
    ): CommandResult = safeApi {
        client.post("api/devices/remove") {
            setBody(Envelope<RemoveDevicePayload>(requestId, payload))
        }.toApiResult()
    }
}
