package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.*
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.*
import me.alexand.traffic.analyzer.common.models.templates.*
import java.time.ZoneOffset

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: TemplateRequestDto) {
    when (request) {
        is TemplateListRequestDto -> fromTransport(request)
        is TemplateSaveRequestDto -> fromTransport(request)
    }
}

fun HandlerContext.fromTransport(request: TemplateListRequestDto) {
    templateAction = TemplateAction.LIST
}

fun HandlerContext.fromTransport(request: TemplateSaveRequestDto) {
    templateAction = TemplateAction.SAVE
    templateCreate = request.toInternal()
}

fun HandlerContext.toTransportTemplateResponse(): TemplateResponseDto {
    val action = templateAction
        ?: throw UnknownActionException("Тип сценария шаблона не задан")

    return when (action) {
        TemplateAction.LIST -> TemplateListResponseDto(
            templates = toTransportTemplates(),
            errors = toTransportErrors(),
        )

        TemplateAction.SAVE -> TemplateSaveResponseDto(
            template = toTransportTemplate(),
            errors = toTransportErrors(),
        )
    }
}

fun HandlerContext.toTransportTemplate() = template?.toTransport()

fun HandlerContext.toTransportTemplates() = templates?.map { it.toTransport() }

internal fun Template.toTransport() = TemplateDto(
    id = requireNotNull(id) { "Шаблон должен быть сохранён" },
    sensorId = sensorId,
    observationDomainId = observationDomainId,
    templateId = templateId,
    exportedAt = exportedAt.atOffset(ZoneOffset.UTC),
    fields = fields.map { it.toTransport() }
)

internal fun TemplateField.toTransport() = TemplateFieldDto(
    id = requireNotNull(id) { "Поле шаблона должно быть сохранено" },
    templateId = templateId,
    position = position,
    enterpriseId = enterpriseId,
    elementId = elementId,
    informationElement = informationElement?.toTransport()
)

internal fun TemplateSaveRequestDto.toInternal() = TemplateCreate(
    exporterIp = exporterIp,
    observationDomainId = observationDomainId,
    templateId = templateId,
    exportedAt = exportedAt.toInstant(),
    fields = fields.map { it.toInternal() }
)

internal fun TemplateFieldDefinitionDto.toInternal() = TemplateFieldDefinition(
    position = position,
    enterpriseId = enterpriseId,
    elementId = elementId
)
