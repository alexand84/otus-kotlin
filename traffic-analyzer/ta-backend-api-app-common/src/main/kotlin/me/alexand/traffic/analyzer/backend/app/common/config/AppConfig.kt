package me.alexand.traffic.analyzer.backend.app.common.config

import org.slf4j.ILoggerFactory

/**
 * Конфигурация приложения.
 *
 * @author Alexander Sidorov
 */
interface AppConfig {
    val apiV1Chains: ApiV1Chains
    val loggerFactory: ILoggerFactory
}
