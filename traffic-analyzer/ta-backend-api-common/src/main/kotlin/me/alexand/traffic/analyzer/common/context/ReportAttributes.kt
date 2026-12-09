package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import me.alexand.traffic.analyzer.common.models.reports.ReportQuery
import me.alexand.traffic.analyzer.common.models.reports.ReportQueryResult

/**
 * Атрибуты контекста для сценария построения отчёта.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.reportAction: ReportAction? by OptionalAttribute()

var HandlerContext.reportQuery: ReportQuery? by OptionalAttribute()

var HandlerContext.reportQueryResult: ReportQueryResult? by OptionalAttribute()
