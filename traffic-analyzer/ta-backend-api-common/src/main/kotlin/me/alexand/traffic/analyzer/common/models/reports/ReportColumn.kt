package me.alexand.traffic.analyzer.common.models.reports

import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.enums.InfoElementRole

/**
 * Метаданные выходной колонки отчёта.
 *
 * @author Alexander Sidorov
 */
data class ReportColumn(
    val name: String,
    val dataType: IpfixDataType,
    val field: String? = null,
    val role: InfoElementRole? = null
)
