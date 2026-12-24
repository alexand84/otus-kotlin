package me.alexand.traffic.analyzer.backend.app.ktor.routes

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorGetRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportSensorResponse
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.handleUseCase
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain

/**
 * @author Alexander Sidorov
 */
fun Route.sensorV1Routes(config: AppConfig) {
    route("/sensors") {
        post("/list") {
            call.processSensorsCall(
                config = config,
                chainResolver = { sensors.list },
                receiveRequest = { call.receive<SensorListRequestDto>() },
            )
        }
        post("/get") {
            call.processSensorsCall(
                config = config,
                chainResolver = { sensors.get },
                receiveRequest = { call.receive<SensorGetRequestDto>() },
            )
        }
        post("/update") {
            call.processSensorsCall(
                config = config,
                chainResolver = { sensors.update },
                receiveRequest = { call.receive<SensorUpdateRequestDto>() },
            )
        }
        post("/delete") {
            call.processSensorsCall(
                config = config,
                chainResolver = { sensors.delete },
                receiveRequest = { call.receive<SensorDeleteRequestDto>() },
            )
        }
        post("/heartbeat") {
            call.processSensorsCall(
                config = config,
                chainResolver = { sensors.heartbeat },
                receiveRequest = { call.receive<SensorHeartbeatRequestDto>() },
            )
        }
    }
}

suspend fun ApplicationCall.processSensorsCall(
    config: AppConfig,
    chainResolver: ApiV1Chains.() -> HandlerChain,
    receiveRequest: suspend () -> SensorRequestDto,
): Unit = respond(
    config.handleUseCase(
        useCase = request.path(),
        source = ::processSensorsCall.name,
        chainResolver = chainResolver,
        getRequest = { fromTransport(receiveRequest()) },
        toResponse = { toTransportSensorResponse() },
    )
)
