package me.alexand.traffic.analyzer.backend.stubs.template

import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templateCreate
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateField

/**
 * Заглушки цепочек обработчиков справочника шаблонов.
 *
 * @author Alexander Sidorov
 */
val templateListStubChain = handlerChain {
    step {
        templates = TemplateStubs.templates
    }
}

val templateSaveStubChain = handlerChain {
    step {
        val create = requireNotNull(templateCreate) {
            "Не заданы данные для сохранения шаблона"
        }
        template = Template(
            id = TemplateStubs.SAVED_ID,
            sensorId = TemplateStubs.sensorId,
            observationDomainId = create.observationDomainId,
            templateId = create.templateId,
            exportedAt = create.exportedAt,
            fields = create.fields.mapIndexed { index, field ->
                TemplateField(
                    id = index.toLong() + 1,
                    enterpriseId = field.enterpriseId,
                    templateId = TemplateStubs.SAVED_ID,
                    position = field.position,
                    elementId = field.elementId
                )
            }
        )
    }
}
