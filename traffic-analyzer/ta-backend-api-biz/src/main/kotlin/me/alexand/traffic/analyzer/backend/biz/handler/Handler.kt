package me.alexand.traffic.analyzer.backend.biz.handler

import me.alexand.traffic.analyzer.common.context.HandlerContext

/**
 * @author Alexander Sidorov
 */
fun interface Handler {

    suspend fun handle(context: HandlerContext)
}
