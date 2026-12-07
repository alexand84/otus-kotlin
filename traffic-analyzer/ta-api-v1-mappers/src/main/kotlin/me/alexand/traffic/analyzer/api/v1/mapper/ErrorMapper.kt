package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.models.AppError

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.toTransportErrors(): List<ErrorResponseDto> = errors.map { it.toTransport() }

fun HandlerContext.toTransportError(): ErrorResponseDto? = errors.firstOrNull()?.toTransport()

internal fun AppError.toTransport(): ErrorResponseDto = ErrorResponseDto(
    code = code,
    message = message
)
