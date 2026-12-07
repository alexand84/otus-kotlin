package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.InfoElement
import me.alexand.traffic.analyzer.common.models.InfoElementCreate
import me.alexand.traffic.analyzer.common.models.InfoElementFilter
import me.alexand.traffic.analyzer.common.models.InfoElementUpdate

/**
 * Атрибуты контекста для сценариев работы с информационными элементами.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.infoElementId: Long by RequiredAttribute()

var HandlerContext.infoElementCreate: InfoElementCreate? by OptionalAttribute()

var HandlerContext.infoElementUpdate: InfoElementUpdate? by OptionalAttribute()

var HandlerContext.infoElement: InfoElement? by OptionalAttribute()

var HandlerContext.infoElementFilter: InfoElementFilter? by OptionalAttribute()

var HandlerContext.infoElements: List<InfoElement>? by OptionalAttribute()
