package me.alexand.traffic.analyzer.api.v1.mappers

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
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorStatus
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorWithTemplatesDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensorAction
import me.alexand.traffic.analyzer.common.context.sensorFilter
import me.alexand.traffic.analyzer.common.context.sensorHeartbeats
import me.alexand.traffic.analyzer.common.context.sensorId
import me.alexand.traffic.analyzer.common.context.sensorUpdate
import me.alexand.traffic.analyzer.common.context.sensors
import me.alexand.traffic.analyzer.common.models.sensors.Sensor
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import me.alexand.traffic.analyzer.common.models.sensors.SensorFilter
import me.alexand.traffic.analyzer.common.models.sensors.SensorHeartbeat
import me.alexand.traffic.analyzer.common.models.sensors.SensorUpdate
import java.time.ZoneOffset

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: SensorListRequestDto) {
    sensorAction = SensorAction.LIST
    sensorFilter = SensorFilter(includeArchived = request.includeArchived ?: false)
}

fun HandlerContext.fromTransport(request: SensorGetRequestDto) {
    sensorAction = SensorAction.GET
    sensorId = request.id
}

fun HandlerContext.fromTransport(request: SensorUpdateRequestDto) {
    sensorAction = SensorAction.UPDATE
    sensorId = request.id
    sensorUpdate = request.toInternal()
}

fun HandlerContext.fromTransport(request: SensorDeleteRequestDto) {
    sensorAction = SensorAction.DELETE
    sensorId = request.id
}

fun HandlerContext.fromTransport(request: SensorHeartbeatRequestDto) {
    sensorAction = SensorAction.HEARTBEAT
    sensorHeartbeats = request.sensors.map { it.toInternal() }
}

fun HandlerContext.toTransportSensorResponse(status: (Sensor) -> SensorStatus): SensorResponseDto {
    val action = sensorAction
        ?: throw UnknownActionException("Тип сценария сенсора не задан")

    return when (action) {
        SensorAction.LIST -> SensorListResponseDto(
            sensors = toTransportSensors(status),
            errors = toTransportErrors(),
        )

        SensorAction.GET -> SensorGetResponseDto(
            sensor = toTransportSensorWithTemplates(status),
            errors = toTransportErrors(),
        )

        SensorAction.UPDATE -> SensorUpdateResponseDto(
            sensor = toTransportSensor(status),
            errors = toTransportErrors(),
        )

        SensorAction.DELETE -> SensorDeleteResponseDto(
            errors = toTransportErrors(),
        )

        SensorAction.HEARTBEAT -> SensorHeartbeatResponseDto(
            errors = toTransportErrors(),
        )
    }
}

fun HandlerContext.toTransportSensor(status: (Sensor) -> SensorStatus): SensorDto? =
    sensor?.let { it.toTransport(status(it)) }

fun HandlerContext.toTransportSensors(status: (Sensor) -> SensorStatus): List<SensorDto>? =
    sensors?.map { it.toTransport(status(it)) }

internal fun HandlerContext.toTransportSensorWithTemplates(status: (Sensor) -> SensorStatus): SensorWithTemplatesDto? =
    sensor?.let { current ->
        SensorWithTemplatesDto(
            id = current.id,
            name = current.name,
            currentIp = current.currentIp,
            observationDomainId = current.observationDomainId,
            firstSeenAt = current.firstSeenAt.atOffset(ZoneOffset.UTC),
            lastSeenAt = current.lastSeenAt?.atOffset(ZoneOffset.UTC),
            packetsReceived = current.packetsReceived,
            isArchived = current.isArchived,
            status = status(current),
            templates = toTransportTemplates().orEmpty(),
        )
    }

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

internal fun SensorHeartbeatDto.toInternal(): SensorHeartbeat = SensorHeartbeat(
    exporterIp = exporterIp,
    observationDomainId = observationDomainId,
    packetsReceived = packetsReceived,
    lastSeenAt = lastSeenAt.toInstant()
)
