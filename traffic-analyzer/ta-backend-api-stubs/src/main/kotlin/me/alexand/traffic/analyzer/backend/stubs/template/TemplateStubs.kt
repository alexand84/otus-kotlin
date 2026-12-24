package me.alexand.traffic.analyzer.backend.stubs.template

import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateField
import java.time.Instant
import java.util.UUID

/**
 * Заглушечные модели справочника шаблонов.
 *
 * @author Alexander Sidorov
 */
object TemplateStubs {

    const val SAVED_ID = 256L

    val sensorId: UUID = UUID.fromString("11111111-1111-1111-1111-111111111111")

    val template = Template(
        id = SAVED_ID,
        sensorId = sensorId,
        observationDomainId = 1001,
        templateId = 256,
        exportedAt = Instant.parse("2026-01-01T11:00:00Z"),
        fields = listOf(
            TemplateField(
                id = 1,
                enterpriseId = 0,
                templateId = SAVED_ID,
                position = 0,
                elementId = 8
            ),
            TemplateField(
                id = 2,
                enterpriseId = 0,
                templateId = SAVED_ID,
                position = 1,
                elementId = 12
            ),
            TemplateField(
                id = 3,
                enterpriseId = 0,
                templateId = SAVED_ID,
                position = 2,
                elementId = 1
            )
        )
    )

    val templates: List<Template> = listOf(template)
}
