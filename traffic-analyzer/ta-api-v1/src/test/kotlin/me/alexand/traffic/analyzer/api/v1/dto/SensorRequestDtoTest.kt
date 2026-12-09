package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime
import java.util.UUID

class SensorRequestDtoTest : AbstractDtoTest() {

    private val sensorId = UUID.fromString("00000000-0000-0000-0000-000000000001")

    @Test
    fun `serializes and deserializes list request`() {
        val dto = SensorListRequestDto(
            action = "LIST",
            includeArchived = true,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes get request`() {
        val dto = SensorGetRequestDto(
            action = "GET",
            id = sensorId,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes update request`() {
        val dto = SensorUpdateRequestDto(
            action = "UPDATE",
            id = sensorId,
            name = "collector-2",
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes delete request`() {
        val dto = SensorDeleteRequestDto(
            action = "DELETE",
            id = sensorId,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes heartbeat request`() {
        val dto = SensorHeartbeatRequestDto(
            action = "HEARTBEAT",
            sensors = listOf(
                SensorHeartbeatDto(
                    exporterIp = "192.168.1.45",
                    observationDomainId = 42L,
                    packetsReceived = 10L,
                    lastSeenAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
                ),
            ),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorRequestDto::class.java)

        assertEquals(dto, result)
    }
}
