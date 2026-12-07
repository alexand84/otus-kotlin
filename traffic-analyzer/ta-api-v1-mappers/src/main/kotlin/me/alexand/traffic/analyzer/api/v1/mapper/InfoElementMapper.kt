package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.InformationElementCreateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementDto
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementUpdateRequestDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElementCreate
import me.alexand.traffic.analyzer.common.context.infoElementId
import me.alexand.traffic.analyzer.common.context.infoElementUpdate
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.models.InfoElement
import me.alexand.traffic.analyzer.common.models.InfoElementCreate
import me.alexand.traffic.analyzer.common.models.InfoElementUpdate

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: InformationElementCreateRequestDto) {
    infoElementCreate = request.toInternal()
}

fun HandlerContext.fromTransport(id: Long, request: InformationElementUpdateRequestDto) {
    infoElementId = id
    infoElementUpdate = request.toInternal()
}

fun HandlerContext.toTransportInfoElement(): InformationElementDto =
    requireNotNull(infoElement) { "Информационный элемент не сформирован" }.toTransport()

fun HandlerContext.toTransportInfoElements(): List<InformationElementDto> =
    requireNotNull(infoElements) { "Список информационных элементов не сформирован" }
        .map { it.toTransport() }

internal fun InformationElementDto.toInternal(): InfoElement = InfoElement(
    id = id,
    enterpriseId = enterpriseId,
    elementId = elementId,
    fieldName = fieldName,
    displayName = displayName,
    dataType = dataType.toDomain(),
    role = role.toDomain(),
    isSystem = isSystem
)

internal fun InfoElement.toTransport(): InformationElementDto = InformationElementDto(
    id = requireNotNull(id) { "Информационный элемент должен быть сохранён" },
    enterpriseId = enterpriseId,
    elementId = elementId,
    fieldName = fieldName,
    displayName = displayName,
    dataType = dataType.toTransport(),
    role = role.toTransport(),
    isSystem = isSystem
)

internal fun InformationElementCreateRequestDto.toInternal(): InfoElementCreate = InfoElementCreate(
    enterpriseId = enterpriseId,
    elementId = elementId,
    fieldName = fieldName,
    displayName = displayName,
    dataType = dataType.toDomain(),
    role = role.toDomain()
)

internal fun InformationElementUpdateRequestDto.toInternal(): InfoElementUpdate = InfoElementUpdate(
    displayName = displayName,
    dataType = dataType?.toDomain(),
    role = role?.toDomain()
)
