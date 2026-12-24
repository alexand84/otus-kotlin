package me.alexand.traffic.analyzer.backend.biz.handler

import me.alexand.traffic.analyzer.common.context.HandlerContext

@DslMarker
annotation class HandlerChainDsl

@HandlerChainDsl
class HandlerChainBuilder internal constructor() {

    private val handlers = mutableListOf<Handler>()

    fun step(block: suspend HandlerContext.() -> Unit) {
        handlers += Handler { context -> context.block() }
    }

    internal fun build() = HandlerChain(*handlers.toTypedArray())
}

fun handlerChain(block: HandlerChainBuilder.() -> Unit): HandlerChain =
    HandlerChainBuilder().apply(block).build()
