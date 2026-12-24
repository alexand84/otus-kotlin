package me.alexand.traffic.analyzer.backend.biz.handler

import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.isFailed

/**
 * @author Alexander Sidorov
 */
class HandlerChain(vararg handlers: Handler) {

    private val handlers = handlers.toList()

    suspend fun execute(context: HandlerContext) {
        if (context.isFailed) return

        for (handler in handlers) {
            handler.handle(context)
            if (context.isFailed) return
        }
    }
}
