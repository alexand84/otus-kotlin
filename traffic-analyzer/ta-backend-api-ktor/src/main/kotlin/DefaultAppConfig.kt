package me.alexand.traffic.analyzer.backend.app.ktor

import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.stubs.stubApiV1Chains
import org.slf4j.ILoggerFactory
import org.slf4j.LoggerFactory

/**
 * Реализация конфигурации приложения по умолчанию.
 *
 * @author Alexander Sidorov
 */
fun defaultAppConfig(): AppConfig {
    return object : AppConfig {
        override val apiV1Chains: ApiV1Chains = stubApiV1Chains()
        override val loggerFactory: ILoggerFactory = LoggerFactory.getILoggerFactory()
    }
}
