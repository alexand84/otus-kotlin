package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.models.AppError
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ErrorMapperTest {

    @Test
    fun `maps all context errors to transport`() {
        val context = HandlerContext()
        context.errors.add(AppError("NOT_FOUND", "Not found", null))
        context.errors.add(AppError("INTERNAL", "Internal error", IllegalStateException("oops")))

        assertEquals(
            listOf(
                ErrorResponseDto(code = "NOT_FOUND", message = "Not found"),
                ErrorResponseDto(code = "INTERNAL", message = "Internal error"),
            ),
            context.toTransportErrors()
        )
    }

    @Test
    fun `maps first error or returns null when there are no errors`() {
        val context = HandlerContext()
        assertNull(context.toTransportError())

        context.errors.add(AppError("BAD_REQUEST", "Bad request", null))

        assertEquals(
            ErrorResponseDto(code = "BAD_REQUEST", message = "Bad request"),
            context.toTransportError()
        )
    }
}
