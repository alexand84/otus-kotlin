package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.AppError
import java.time.Instant
import java.util.*

/**
 * @author Alexander Sidorov
 */
val HandlerContext.errors: MutableList<AppError> by DefaultAttribute("errors") { mutableListOf() }

val HandlerContext.isFailed: Boolean
    get() = errors.isNotEmpty()

val HandlerContext.startedAt: Instant by DefaultAttribute("startedAt") { Instant.now() }

var HandlerContext.requestId: String by DefaultAttribute("requestId") { UUID.randomUUID().toString() }
