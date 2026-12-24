package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.*
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.*
import me.alexand.traffic.analyzer.common.models.infoelements.*

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: InfoElementRequestDto) {
    when (request) {
        is InfoElementListRequestDto -> fromTransport(request)
        is InfoElementCreateRequestDto -> fromTransport(request)
        is InfoElementUpdateRequestDto -> fromTransport(request)
        is InfoElementDeleteRequestDto -> fromTransport(request)
    }
}

fun HandlerContext.fromTransport(request: InfoElementListRequestDto) {
    infoElementAction = InfoElementAction.LIST
    infoElementFilter = request.toInternal()
}

fun HandlerContext.fromTransport(request: InfoElementCreateRequestDto) {
    infoElementAction = InfoElementAction.CREATE
    infoElementCreate = request.toInternal()
}

fun HandlerContext.fromTransport(request: InfoElementUpdateRequestDto) {
    infoElementAction = InfoElementAction.UPDATE
    infoElementId = request.id
    infoElementUpdate = request.toInternal()
}

fun HandlerContext.fromTransport(request: InfoElementDeleteRequestDto) {
    infoElementAction = InfoElementAction.DELETE
    infoElementId = request.id
}

fun HandlerContext.toInfoElementResponseDto(): InfoElementResponseDto {
    val useCase = infoElementAction
        ?: throw UnknownActionException("Тип сценария информационного элемента не задан")

    return when (useCase) {
        InfoElementAction.LIST -> InfoElementListResponseDto(
            elements = toTransportInfoElements(),
            errors = toTransportErrors(),
        )

        InfoElementAction.CREATE -> InfoElementCreateResponseDto(
            element = toTransportInfoElement(),
            errors = toTransportErrors(),
        )

        InfoElementAction.UPDATE -> InfoElementUpdateResponseDto(
            element = toTransportInfoElement(),
            errors = toTransportErrors(),
        )

        InfoElementAction.DELETE -> InfoElementDeleteResponseDto(
            errors = toTransportErrors(),
        )
    }
}

fun HandlerContext.toTransportInfoElement() = infoElement?.toTransport()

fun HandlerContext.toTransportInfoElements() = infoElements?.map { it.toTransport() }

internal fun InfoElement.toTransport() = InfoElementDto(
    id = requireNotNull(id) { "Информационный элемент должен быть сохранён" },
    enterpriseId = enterpriseId,
    elementId = elementId,
    fieldName = fieldName,
    displayName = displayName,
    dataType = dataType.toTransport(),
    role = role.toTransport(),
    isSystem = isSystem
)

internal fun InfoElementListRequestDto.toInternal() = InfoElementFilter(
    search = search,
    role = role?.toDomain()
)

internal fun InfoElementCreateRequestDto.toInternal() = InfoElementCreate(
    enterpriseId = enterpriseId,
    elementId = elementId,
    fieldName = fieldName,
    displayName = displayName,
    dataType = dataType.toDomain(),
    role = role.toDomain()
)

internal fun InfoElementUpdateRequestDto.toInternal() = InfoElementUpdate(
    displayName = displayName,
    dataType = dataType?.toDomain(),
    role = role?.toDomain()
)
