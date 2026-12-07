package me.alexand.traffic.analyzer.common.models

import me.alexand.traffic.analyzer.common.enums.FilterOperator

/**
 * Условие фильтрации отчёта.
 *
 * @author Alexander Sidorov
 */
data class ReportFilter(
    val field: String,
    val operator: FilterOperator,
    val value: String
)
