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
import java.time.ZoneOffset
import java.util.UUID

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(id: UUID, request: SensorUpdateRequestDto) {
    sensorId = id
    sensorUpdate = request.toInternal()
}

fun HandlerContext.fromTransport(request: SensorHeartbeatRequestDto) {
    sensorHeartbeats = request.sensors.map { it.toInternal() }
}

fun HandlerContext.toTransportSensor(status: SensorStatus): SensorDto =
    requireNotNull(sensor) { "Сенсор не сформирован" }.toTransport(status)

fun HandlerContext.toTransportSensors(status: (Sensor) -> SensorStatus): List<SensorDto> =
    requireNotNull(sensors) { "Список сенсоров не сформирован" }
        .map { it.toTransport(status(it)) }

internal fun SensorDto.toInternal(): Sensor = Sensor(
    id = id,
    name = name,
    currentIp = currentIp,
    observationDomainId = observationDomainId,
    firstSeenAt = firstSeenAt.toInstant(),
    lastSeenAt = lastSeenAt?.toInstant(),
    packetsReceived = packetsReceived,
    isArchived = isArchived
)

internal fun Sensor.toTransport(status: SensorStatus): SensorDto = SensorDto(
    id = id,
    name = name,
    currentIp = currentIp,
    observationDomainId = observationDomainId,
    firstSeenAt = firstSeenAt.atOffset(ZoneOffset.UTC),
    lastSeenAt = lastSeenAt?.atOffset(ZoneOffset.UTC),
    packetsReceived = packetsReceived,
    isArchived = isArchived,
    status = status
)

internal fun SensorUpdateRequestDto.toInternal(): SensorUpdate = SensorUpdate(name = name)

internal fun SensorUpdate.toTransport(): SensorUpdateRequestDto = SensorUpdateRequestDto(name = name)

internal fun SensorHeartbeatDto.toInternal(): SensorHeartbeat = SensorHeartbeat(
    exporterIp = exporterIp,
    observationDomainId = observationDomainId,
    packetsReceived = packetsReceived,
    lastSeenAt = lastSeenAt.toInstant()
)
