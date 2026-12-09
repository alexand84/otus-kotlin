package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.UUID

class SensorResponseDtoTest : AbstractDtoTest() {

    private val sensorId = UUID.fromString("00000000-0000-0000-0000-000000000001")

    private val sensor = SensorDto(
        id = sensorId,
        name = "collector-1",
        currentIp = "192.168.1.45",
        observationDomainId = 42L,
        firstSeenAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
        lastSeenAt = OffsetDateTime.parse("2026-11-27T11:00:00Z"),
        packetsReceived = 10L,
        isArchived = false,
        status = SensorStatus.ONLINE,
    )

    private val sensorWithTemplates = SensorWithTemplatesDto(
        id = sensor.id,
        name = sensor.name,
        currentIp = sensor.currentIp,
        observationDomainId = sensor.observationDomainId,
        firstSeenAt = sensor.firstSeenAt,
        lastSeenAt = sensor.lastSeenAt,
        packetsReceived = sensor.packetsReceived,
        isArchived = sensor.isArchived,
        status = sensor.status,
        templates = emptyList(),
    )

    @Test
    fun `serializes and deserializes list response`() {
        val dto = SensorListResponseDto(
            sensors = listOf(sensor),
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"LIST\""))
        assertEquals(dto.copy(action = "LIST"), result)
    }

    @Test
    fun `serializes and deserializes get response`() {
        val dto = SensorGetResponseDto(
            sensor = sensorWithTemplates,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"GET\""))
        assertEquals(dto.copy(action = "GET"), result)
    }

    @Test
    fun `serializes and deserializes update response`() {
        val dto = SensorUpdateResponseDto(
            sensor = sensor,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"UPDATE\""))
        assertEquals(dto.copy(action = "UPDATE"), result)
    }

    @Test
    fun `serializes and deserializes delete response`() {
        val dto = SensorDeleteResponseDto(
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"DELETE\""))
        assertTrue(result is SensorDeleteResponseDto)
        assertEquals("DELETE", result.action)
        assertEquals(dto.errors, result.errors)
    }

    @Test
    fun `serializes and deserializes heartbeat response`() {
        val dto = SensorHeartbeatResponseDto(
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"HEARTBEAT\""))
        assertTrue(result is SensorHeartbeatResponseDto)
        assertEquals("HEARTBEAT", result.action)
        assertEquals(dto.errors, result.errors)
    }
}
