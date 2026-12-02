package ru.anton2319.absolutcinema.api

import java.util.UUID

fun newRequestId(): String = UUID.randomUUID().toString()
