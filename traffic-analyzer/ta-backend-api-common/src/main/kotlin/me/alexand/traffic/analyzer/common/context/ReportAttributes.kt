package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.ReportQuery
import me.alexand.traffic.analyzer.common.models.ReportQueryResult

/**
 * Атрибуты контекста для сценария построения отчёта.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.reportQuery: ReportQuery? by OptionalAttribute()

var HandlerContext.reportQueryResult: ReportQueryResult? by OptionalAttribute()
