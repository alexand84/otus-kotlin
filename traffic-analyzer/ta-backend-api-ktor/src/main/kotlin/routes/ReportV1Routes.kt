package me.alexand.traffic.analyzer.backend.app.ktor.routes

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportReportResponse
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.handleUseCase
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain

/**
 * @author Alexander Sidorov
 */
fun Route.reportV1Routes(config: AppConfig) {
    route("/reports") {
        post("/query") {
            call.processReportsCall(
                config = config,
                chainResolver = { reports.query },
                receiveRequest = { call.receive<ReportQueryRequestDto>() },
            )
        }
    }
}

suspend fun ApplicationCall.processReportsCall(
    config: AppConfig,
    chainResolver: ApiV1Chains.() -> HandlerChain,
    receiveRequest: suspend () -> ReportRequestDto,
): Unit = respond(
    config.handleUseCase(
        useCase = request.path(),
        source = ::processReportsCall.name,
        chainResolver = chainResolver,
        getRequest = { fromTransport(receiveRequest()) },
        toResponse = { toTransportReportResponse() },
    )
)
