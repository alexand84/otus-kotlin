package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import me.alexand.traffic.analyzer.api.v1.dto.ReportResponseDto
import me.alexand.traffic.analyzer.backend.stubs.report.ReportStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ReportV1RoutesTest {

    @Test
    fun `query returns report result`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/reports/query", ApiRequests.reportQuery)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedReportResponse(ReportAction.QUERY) {
                reportQueryResult = ReportStubs.queryResult
            },
            response.dto(ReportResponseDto::class.java),
        )
    }

    @Test
    fun `query returns errors`() = testApplication {
        val config = testConfig {
            copy(reports = reports.copy(query = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/reports/query", ApiRequests.reportQuery)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedReportResponse(ReportAction.QUERY) {
                errors += testError
            },
            response.dto(ReportResponseDto::class.java),
        )
    }

    @Test
    fun `returns bad request for invalid json`() = testApplication {
        application { installApi() }

        client.assertMalformedJson("/api/v1/reports/query")
    }
}
