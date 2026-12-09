package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.*

class TemplateResponseDtoTest : AbstractDtoTest() {

    private val template = TemplateDto(
        id = 10L,
        sensorId = UUID.fromString("00000000-0000-0000-0000-000000000001"),
        observationDomainId = 42L,
        templateId = 256,
        exportedAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
        fields = listOf(
            TemplateFieldDto(
                id = 1L,
                templateId = 256L,
                position = 0,
                enterpriseId = 0L,
                elementId = 1,
            ),
        ),
    )

    @Test
    fun `serializes and deserializes list response`() {
        val dto = TemplateListResponseDto(
            templates = listOf(template),
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"LIST\""))
        assertEquals(dto.copy(action = "LIST"), result)
    }

    @Test
    fun `serializes and deserializes save response`() {
        val dto = TemplateSaveResponseDto(
            template = template,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"SAVE\""))
        assertEquals(dto.copy(action = "SAVE"), result)
    }
}
