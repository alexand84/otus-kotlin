package me.alexand.traffic.analyzer.backend.stubs.report

import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import me.alexand.traffic.analyzer.backend.stubs.report.ReportStubs
import me.alexand.traffic.analyzer.common.context.reportQueryResult

/**
 * Заглушки цепочек обработчиков отчётов.
 *
 * @author Alexander Sidorov
 */
val reportQueryStubChain = handlerChain {
    step {
        reportQueryResult = ReportStubs.queryResult
    }
}
