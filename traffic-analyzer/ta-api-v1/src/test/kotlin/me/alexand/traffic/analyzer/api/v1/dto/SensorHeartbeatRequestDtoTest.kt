package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.OffsetDateTime

class SensorHeartbeatRequestDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes heartbeat request`() {
        val dto = SensorHeartbeatRequestDto(
            sensors = listOf(
                SensorHeartbeatDto(
                    exporterIp = "192.168.1.45",
                    observationDomainId = 42L,
                    packetsReceived = 10L,
                    lastSeenAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
                ),
                SensorHeartbeatDto(
                    exporterIp = "10.0.0.7",
                    observationDomainId = 7L,
                    packetsReceived = 3L,
                    lastSeenAt = OffsetDateTime.parse("2026-11-27T10:39:00Z"),
                ),
            ),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, SensorHeartbeatRequestDto::class.java)

        assertEquals(dto, result)
    }
}
