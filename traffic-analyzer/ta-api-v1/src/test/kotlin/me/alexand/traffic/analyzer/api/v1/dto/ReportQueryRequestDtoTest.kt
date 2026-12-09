package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime

class ReportQueryRequestDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes report query request`() {
        val dto = ReportQueryRequestDto(
            action = "QUERY",
            from = OffsetDateTime.parse("2026-11-27T10:00:00Z"),
            to = OffsetDateTime.parse("2026-11-27T11:00:00Z"),
            metrics = listOf(ReportMetricDto(field = "src_ip", aggregation = AggregationType.SUM)),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, ReportRequestDto::class.java)

        assertTrue(json.contains("\"action\":\"QUERY\""))
        assertEquals(dto, result)
    }
}
