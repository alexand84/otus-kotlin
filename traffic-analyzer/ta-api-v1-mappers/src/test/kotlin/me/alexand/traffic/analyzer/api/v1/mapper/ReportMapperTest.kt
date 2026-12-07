package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.AggregationType
import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.FilterOperator
import me.alexand.traffic.analyzer.api.v1.dto.ReportColumnDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportFilterDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportMetricDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryResultDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.reportQuery
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.enums.AggregationType as AggregationTypeDomain
import me.alexand.traffic.analyzer.common.enums.FilterOperator as FilterOperatorDomain
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.ReportColumn
import me.alexand.traffic.analyzer.common.models.ReportFilter
import me.alexand.traffic.analyzer.common.models.ReportMetric
import me.alexand.traffic.analyzer.common.models.ReportQueryResult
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
            ReportQueryDto(
                from = from,
                to = to,
                metrics = listOf(ReportMetricDto(field = "bytes", aggregation = AggregationType.SUM)),
            )
        )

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
    fun `round trips full query`() {
        val dto = ReportQueryDto(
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

        assertEquals(dto, dto.toInternal().toTransport())
    }

    @Test
    fun `maps report result to transport`() {
        val context = HandlerContext()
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
            ReportQueryResultDto(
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
            ),
            context.toTransportReportQueryResult()
        )
    }

    @Test
    fun `round trips report result`() {
        val dto = ReportQueryResultDto(
            columns = listOf(ReportColumnDto(name = "src_ip", dataType = DataType.IPV4_ADDRESS)),
            rows = listOf(mapOf("src_ip" to "192.168.1.45")),
            totalRows = 1L,
            executionTimeMs = 5L,
        )

        assertEquals(dto, dto.toInternal().toTransport())
    }

    @Test
    fun `maps metric filter and column with optional fields`() {
        assertEquals(
            ReportMetric(field = "bytes", aggregation = AggregationTypeDomain.MAX),
            ReportMetricDto(field = "bytes", aggregation = AggregationType.MAX).toInternal()
        )
        assertEquals(
            ReportFilter(field = "src_ip", operator = FilterOperatorDomain.LIKE, value = "10.%"),
            ReportFilterDto(field = "src_ip", operator = FilterOperator.LIKE, value = "10.%").toInternal()
        )

        val column = ReportColumn(name = "src_ip", dataType = IpfixDataType.IPV4_ADDRESS)
        assertNull(column.toTransport().role)
        assertNull(column.toTransport().field)
    }

    @Test
    fun `fails when report result is not formed`() {
        val context = HandlerContext()

        assertThrows(IllegalArgumentException::class.java) {
            context.toTransportReportQueryResult()
        }
    }
}
