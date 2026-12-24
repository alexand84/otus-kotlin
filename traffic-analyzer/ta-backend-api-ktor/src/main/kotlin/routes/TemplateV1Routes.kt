package me.alexand.traffic.analyzer.backend.app.ktor.routes

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import me.alexand.traffic.analyzer.api.v1.dto.TemplateListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateSaveRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportTemplateResponse
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.handleUseCase
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain

/**
 * @author Alexander Sidorov
 */
fun Route.templateV1Routes(config: AppConfig) {
    route("/templates") {
        post("/list") {
            call.processTemplatesCall(
                config = config,
                chainResolver = { templates.list },
                receiveRequest = { call.receive<TemplateListRequestDto>() },
            )
        }
        post("/save") {
            call.processTemplatesCall(
                config = config,
                chainResolver = { templates.save },
                receiveRequest = { call.receive<TemplateSaveRequestDto>() },
            )
        }
    }
}

suspend fun ApplicationCall.processTemplatesCall(
    config: AppConfig,
    chainResolver: ApiV1Chains.() -> HandlerChain,
    receiveRequest: suspend () -> TemplateRequestDto,
): Unit = respond(
    config.handleUseCase(
        useCase = request.path(),
        source = ::processTemplatesCall.name,
        chainResolver = chainResolver,
        getRequest = { fromTransport(receiveRequest()) },
        toResponse = { toTransportTemplateResponse() },
    )
)
