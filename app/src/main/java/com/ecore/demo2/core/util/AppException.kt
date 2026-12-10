package com.ecore.demo2.core.util

import com.ecore.demo2.R
import com.ecore.demo2.core.ui.UiText
import com.ecore.demo2.core.ui.UiText.Resource
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Error de negocio con un mensaje ya pensado para mostrarse al usuario. */
class AppException(val userMessage: UiText) : Exception((userMessage as? UiText.Literal)?.value) {
    constructor(message: String) : this(UiText.Literal(message))
}

/** Traduce cualquier error a un texto legible. Los ViewModels usan esto; las pantallas solo muestran el texto. */
fun Throwable.toUserMessage(): UiText = when (this) {
    is AppException -> userMessage
    is HttpException -> when (code()) {
        400, 422 -> Resource(R.string.invalid_request)
        401 -> Resource(R.string.invalid_session)
        404 -> Resource(R.string.backend_not_found)
        409 -> Resource(R.string.email_already_exists)
        in 500..599 -> Resource(R.string.backend_server_error, listOf(code()))
        else -> Resource(R.string.backend_request_error, listOf(code()))
    }
    is IOException -> Resource(R.string.backend_connection_error)
    is SerializationException -> Resource(R.string.unexpected_backend_response)
    is IllegalArgumentException -> message?.let { Resource(R.string.invalid_configuration, listOf(it)) }
        ?: Resource(R.string.invalid_backend_configuration)
    else -> message?.let { UiText.Literal(it) } ?: Resource(R.string.unexpected_error)
}
