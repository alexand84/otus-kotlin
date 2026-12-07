package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.UUID

class SensorWithTemplatesDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes sensor with templates`() {
        val dto = SensorWithTemplatesDto(
            id = UUID.fromString("00000000-0000-0000-0000-000000000001"),
            name = "collector-1",
            currentIp = "192.168.1.45",
            observationDomainId = 42L,
            firstSeenAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
            lastSeenAt = OffsetDateTime.parse("2026-11-27T11:00:00Z"),
            packetsReceived = 10L,
            isArchived = false,
            status = SensorStatus.ONLINE,
            templates = listOf(
                IpfixTemplateDto(
                    id = 1L,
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
                ),
            ),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorWithTemplatesDto::class.java)

        assertEquals(dto, result)
    }

}
