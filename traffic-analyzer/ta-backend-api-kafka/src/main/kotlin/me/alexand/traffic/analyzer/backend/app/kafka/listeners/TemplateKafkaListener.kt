package me.alexand.traffic.analyzer.backend.app.kafka.listeners

import kotlinx.coroutines.runBlocking
import me.alexand.traffic.analyzer.api.v1.dto.TemplateListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateSaveRequestDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportTemplateResponse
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
class TemplateKafkaListener(
    private val config: AppConfig,
    private val kafkaTemplate: KafkaTemplate<String, TemplateResponseDto>,
    private val topics: KafkaTopicsProperties,
) {

    @KafkaListener(
        topics = ["\${app.kafka.topics.templates.request}"],
        properties = ["spring.json.value.default.type=me.alexand.traffic.analyzer.api.v1.dto.TemplateRequestDto"],
    )
    fun onTemplatesRequest(record: ConsumerRecord<String, TemplateRequestDto>) {
        runBlocking {
            processTemplatesMessage(
                config = config,
                kafkaTemplate = kafkaTemplate,
                responseTopic = topics.templates.response,
                record = record,
            )
        }
    }
}

suspend fun processTemplatesMessage(
    config: AppConfig,
    kafkaTemplate: KafkaTemplate<String, TemplateResponseDto>,
    responseTopic: String,
    record: ConsumerRecord<String, TemplateRequestDto>,
) {
    val request = record.value()
    val response = config.handleUseCase(
        useCase = "${record.topic()}/${request.action}",
        source = ::processTemplatesMessage.name,
        chainResolver = { templateChain(request) },
        getRequest = { fromTransport(request) },
        toResponse = { toTransportTemplateResponse() },
    )
    kafkaTemplate.sendResponse(responseTopic, record, response)
}

private fun ApiV1Chains.templateChain(request: TemplateRequestDto): HandlerChain =
    when (request) {
        is TemplateListRequestDto -> templates.list
        is TemplateSaveRequestDto -> templates.save
        else -> throw UnknownActionException("Неизвестное действие шаблона: ${request.action}")
    }
