package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime

class TemplateDefinitionDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes template definition`() {
        val dto = TemplateDefinitionDto(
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
        val result = mapper.readValue(json, TemplateDefinitionDto::class.java)

        assertEquals(dto, result)
        assertEquals(true, json.contains("\"exportedAt\""))
        assertEquals(false, json.contains("\"updatedAt\""))
    }
}
