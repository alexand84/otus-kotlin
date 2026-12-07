package me.alexand.traffic.analyzer.common.models

import java.time.Instant
import java.util.UUID

/**
 * Запрос динамического отчёта.
 *
 * @author Alexander Sidorov
 */
data class ReportQuery(
    val from: Instant,
    val to: Instant,
    val metrics: List<ReportMetric>,
    val sensorIds: List<UUID>? = null,
    val step: String = "1m",
    val groupBy: List<String>? = null,
    val filters: List<ReportFilter>? = null,
    val limit: Int = 1000
)
