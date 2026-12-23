package me.alexand.traffic.analyzer.backend.app.kafka.listeners

import kotlinx.coroutines.runBlocking
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementCreateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toInfoElementResponseDto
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
class InfoElementKafkaListener(
    private val config: AppConfig,
    private val kafkaTemplate: KafkaTemplate<String, InfoElementResponseDto>,
    private val topics: KafkaTopicsProperties,
) {

    @KafkaListener(
        topics = ["\${app.kafka.topics.info-elements.request}"],
        properties = ["spring.json.value.default.type=me.alexand.traffic.analyzer.api.v1.dto.InfoElementRequestDto"],
    )
    fun onInfoElementsRequest(record: ConsumerRecord<String, InfoElementRequestDto>) {
        runBlocking {
            processInfoElementsMessage(
                config = config,
                kafkaTemplate = kafkaTemplate,
                responseTopic = topics.infoElements.response,
                record = record,
            )
        }
    }
}

suspend fun processInfoElementsMessage(
    config: AppConfig,
    kafkaTemplate: KafkaTemplate<String, InfoElementResponseDto>,
    responseTopic: String,
    record: ConsumerRecord<String, InfoElementRequestDto>,
) {
    val request = record.value()
    val response = config.handleUseCase(
        useCase = "${record.topic()}/${request.action}",
        source = ::processInfoElementsMessage.name,
        chainResolver = { infoElementChain(request) },
        getRequest = { fromTransport(request) },
        toResponse = { toInfoElementResponseDto() },
    )
    kafkaTemplate.sendResponse(responseTopic, record, response)
}

private fun ApiV1Chains.infoElementChain(request: InfoElementRequestDto): HandlerChain =
    when (request) {
        is InfoElementListRequestDto -> infoElements.list
        is InfoElementCreateRequestDto -> infoElements.create
        is InfoElementUpdateRequestDto -> infoElements.update
        is InfoElementDeleteRequestDto -> infoElements.delete
        else -> throw UnknownActionException("Неизвестное действие информационного элемента: ${request.action}")
    }
