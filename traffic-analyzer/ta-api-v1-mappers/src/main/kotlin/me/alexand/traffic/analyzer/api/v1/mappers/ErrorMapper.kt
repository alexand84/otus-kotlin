package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.models.AppError

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.toTransportErrors() = errors.map { it.toTransport() }

fun HandlerContext.toTransportError() = errors.firstOrNull()?.toTransport()

internal fun AppError.toTransport() = ErrorResponseDto(
    code = code,
    message = message
)
