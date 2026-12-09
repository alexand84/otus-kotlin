package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorGetRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorGetResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorStatus
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorWithTemplatesDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensorAction
import me.alexand.traffic.analyzer.common.context.sensorFilter
import me.alexand.traffic.analyzer.common.context.sensorHeartbeats
import me.alexand.traffic.analyzer.common.context.sensorId
import me.alexand.traffic.analyzer.common.context.sensorUpdate
import me.alexand.traffic.analyzer.common.context.sensors
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.models.AppError
import me.alexand.traffic.analyzer.common.models.sensors.Sensor
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import me.alexand.traffic.analyzer.common.models.sensors.SensorFilter
import me.alexand.traffic.analyzer.common.models.sensors.SensorHeartbeat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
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

    private val sensorDto = SensorDto(
        id = sensorId,
        name = "collector-1",
        currentIp = "192.168.1.45",
        observationDomainId = 42L,
        firstSeenAt = Instant.parse("2026-11-27T10:38:05Z").atOffset(ZoneOffset.UTC),
        lastSeenAt = Instant.parse("2026-11-27T11:00:00Z").atOffset(ZoneOffset.UTC),
        packetsReceived = 10L,
        isArchived = false,
        status = SensorStatus.ONLINE,
    )

    private val online = { _: Sensor -> SensorStatus.ONLINE }

    @Test
    fun `maps list request into context`() {
        val context = HandlerContext()

        context.fromTransport(SensorListRequestDto(action = "LIST", includeArchived = true))

        assertEquals(SensorAction.LIST, context.sensorAction)
        assertEquals(SensorFilter(includeArchived = true), context.sensorFilter)
    }

    @Test
    fun `maps get request into context`() {
        val context = HandlerContext()

        context.fromTransport(SensorGetRequestDto(action = "GET", id = sensorId))

        assertEquals(SensorAction.GET, context.sensorAction)
        assertEquals(sensorId, context.sensorId)
    }

    @Test
    fun `maps update request into context`() {
        val context = HandlerContext()

        context.fromTransport(SensorUpdateRequestDto(action = "UPDATE", id = sensorId, name = "collector-2"))

        assertEquals(SensorAction.UPDATE, context.sensorAction)
        assertEquals(sensorId, context.sensorId)
        assertEquals("collector-2", requireNotNull(context.sensorUpdate).name)
    }

    @Test
    fun `maps delete request into context`() {
        val context = HandlerContext()

        context.fromTransport(SensorDeleteRequestDto(action = "DELETE", id = sensorId))

        assertEquals(SensorAction.DELETE, context.sensorAction)
        assertEquals(sensorId, context.sensorId)
    }

    @Test
    fun `maps heartbeat request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            SensorHeartbeatRequestDto(
                action = "HEARTBEAT",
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

        assertEquals(SensorAction.HEARTBEAT, context.sensorAction)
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
    fun `maps single sensor with computed status to transport`() {
        val context = HandlerContext()
        context.sensor = sensor

        assertEquals(sensorDto, context.toTransportSensor(online))
    }

    @Test
    fun `maps sensor list and computes status per sensor`() {
        val context = HandlerContext()
        context.sensors = listOf(
            sensor,
            sensor.copy(id = UUID.randomUUID(), name = "collector-2", lastSeenAt = null),
        )

        val result = requireNotNull(context.toTransportSensors { current ->
            if (current.lastSeenAt == null) SensorStatus.OFFLINE else SensorStatus.ONLINE
        })

        assertEquals(listOf(SensorStatus.ONLINE, SensorStatus.OFFLINE), result.map { it.status })
        assertNull(result[1].lastSeenAt)
    }

    @Test
    fun `maps list response by action`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.LIST
        context.sensors = listOf(sensor)

        assertEquals(
            SensorListResponseDto(sensors = listOf(sensorDto), errors = emptyList()),
            context.toTransportSensorResponse(online)
        )
    }

    @Test
    fun `maps get response with templates by action`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.GET
        context.sensor = sensor
        context.templates = emptyList()

        assertEquals(
            SensorGetResponseDto(
                sensor = SensorWithTemplatesDto(
                    id = sensorDto.id,
                    name = sensorDto.name,
                    currentIp = sensorDto.currentIp,
                    observationDomainId = sensorDto.observationDomainId,
                    firstSeenAt = sensorDto.firstSeenAt,
                    lastSeenAt = sensorDto.lastSeenAt,
                    packetsReceived = sensorDto.packetsReceived,
                    isArchived = sensorDto.isArchived,
                    status = sensorDto.status,
                    templates = emptyList(),
                ),
                errors = emptyList(),
            ),
            context.toTransportSensorResponse(online)
        )
    }

    @Test
    fun `maps update response by action`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.UPDATE
        context.sensor = sensor

        assertEquals(
            SensorUpdateResponseDto(sensor = sensorDto, errors = emptyList()),
            context.toTransportSensorResponse(online)
        )
    }

    @Test
    fun `maps delete response by action`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.DELETE

        val result = context.toTransportSensorResponse(online)

        assertTrue(result is SensorDeleteResponseDto)
        assertEquals(emptyList<ErrorResponseDto>(), result.errors)
    }

    @Test
    fun `maps heartbeat response by action`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.HEARTBEAT

        val result = context.toTransportSensorResponse(online)

        assertTrue(result is SensorHeartbeatResponseDto)
        assertEquals(emptyList<ErrorResponseDto>(), result.errors)
    }

    @Test
    fun `maps list response with errors and without sensors`() {
        val context = HandlerContext()
        context.sensorAction = SensorAction.LIST
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            SensorListResponseDto(
                sensors = null,
                errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка")),
            ),
            context.toTransportSensorResponse(online)
        )
    }

    @Test
    fun `fails to map missing action`() {
        val context = HandlerContext()

        val exception = assertThrows(UnknownActionException::class.java) {
            context.toTransportSensorResponse(online)
        }
        assertEquals("Тип сценария сенсора не задан", exception.message)
    }

    @Test
    fun `returns null when sensor is not formed`() {
        val context = HandlerContext()

        assertNull(context.toTransportSensor(online))
        assertNull(context.toTransportSensors(online))
    }
}
