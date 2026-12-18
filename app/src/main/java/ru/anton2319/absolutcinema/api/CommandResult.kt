package ru.anton2319.absolutcinema.api

import ru.anton2319.absolutcinema.api.model.ApiResponse
import kotlinx.serialization.json.JsonElement

typealias CommandResult = ApiResult<ApiResponse<JsonElement>>
