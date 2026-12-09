package me.alexand.traffic.analyzer.common.models.sensors

import java.time.Instant

/**
 * Статистика активности одного сенсора за интервал с предыдущей отправки
 * heartbeat. Сенсор определяется по IP экспортёра и домену наблюдения,
 * накопительный счётчик пакетов ведёт backend.
 *
 * @author Alexander Sidorov
 */
data class SensorHeartbeat(
    val exporterIp: String,
    val observationDomainId: Long,
    val packetsReceived: Long,
    val lastSeenAt: Instant
)
