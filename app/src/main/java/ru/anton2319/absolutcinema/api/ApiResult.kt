package ru.anton2319.absolutcinema.api

sealed interface ApiResult<out T> {
    data class Ok<out T>(val value: T) : ApiResult<T>
    data class Rejected(val status: Int, val error: String) : ApiResult<Nothing>
    data class Failed(val cause: Throwable) : ApiResult<Nothing>
}
