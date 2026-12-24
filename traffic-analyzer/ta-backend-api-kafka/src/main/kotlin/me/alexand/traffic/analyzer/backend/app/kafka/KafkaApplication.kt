package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.backend.app.kafka.config.KafkaTopicsProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(KafkaTopicsProperties::class)
class KafkaApplication

fun main(args: Array<String>) {
    runApplication<KafkaApplication>(*args)
}
