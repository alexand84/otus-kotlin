package me.alexand.traffic.analyzer.backend.stubs.report

import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.reports.ReportColumn
import me.alexand.traffic.analyzer.common.models.reports.ReportQueryResult

/**
 * Заглушечные модели отчётов.
 *
 * @author Alexander Sidorov
 */
object ReportStubs {

    val queryResult = ReportQueryResult(
        columns = listOf(
            ReportColumn(
                name = "src_ip",
                dataType = IpfixDataType.IPV4_ADDRESS,
                field = "src_ip",
                role = InfoElementRole.KEY
            ),
            ReportColumn(
                name = "bytes",
                dataType = IpfixDataType.UNSIGNED64,
                field = "bytes",
                role = InfoElementRole.METRIC
            )
        ),
        rows = listOf(
            mapOf("src_ip" to "192.168.1.10", "bytes" to 1_024L),
            mapOf("src_ip" to "192.168.1.20", "bytes" to 4_096L)
        ),
        totalRows = 2,
        executionTimeMs = 12
    )
}
