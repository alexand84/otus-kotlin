package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementCreate
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementFilter
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementUpdate

/**
 * Атрибуты контекста для сценариев работы с информационными элементами.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.infoElementId: Long by RequiredAttribute()

var HandlerContext.infoElementAction: InfoElementAction? by OptionalAttribute()

var HandlerContext.infoElementCreate: InfoElementCreate? by OptionalAttribute()

var HandlerContext.infoElementUpdate: InfoElementUpdate? by OptionalAttribute()

var HandlerContext.infoElement: InfoElement? by OptionalAttribute()

var HandlerContext.infoElementFilter: InfoElementFilter? by OptionalAttribute()

var HandlerContext.infoElements: List<InfoElement>? by OptionalAttribute()
