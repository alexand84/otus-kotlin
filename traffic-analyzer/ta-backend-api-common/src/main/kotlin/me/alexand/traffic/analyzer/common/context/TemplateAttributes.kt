package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import me.alexand.traffic.analyzer.common.models.templates.TemplateCreate

/**
 * Атрибуты контекста для сценариев работы с шаблонами IPFIX.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.templateAction: TemplateAction? by OptionalAttribute()

var HandlerContext.templateCreate: TemplateCreate? by OptionalAttribute()

var HandlerContext.template: Template? by OptionalAttribute()

var HandlerContext.templates: List<Template>? by OptionalAttribute()
