package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime

class TemplateRequestDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes list request`() {
        val dto = TemplateListRequestDto(
            action = "LIST",
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateRequestDto::class.java)

        assertTrue(result is TemplateListRequestDto)
        assertEquals("LIST", result.action)
    }

    @Test
    fun `serializes and deserializes save request`() {
        val dto = TemplateSaveRequestDto(
            action = "SAVE",
            exporterIp = "192.168.1.45",
            observationDomainId = 42L,
            templateId = 256,
            exportedAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
            fields = listOf(
                TemplateFieldDefinitionDto(
                    position = 0,
                    enterpriseId = 0L,
                    elementId = 1,
                ),
            ),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateRequestDto::class.java)

        assertEquals(dto, result)
    }
}
