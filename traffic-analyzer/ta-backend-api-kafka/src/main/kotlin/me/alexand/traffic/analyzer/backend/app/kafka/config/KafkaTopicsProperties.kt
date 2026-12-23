package me.alexand.traffic.analyzer.backend.app.kafka.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.kafka.topics")
data class KafkaTopicsProperties(
    val infoElements: TopicPair,
    val sensors: TopicPair,
    val templates: TopicPair,
    val reports: TopicPair,
) {
    data class TopicPair(
        val request: String,
        val response: String,
    )
}
