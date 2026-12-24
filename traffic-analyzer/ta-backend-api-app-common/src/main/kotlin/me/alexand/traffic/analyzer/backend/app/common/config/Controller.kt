package me.alexand.traffic.analyzer.backend.app.common.config

import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.isFailed

suspend inline fun <R> AppConfig.handleUseCase(
    useCase: String,
    source: String,
    chainResolver: ApiV1Chains.() -> HandlerChain,
    crossinline getRequest: suspend HandlerContext.() -> Unit,
    crossinline toResponse: suspend HandlerContext.() -> R,
): R {
    //TODO сделать рефакторинг после реализации бизнес-логики
    val log = loggerFactory.getLogger(source)

    log.info("Request {} started", useCase)

    val context = HandlerContext()
    context.getRequest()
    apiV1Chains.chainResolver().execute(context)

    val response = context.toResponse()

    if (context.isFailed) {
        log.warn(
            "Request failed {}",
            useCase
        )
    } else {
        log.info("Request {} processed", useCase)
    }

    return response
}
