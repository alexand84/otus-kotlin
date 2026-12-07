package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.IpfixTemplateDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateDefinitionDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDefinitionDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templateDefinition
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.models.IpfixTemplate
import me.alexand.traffic.analyzer.common.models.IpfixTemplateField
import me.alexand.traffic.analyzer.common.models.TemplateDefinition
import me.alexand.traffic.analyzer.common.models.TemplateFieldDefinition
import java.time.ZoneOffset

/**
 * @author Alexander Sidorov
 */
fun HandlerContext.fromTransport(request: TemplateDefinitionDto) {
    templateDefinition = request.toInternal()
}

fun HandlerContext.toTransportTemplate(): IpfixTemplateDto =
    requireNotNull(template) { "Шаблон не сформирован" }.toTransport()

fun HandlerContext.toTransportTemplates(): List<IpfixTemplateDto> =
    requireNotNull(templates) { "Список шаблонов не сформирован" }.map { it.toTransport() }

internal fun IpfixTemplateDto.toInternal(): IpfixTemplate = IpfixTemplate(
    id = id,
    sensorId = sensorId,
    observationDomainId = observationDomainId,
    templateId = templateId,
    exportedAt = exportedAt.toInstant(),
    fields = fields.map { it.toInternal() }
)

internal fun IpfixTemplate.toTransport(): IpfixTemplateDto = IpfixTemplateDto(
    id = requireNotNull(id) { "Шаблон должен быть сохранён" },
    sensorId = sensorId,
    observationDomainId = observationDomainId,
    templateId = templateId,
    exportedAt = exportedAt.atOffset(ZoneOffset.UTC),
    fields = fields.map { it.toTransport() }
)

internal fun TemplateFieldDto.toInternal(): IpfixTemplateField = IpfixTemplateField(
    id = id,
    enterpriseId = enterpriseId,
    templateId = templateId,
    position = position,
    elementId = elementId,
    informationElement = informationElement?.toInternal()
)

internal fun IpfixTemplateField.toTransport(): TemplateFieldDto = TemplateFieldDto(
    id = requireNotNull(id) { "Поле шаблона должно быть сохранено" },
    templateId = templateId,
    position = position,
    enterpriseId = enterpriseId,
    elementId = elementId,
    informationElement = informationElement?.toTransport()
)

internal fun TemplateDefinitionDto.toInternal(): TemplateDefinition = TemplateDefinition(
    exporterIp = exporterIp,
    observationDomainId = observationDomainId,
    templateId = templateId,
    exportedAt = exportedAt.toInstant(),
    fields = fields.map { it.toInternal() }
)

internal fun TemplateFieldDefinitionDto.toInternal(): TemplateFieldDefinition = TemplateFieldDefinition(
    position = position,
    enterpriseId = enterpriseId,
    elementId = elementId
)
