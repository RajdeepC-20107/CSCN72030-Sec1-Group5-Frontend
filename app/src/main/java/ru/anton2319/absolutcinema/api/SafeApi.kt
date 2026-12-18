package ru.anton2319.absolutcinema.api

import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <T> safeApi(block: () -> ApiResult<T>): ApiResult<T> =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiResult.Failed(e)
    }
