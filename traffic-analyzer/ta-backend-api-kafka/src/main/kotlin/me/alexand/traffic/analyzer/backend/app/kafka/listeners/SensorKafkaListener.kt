package me.alexand.traffic.analyzer.backend.app.kafka.listeners

import kotlinx.coroutines.runBlocking
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorGetRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportSensorResponse
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.handleUseCase
import me.alexand.traffic.analyzer.backend.app.kafka.config.KafkaTopicsProperties
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class SensorKafkaListener(
    private val config: AppConfig,
    private val kafkaTemplate: KafkaTemplate<String, SensorResponseDto>,
    private val topics: KafkaTopicsProperties,
) {

    @KafkaListener(
        topics = ["\${app.kafka.topics.sensors.request}"],
        properties = ["spring.json.value.default.type=me.alexand.traffic.analyzer.api.v1.dto.SensorRequestDto"],
    )
    fun onSensorsRequest(record: ConsumerRecord<String, SensorRequestDto>) {
        runBlocking {
            processSensorsMessage(
                config = config,
                kafkaTemplate = kafkaTemplate,
                responseTopic = topics.sensors.response,
                record = record,
            )
        }
    }
}

suspend fun processSensorsMessage(
    config: AppConfig,
    kafkaTemplate: KafkaTemplate<String, SensorResponseDto>,
    responseTopic: String,
    record: ConsumerRecord<String, SensorRequestDto>,
) {
    val request = record.value()
    val response = config.handleUseCase(
        useCase = "${record.topic()}/${request.action}",
        source = ::processSensorsMessage.name,
        chainResolver = { sensorChain(request) },
        getRequest = { fromTransport(request) },
        toResponse = { toTransportSensorResponse() },
    )
    kafkaTemplate.sendResponse(responseTopic, record, response)
}

private fun ApiV1Chains.sensorChain(request: SensorRequestDto): HandlerChain =
    when (request) {
        is SensorListRequestDto -> sensors.list
        is SensorGetRequestDto -> sensors.get
        is SensorUpdateRequestDto -> sensors.update
        is SensorDeleteRequestDto -> sensors.delete
        is SensorHeartbeatRequestDto -> sensors.heartbeat
        else -> throw UnknownActionException("Неизвестное действие сенсора: ${request.action}")
    }
