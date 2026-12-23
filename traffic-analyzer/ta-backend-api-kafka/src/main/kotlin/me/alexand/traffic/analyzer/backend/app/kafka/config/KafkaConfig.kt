package me.alexand.traffic.analyzer.backend.app.kafka.config

import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.stubs.stubApiV1Chains
import org.apache.kafka.clients.admin.NewTopic
import org.slf4j.ILoggerFactory
import org.slf4j.LoggerFactory.getILoggerFactory
import org.springframework.boot.kafka.autoconfigure.DefaultKafkaProducerFactoryCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaAdmin
import org.springframework.kafka.support.serializer.JacksonJsonSerializer
import tools.jackson.databind.json.JsonMapper

@Configuration
class KafkaConfig {

    @Bean
    fun appConfig(): AppConfig = object : AppConfig {
        override val apiV1Chains: ApiV1Chains = stubApiV1Chains()
        override val loggerFactory: ILoggerFactory = getILoggerFactory()
    }

    @Bean
    fun kafkaProducerFactoryCustomizer(jsonMapper: JsonMapper): DefaultKafkaProducerFactoryCustomizer =
        DefaultKafkaProducerFactoryCustomizer { factory ->
            @Suppress("UNCHECKED_CAST")
            (factory as DefaultKafkaProducerFactory<Any, Any>)
                .valueSerializer = JacksonJsonSerializer<Any>(jsonMapper)
        }

    @Bean
    fun kafkaTopics(topics: KafkaTopicsProperties): KafkaAdmin.NewTopics {
        val names = listOf(
            topics.infoElements.request,
            topics.infoElements.response,
            topics.sensors.request,
            topics.sensors.response,
            topics.templates.request,
            topics.templates.response,
            topics.reports.request,
            topics.reports.response,
        )
        return KafkaAdmin.NewTopics(
            *names.map { NewTopic(it, TOPIC_PARTITIONS, TOPIC_REPLICATION_FACTOR) }.toTypedArray()
        )
    }

    companion object {
        private const val TOPIC_PARTITIONS = 1
        private const val TOPIC_REPLICATION_FACTOR: Short = 1
    }
}

