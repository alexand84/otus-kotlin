package me.alexand.traffic.analyzer.backend.app.ktor.routes

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementCreateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toInfoElementResponseDto
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.handleUseCase
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain

/**
 * @author Alexander Sidorov
 */
fun Route.infoElementV1Routes(config: AppConfig) {
    route("/elements") {
        post("/list") {
            call.processInfoElementsCall(
                config = config,
                chainResolver = { infoElements.list },
                receiveRequest = { call.receive<InfoElementListRequestDto>() },
            )
        }
        post("/create") {
            call.processInfoElementsCall(
                config = config,
                chainResolver = { infoElements.create },
                receiveRequest = { call.receive<InfoElementCreateRequestDto>() },
            )
        }
        post("/update") {
            call.processInfoElementsCall(
                config = config,
                chainResolver = { infoElements.update },
                receiveRequest = { call.receive<InfoElementUpdateRequestDto>() },
            )
        }
        post("/delete") {
            call.processInfoElementsCall(
                config = config,
                chainResolver = { infoElements.delete },
                receiveRequest = { call.receive<InfoElementDeleteRequestDto>() },
            )
        }
    }
}

suspend fun ApplicationCall.processInfoElementsCall(
    config: AppConfig,
    chainResolver: ApiV1Chains.() -> HandlerChain,
    receiveRequest: suspend () -> InfoElementRequestDto,
): Unit = respond(
    config.handleUseCase(
        useCase = request.path(),
        source = ::processInfoElementsCall.name,
        chainResolver = chainResolver,
        getRequest = { fromTransport(receiveRequest()) },
        toResponse = { toInfoElementResponseDto() },
    )
)
