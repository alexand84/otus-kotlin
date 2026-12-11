package me.alexand.traffic.analyzer.common.models.reports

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
    val step: String = DEFAULT_STEP,
    val groupBy: List<String>? = null,
    val filters: List<ReportFilter>? = null,
    val limit: Int = DEFAULT_LIMIT
) {
    companion object {
        const val DEFAULT_STEP = "1m"
        const val DEFAULT_LIMIT = 1000
    }
}
