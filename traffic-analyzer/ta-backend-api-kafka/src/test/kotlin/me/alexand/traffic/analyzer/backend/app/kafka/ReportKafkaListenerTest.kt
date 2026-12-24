package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.api.v1.dto.ReportResponseDto
import me.alexand.traffic.analyzer.backend.stubs.report.ReportStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ReportKafkaListenerTest : AbstractKafkaIntegrationTest() {

    @Test
    fun `query returns report result`() {
        assertEquals(
            expectedReportResponse(ReportAction.QUERY) {
                reportQueryResult = ReportStubs.queryResult
            },
            sendAndReceive(
                KafkaTopics.REPORTS_REQUEST,
                KafkaTopics.REPORTS_RESPONSE,
                KafkaRequests.reportQuery,
                ReportResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `query returns errors`() {
        configureChains {
            copy(reports = reports.copy(query = errorChain()))
        }

        assertEquals(
            expectedReportResponse(ReportAction.QUERY) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.REPORTS_REQUEST,
                KafkaTopics.REPORTS_RESPONSE,
                KafkaRequests.reportQuery,
                ReportResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `skips invalid json`() {
        assertMalformedJsonSkipped(
            KafkaTopics.REPORTS_REQUEST,
            KafkaTopics.REPORTS_RESPONSE,
            KafkaRequests.reportQuery,
            ReportResponseDto::class.java,
            expectedReportResponse(ReportAction.QUERY) {
                reportQueryResult = ReportStubs.queryResult
            },
        )
    }
}
