package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementResponseDto
import me.alexand.traffic.analyzer.backend.stubs.infoelement.InfoElementStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InfoElementV1RoutesTest {

    @Test
    fun `list returns info elements`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/elements/list", ApiRequests.infoElementList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.LIST) {
                infoElements = InfoElementStubs.elements
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `list returns errors`() = testApplication {
        val config = testConfig {
            copy(infoElements = infoElements.copy(list = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/elements/list", ApiRequests.infoElementList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.LIST) {
                errors += testError
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `create returns created info element`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/elements/create", ApiRequests.infoElementCreate)

        assertEquals(HttpStatusCode.OK, response.status)
        val expectedCreated = InfoElement(
            id = InfoElementStubs.CREATED_ID,
            enterpriseId = ApiRequests.infoElementCreateEnterpriseId,
            elementId = ApiRequests.infoElementCreateElementId,
            fieldName = ApiRequests.infoElementCreateFieldName,
            displayName = ApiRequests.infoElementCreateDisplayName,
            dataType = ApiRequests.infoElementCreateDataType,
            role = ApiRequests.infoElementCreateRole,
            isSystem = false,
        )
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.CREATE) {
                infoElement = expectedCreated
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `create returns errors`() = testApplication {
        val config = testConfig {
            copy(infoElements = infoElements.copy(create = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/elements/create", ApiRequests.infoElementCreate)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.CREATE) {
                errors += testError
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `update returns updated info element`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/elements/update", ApiRequests.infoElementUpdate)

        assertEquals(HttpStatusCode.OK, response.status)
        val expectedUpdated = InfoElementStubs.ciscoAppName.copy(
            id = ApiRequests.infoElementId,
            displayName = ApiRequests.infoElementUpdateDisplayName,
            dataType = ApiRequests.infoElementUpdateDataType,
            role = ApiRequests.infoElementUpdateRole,
        )
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.UPDATE) {
                infoElement = expectedUpdated
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `update returns errors`() = testApplication {
        val config = testConfig {
            copy(infoElements = infoElements.copy(update = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/elements/update", ApiRequests.infoElementUpdate)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.UPDATE) {
                errors += testError
            },
            response.dto(InfoElementResponseDto::class.java),
        )
    }

    @Test
    fun `delete returns success`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/elements/delete", ApiRequests.infoElementDelete)

        assertEquals(HttpStatusCode.OK, response.status)
        val delete = response.dto(InfoElementResponseDto::class.java)
        assertTrue(delete is InfoElementDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(emptyList<ErrorResponseDto>(), delete.errors)
    }

    @Test
    fun `delete returns errors`() = testApplication {
        val config = testConfig {
            copy(infoElements = infoElements.copy(delete = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/elements/delete", ApiRequests.infoElementDelete)

        assertEquals(HttpStatusCode.OK, response.status)
        val delete = response.dto(InfoElementResponseDto::class.java)
        assertTrue(delete is InfoElementDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(listOf(testErrorResponse), delete.errors)
    }

    @Test
    fun `returns bad request for invalid json`() = testApplication {
        application { installApi() }

        client.assertMalformedJson("/api/v1/elements/list")
    }
}
