package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.AggregationType
import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.FilterOperator
import me.alexand.traffic.analyzer.api.v1.dto.ReportColumnDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportFilterDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportMetricDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.reportAction
import me.alexand.traffic.analyzer.common.context.reportQuery
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.enums.AggregationType as AggregationTypeDomain
import me.alexand.traffic.analyzer.common.enums.FilterOperator as FilterOperatorDomain
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.AppError
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import me.alexand.traffic.analyzer.common.models.reports.ReportColumn
import me.alexand.traffic.analyzer.common.models.reports.ReportFilter
import me.alexand.traffic.analyzer.common.models.reports.ReportMetric
import me.alexand.traffic.analyzer.common.models.reports.ReportQueryResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.UUID

class ReportMapperTest {

    private val from = OffsetDateTime.parse("2026-11-27T10:00:00Z")
    private val to = OffsetDateTime.parse("2026-11-27T11:00:00Z")

    @Test
    fun `maps query into context with defaults`() {
        val context = HandlerContext()

        context.fromTransport(
            ReportQueryRequestDto(
                action = "QUERY",
                from = from,
                to = to,
                metrics = listOf(ReportMetricDto(field = "bytes", aggregation = AggregationType.SUM)),
            )
        )

        assertEquals(ReportAction.QUERY, context.reportAction)
        val query = requireNotNull(context.reportQuery)
        assertEquals(from.toInstant(), query.from)
        assertEquals(to.toInstant(), query.to)
        assertEquals("1m", query.step)
        assertEquals(1000, query.limit)
        assertNull(query.sensorIds)
        assertNull(query.groupBy)
        assertNull(query.filters)
        assertEquals(
            listOf(ReportMetric(field = "bytes", aggregation = AggregationTypeDomain.SUM)),
            query.metrics
        )
    }

    @Test
    fun `maps full query into context`() {
        val context = HandlerContext()

        context.fromTransport(
            ReportQueryRequestDto(
                action = "QUERY",
                from = from,
                to = to,
                metrics = listOf(ReportMetricDto(field = "bytes", aggregation = AggregationType.AVG)),
                sensorIds = listOf(UUID.fromString("00000000-0000-0000-0000-000000000001")),
                step = "5m",
                groupBy = listOf("src_ip"),
                filters = listOf(
                    ReportFilterDto(field = "src_ip", operator = FilterOperator.EQ, value = "192.168.1.45")
                ),
                limit = 100,
            )
        )

        val query = requireNotNull(context.reportQuery)
        assertEquals(from.toInstant(), query.from)
        assertEquals(to.toInstant(), query.to)
        assertEquals("5m", query.step)
        assertEquals(100, query.limit)
        assertEquals(listOf(UUID.fromString("00000000-0000-0000-0000-000000000001")), query.sensorIds)
        assertEquals(listOf("src_ip"), query.groupBy)
        assertEquals(
            listOf(ReportFilter(field = "src_ip", operator = FilterOperatorDomain.EQ, value = "192.168.1.45")),
            query.filters
        )
    }

    @Test
    fun `maps report result to transport`() {
        val context = HandlerContext()
        context.reportAction = ReportAction.QUERY
        context.reportQueryResult = ReportQueryResult(
            columns = listOf(
                ReportColumn(
                    name = "src_ip",
                    dataType = IpfixDataType.IPV4_ADDRESS,
                    field = "src_ip",
                    role = InfoElementRole.KEY,
                ),
            ),
            rows = listOf(mapOf("src_ip" to "192.168.1.45")),
            totalRows = 1L,
            executionTimeMs = 5L,
        )

        assertEquals(
            ReportQueryResponseDto(
                columns = listOf(
                    ReportColumnDto(
                        name = "src_ip",
                        dataType = DataType.IPV4_ADDRESS,
                        field = "src_ip",
                        role = ElementRole.KEY,
                    ),
                ),
                rows = listOf(mapOf("src_ip" to "192.168.1.45")),
                totalRows = 1L,
                executionTimeMs = 5L,
                errors = emptyList(),
            ),
            context.toTransportReportResponse()
        )
    }

    @Test
    fun `maps report result with errors`() {
        val context = HandlerContext()
        context.reportAction = ReportAction.QUERY
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            ReportQueryResponseDto(errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка"))),
            context.toTransportReportResponse()
        )
    }

    @Test
    fun `round trips metric and filter`() {
        val metric = ReportMetricDto(field = "bytes", aggregation = AggregationType.MAX)
        assertEquals(metric, metric.toInternal().toTransport())

        val filter = ReportFilterDto(field = "src_ip", operator = FilterOperator.LIKE, value = "10.%")
        assertEquals(filter, filter.toInternal().toTransport())
    }

    @Test
    fun `maps column with optional fields`() {
        val column = ReportColumn(name = "src_ip", dataType = IpfixDataType.IPV4_ADDRESS)

        assertNull(column.toTransport().role)
        assertNull(column.toTransport().field)
    }

    @Test
    fun `fails to map missing action`() {
        val context = HandlerContext()

        val exception = assertThrows(UnknownActionException::class.java) { context.toTransportReportResponse() }
        assertEquals("Тип сценария отчёта не задан", exception.message)
    }

    @Test
    fun `maps empty response when result is not formed`() {
        val context = HandlerContext()
        context.reportAction = ReportAction.QUERY

        assertEquals(
            ReportQueryResponseDto(errors = emptyList()),
            context.toTransportReportResponse()
        )
    }
}
