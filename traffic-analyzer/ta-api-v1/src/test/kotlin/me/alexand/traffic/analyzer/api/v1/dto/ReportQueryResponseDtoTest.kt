package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReportQueryResponseDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes report query response`() {
        val dto = ReportQueryResponseDto(
            columns = listOf(ReportColumnDto(name = "src_ip", dataType = DataType.IPV4_ADDRESS)),
            rows = listOf(mapOf("src_ip" to "192.168.1.45")),
            totalRows = 1L,
            executionTimeMs = 5L,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, ReportResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"QUERY\""))
        assertEquals(dto.copy(action = "QUERY"), result)
    }
}
