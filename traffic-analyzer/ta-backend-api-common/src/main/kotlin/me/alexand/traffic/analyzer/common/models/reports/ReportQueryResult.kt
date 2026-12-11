package me.alexand.traffic.analyzer.common.models.reports

/**
 * Результат выполнения динамического отчёта.
 *
 * @author Alexander Sidorov
 */
data class ReportQueryResult(
    val columns: List<ReportColumn>,
    val rows: List<Map<String, Any>>,
    val totalRows: Long,
    val executionTimeMs: Long
)
