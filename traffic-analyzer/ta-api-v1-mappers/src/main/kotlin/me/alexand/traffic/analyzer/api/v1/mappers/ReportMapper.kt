package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.ReportColumnDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportFilterDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportMetricDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.reportAction
import me.alexand.traffic.analyzer.common.context.reportQuery
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import me.alexand.traffic.analyzer.common.models.reports.ReportColumn
import me.alexand.traffic.analyzer.common.models.reports.ReportFilter
import me.alexand.traffic.analyzer.common.models.reports.ReportMetric
import me.alexand.traffic.analyzer.common.models.reports.ReportQuery
import me.alexand.traffic.analyzer.common.models.reports.ReportQueryResult

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: ReportRequestDto) {
    when (request) {
        is ReportQueryRequestDto -> fromTransport(request)
    }
}

fun HandlerContext.fromTransport(request: ReportQueryRequestDto) {
    reportAction = ReportAction.QUERY
    reportQuery = request.toInternal()
}

fun HandlerContext.toTransportReportResponse(): ReportResponseDto {
    val action = reportAction
        ?: throw UnknownActionException("Тип сценария отчёта не задан")

    return when (action) {
        ReportAction.QUERY -> (reportQueryResult?.toTransport() ?: ReportQueryResponseDto())
            .copy(errors = toTransportErrors())
    }
}

internal fun ReportQueryRequestDto.toInternal(): ReportQuery = ReportQuery(
    from = from.toInstant(),
    to = to.toInstant(),
    metrics = metrics.map { it.toInternal() },
    sensorIds = sensorIds,
    step = step ?: ReportQuery.DEFAULT_STEP,
    groupBy = groupBy,
    filters = filters?.map { it.toInternal() },
    limit = limit ?: ReportQuery.DEFAULT_LIMIT
)

internal fun ReportQueryResult.toTransport() = ReportQueryResponseDto(
    columns = columns.map { it.toTransport() },
    rows = rows,
    totalRows = totalRows,
    executionTimeMs = executionTimeMs,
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

internal fun ReportColumn.toTransport(): ReportColumnDto = ReportColumnDto(
    name = name,
    dataType = dataType.toTransport(),
    `field` = field,
    role = role?.toTransport()
)
