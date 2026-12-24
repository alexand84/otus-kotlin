package me.alexand.traffic.analyzer.backend.app.ktor.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto

/**
 * @author Alexander Sidorov
 */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<BadRequestException> { call, cause ->
            call.respondBadRequest("Bad request", cause.cause)
        }
        exception<ContentTransformationException> { call, cause ->
            call.respondBadRequest("Invalid request body", cause.cause)
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponseDto(
                    code = "INTERNAL",
                    message = "Internal server error"
                )
            )
        }
    }
}

private suspend fun ApplicationCall.respondBadRequest(message: String, cause: Throwable?) {
    respond(
        HttpStatusCode.BadRequest,
        ErrorResponseDto(
            code = "BAD_REQUEST",
            message = message,
            details = cause?.message?.let { mapOf("reason" to it) }
        )
    )
}
