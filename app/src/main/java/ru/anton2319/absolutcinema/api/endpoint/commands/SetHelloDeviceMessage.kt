package com.scadahmi.client.api.endpoint.commands

import ru.anton2319.absolutcinema.api.CommandResult
import ru.anton2319.absolutcinema.api.model.Envelope
import ru.anton2319.absolutcinema.api.model.command.SetHelloDeviceMessagePayload
import ru.anton2319.absolutcinema.api.newRequestId
import ru.anton2319.absolutcinema.api.safeApi
import ru.anton2319.absolutcinema.api.toApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class SetHelloDeviceMessage(private val client: HttpClient) {
    suspend operator fun invoke(
        messages: Map<String, String>,
        requestId: String = newRequestId()
    ): CommandResult = safeApi {
        client.post("api/commands/set-message") {
            setBody(Envelope(requestId, SetHelloDeviceMessagePayload(messages)))
        }.toApiResult()
    }
}
