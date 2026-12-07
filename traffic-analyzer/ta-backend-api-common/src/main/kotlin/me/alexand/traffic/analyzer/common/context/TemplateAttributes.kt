package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.IpfixTemplate
import me.alexand.traffic.analyzer.common.models.TemplateDefinition

/**
 * Атрибуты контекста для сценариев работы с шаблонами IPFIX.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.templateDefinition: TemplateDefinition? by OptionalAttribute()

var HandlerContext.template: IpfixTemplate? by OptionalAttribute()

var HandlerContext.templates: List<IpfixTemplate>? by OptionalAttribute()
