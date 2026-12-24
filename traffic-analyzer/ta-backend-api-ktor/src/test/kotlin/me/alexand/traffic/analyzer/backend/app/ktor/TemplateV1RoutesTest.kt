package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import me.alexand.traffic.analyzer.api.v1.dto.TemplateResponseDto
import me.alexand.traffic.analyzer.backend.stubs.template.TemplateStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import me.alexand.traffic.analyzer.common.models.templates.TemplateField
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Instant

class TemplateV1RoutesTest {

    @Test
    fun `list returns templates`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/templates/list", ApiRequests.templateList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedTemplateResponse(TemplateAction.LIST) {
                templates = TemplateStubs.templates
            },
            response.dto(TemplateResponseDto::class.java),
        )
    }

    @Test
    fun `list returns errors`() = testApplication {
        val config = testConfig {
            copy(templates = templates.copy(list = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/templates/list", ApiRequests.templateList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedTemplateResponse(TemplateAction.LIST) {
                errors += testError
            },
            response.dto(TemplateResponseDto::class.java),
        )
    }

    @Test
    fun `save returns saved template`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/templates/save", ApiRequests.templateSave)

        assertEquals(HttpStatusCode.OK, response.status)
        val expectedSavedTemplate = Template(
            id = TemplateStubs.SAVED_ID,
            sensorId = TemplateStubs.sensorId,
            observationDomainId = ApiRequests.templateSaveObservationDomainId,
            templateId = ApiRequests.templateSaveTemplateId,
            exportedAt = Instant.parse(ApiRequests.templateSaveExportedAt),
            fields = listOf(
                TemplateField(
                    id = 1L,
                    enterpriseId = ApiRequests.templateSaveFieldEnterpriseId,
                    templateId = TemplateStubs.SAVED_ID,
                    position = ApiRequests.templateSaveField0Position,
                    elementId = ApiRequests.templateSaveField0ElementId,
                ),
                TemplateField(
                    id = 2L,
                    enterpriseId = ApiRequests.templateSaveFieldEnterpriseId,
                    templateId = TemplateStubs.SAVED_ID,
                    position = ApiRequests.templateSaveField1Position,
                    elementId = ApiRequests.templateSaveField1ElementId,
                ),
            ),
        )
        assertEquals(
            expectedTemplateResponse(TemplateAction.SAVE) {
                template = expectedSavedTemplate
            },
            response.dto(TemplateResponseDto::class.java),
        )
    }

    @Test
    fun `save returns errors`() = testApplication {
        val config = testConfig {
            copy(templates = templates.copy(save = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/templates/save", ApiRequests.templateSave)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedTemplateResponse(TemplateAction.SAVE) {
                errors += testError
            },
            response.dto(TemplateResponseDto::class.java),
        )
    }

    @Test
    fun `returns bad request for invalid json`() = testApplication {
        application { installApi() }

        client.assertMalformedJson("/api/v1/templates/list")
    }
}
