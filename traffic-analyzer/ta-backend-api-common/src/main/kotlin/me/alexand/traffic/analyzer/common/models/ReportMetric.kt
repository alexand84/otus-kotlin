package me.alexand.traffic.analyzer.common.models

import me.alexand.traffic.analyzer.common.enums.AggregationType

/**
 * Метрика для агрегации в отчёте.
 *
 * @author Alexander Sidorov
 */
data class ReportMetric(
    val field: String,
    val aggregation: AggregationType
)
