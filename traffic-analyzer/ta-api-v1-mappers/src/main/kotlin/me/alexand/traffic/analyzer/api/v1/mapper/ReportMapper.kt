package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.ReportColumnDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportFilterDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportMetricDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryResultDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.reportQuery
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.models.ReportColumn
import me.alexand.traffic.analyzer.common.models.ReportFilter
import me.alexand.traffic.analyzer.common.models.ReportMetric
import me.alexand.traffic.analyzer.common.models.ReportQuery
import me.alexand.traffic.analyzer.common.models.ReportQueryResult
import java.time.ZoneOffset

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: ReportQueryDto) {
    reportQuery = request.toInternal()
}

fun HandlerContext.toTransportReportQueryResult(): ReportQueryResultDto =
    requireNotNull(reportQueryResult) { "Результат отчёта не сформирован" }.toTransport()

internal fun ReportQueryDto.toInternal(): ReportQuery = ReportQuery(
    from = from.toInstant(),
    to = to.toInstant(),
    metrics = metrics.map { it.toInternal() },
    sensorIds = sensorIds,
    step = step ?: "1m",
    groupBy = groupBy,
    filters = filters?.map { it.toInternal() },
    limit = limit ?: 1000
)

internal fun ReportQuery.toTransport(): ReportQueryDto = ReportQueryDto(
    from = from.atOffset(ZoneOffset.UTC),
    to = to.atOffset(ZoneOffset.UTC),
    metrics = metrics.map { it.toTransport() },
    sensorIds = sensorIds,
    step = step,
    groupBy = groupBy,
    filters = filters?.map { it.toTransport() },
    limit = limit
)

internal fun ReportMetricDto.toInternal(): ReportMetric = ReportMetric(
    field = `field`,
    aggregation = aggregation.toDomain()
)

internal fun ReportMetric.toTransport(): ReportMetricDto = ReportMetricDto(
    `field` = field,
    aggregation = aggregation.toTransport()
)

internal fun ReportFilterDto.toInternal(): ReportFilter = ReportFilter(
    field = `field`,
    operator = `operator`.toDomain(),
    value = `value`
)

internal fun ReportFilter.toTransport(): ReportFilterDto = ReportFilterDto(
    `field` = field,
    `operator` = operator.toTransport(),
    `value` = value
)

internal fun ReportColumnDto.toInternal(): ReportColumn = ReportColumn(
    name = name,
    dataType = dataType.toDomain(),
    field = `field`,
    role = role?.toDomain()
)

internal fun ReportColumn.toTransport(): ReportColumnDto = ReportColumnDto(
    name = name,
    dataType = dataType.toTransport(),
    `field` = field,
    role = role?.toTransport()
)

internal fun ReportQueryResultDto.toInternal(): ReportQueryResult = ReportQueryResult(
    columns = columns.map { it.toInternal() },
    rows = rows,
    totalRows = totalRows,
    executionTimeMs = executionTimeMs
)

internal fun ReportQueryResult.toTransport(): ReportQueryResultDto = ReportQueryResultDto(
    columns = columns.map { it.toTransport() },
    rows = rows,
    totalRows = totalRows,
    executionTimeMs = executionTimeMs
)
