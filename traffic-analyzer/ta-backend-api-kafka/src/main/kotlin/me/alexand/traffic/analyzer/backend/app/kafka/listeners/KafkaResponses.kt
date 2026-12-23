package me.alexand.traffic.analyzer.backend.app.kafka.listeners

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.producer.ProducerRecord
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.KafkaHeaders

internal fun <T : Any> KafkaTemplate<String, T>.sendResponse(
    responseTopic: String,
    request: ConsumerRecord<String, *>,
    response: T,
) {
    val responseRecord = ProducerRecord(responseTopic, request.key(), response)
    val correlationId = request.headers().lastHeader(KafkaHeaders.CORRELATION_ID)?.value()
        ?: request.key()?.toByteArray()

    if (correlationId != null) {
        responseRecord.headers().add(KafkaHeaders.CORRELATION_ID, correlationId)
    }

    send(responseRecord).get()
}
