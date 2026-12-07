package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.SensorDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorStatus
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateRequestDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensorHeartbeats
import me.alexand.traffic.analyzer.common.context.sensorId
import me.alexand.traffic.analyzer.common.context.sensorUpdate
import me.alexand.traffic.analyzer.common.context.sensors
import me.alexand.traffic.analyzer.common.models.Sensor
import me.alexand.traffic.analyzer.common.models.SensorHeartbeat
import me.alexand.traffic.analyzer.common.models.SensorUpdate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class SensorMapperTest {

    private val sensorId = UUID.fromString("00000000-0000-0000-0000-000000000001")

    private val sensor = Sensor(
        id = sensorId,
        name = "collector-1",
        currentIp = "192.168.1.45",
        observationDomainId = 42L,
        firstSeenAt = Instant.parse("2026-11-27T10:38:05Z"),
        lastSeenAt = Instant.parse("2026-11-27T11:00:00Z"),
        packetsReceived = 10L,
        isArchived = false,
    )

    @Test
    fun `maps update request and path id into context`() {
        val context = HandlerContext()

        context.fromTransport(sensorId, SensorUpdateRequestDto(name = "collector-2"))

        assertEquals(sensorId, context.sensorId)
        assertEquals("collector-2", requireNotNull(context.sensorUpdate).name)
    }

    @Test
    fun `maps sensor update back to transport`() {
        assertEquals(
            SensorUpdateRequestDto(name = "collector-2"),
            SensorUpdate(name = "collector-2").toTransport()
        )
    }

    @Test
    fun `maps single sensor with computed status to transport`() {
        val context = HandlerContext()
        context.sensor = sensor

        assertEquals(
            SensorDto(
                id = sensorId,
                name = "collector-1",
                currentIp = "192.168.1.45",
                observationDomainId = 42L,
                firstSeenAt = Instant.parse("2026-11-27T10:38:05Z").atOffset(ZoneOffset.UTC),
                lastSeenAt = Instant.parse("2026-11-27T11:00:00Z").atOffset(ZoneOffset.UTC),
                packetsReceived = 10L,
                isArchived = false,
                status = SensorStatus.ONLINE,
            ),
            context.toTransportSensor(SensorStatus.ONLINE)
        )
    }

    @Test
    fun `maps sensor list and computes status per sensor`() {
        val context = HandlerContext()
        context.sensors = listOf(
            sensor,
            sensor.copy(id = UUID.randomUUID(), name = "collector-2", lastSeenAt = null),
        )

        val result = context.toTransportSensors { current ->
            if (current.lastSeenAt == null) SensorStatus.OFFLINE else SensorStatus.ONLINE
        }

        assertEquals(listOf(SensorStatus.ONLINE, SensorStatus.OFFLINE), result.map { it.status })
        assertNull(result[1].lastSeenAt)
    }

    @Test
    fun `maps heartbeat request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            SensorHeartbeatRequestDto(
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
        )

        assertEquals(
            listOf(
                SensorHeartbeat(
                    exporterIp = "192.168.1.45",
                    observationDomainId = 42L,
                    packetsReceived = 10L,
                    lastSeenAt = Instant.parse("2026-11-27T10:38:05Z"),
                ),
                SensorHeartbeat(
                    exporterIp = "10.0.0.7",
                    observationDomainId = 7L,
                    packetsReceived = 3L,
                    lastSeenAt = Instant.parse("2026-11-27T10:39:00Z"),
                ),
            ),
            context.sensorHeartbeats
        )
    }

    @Test
    fun `fails when sensor is not formed`() {
        val context = HandlerContext()

        assertThrows(IllegalArgumentException::class.java) {
            context.toTransportSensor(SensorStatus.ONLINE)
        }
        assertThrows(IllegalArgumentException::class.java) {
            context.toTransportSensors { SensorStatus.ONLINE }
        }
    }
}
