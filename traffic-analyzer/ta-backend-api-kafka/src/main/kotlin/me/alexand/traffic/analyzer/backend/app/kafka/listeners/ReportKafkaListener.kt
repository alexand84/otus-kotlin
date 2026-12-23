package me.alexand.traffic.analyzer.backend.app.kafka.listeners

import kotlinx.coroutines.runBlocking
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.api.v1.mappers.fromTransport
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportReportResponse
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
class ReportKafkaListener(
    private val config: AppConfig,
    private val kafkaTemplate: KafkaTemplate<String, ReportResponseDto>,
    private val topics: KafkaTopicsProperties,
) {

    @KafkaListener(
        topics = ["\${app.kafka.topics.reports.request}"],
        properties = ["spring.json.value.default.type=me.alexand.traffic.analyzer.api.v1.dto.ReportRequestDto"],
    )
    fun onReportsRequest(record: ConsumerRecord<String, ReportRequestDto>) {
        runBlocking {
            processReportsMessage(
                config = config,
                kafkaTemplate = kafkaTemplate,
                responseTopic = topics.reports.response,
                record = record,
            )
        }
    }
}

suspend fun processReportsMessage(
    config: AppConfig,
    kafkaTemplate: KafkaTemplate<String, ReportResponseDto>,
    responseTopic: String,
    record: ConsumerRecord<String, ReportRequestDto>,
) {
    val request = record.value()
    val response = config.handleUseCase(
        useCase = "${record.topic()}/${request.action}",
        source = ::processReportsMessage.name,
        chainResolver = { reportChain(request) },
        getRequest = { fromTransport(request) },
        toResponse = { toTransportReportResponse() },
    )
    kafkaTemplate.sendResponse(responseTopic, record, response)
}

private fun ApiV1Chains.reportChain(request: ReportRequestDto): HandlerChain =
    when (request) {
        is ReportQueryRequestDto -> reports.query
        else -> throw UnknownActionException("Неизвестное действие отчёта: ${request.action}")
    }
