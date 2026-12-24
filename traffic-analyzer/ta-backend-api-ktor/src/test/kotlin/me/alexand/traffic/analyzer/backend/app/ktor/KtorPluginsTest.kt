package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KtorPluginsTest {

    @Test
    fun `ignores unknown request fields`() = testApplication {
        application { installApi() }

        val response = client.postJson(
            "/api/v1/sensors/list",
            """{"action":"LIST","unknownField":true}"""
        )

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorListResponse(),
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `rejects requests whose action does not match route`() = testApplication {
        application { installApi() }

        val cases = listOf(
            "/api/v1/elements/list" to ApiRequests.infoElementDelete,
            "/api/v1/elements/create" to ApiRequests.infoElementList,
            "/api/v1/elements/update" to ApiRequests.infoElementDelete,
            "/api/v1/elements/delete" to ApiRequests.infoElementList,
            "/api/v1/sensors/list" to ApiRequests.sensorGet,
            "/api/v1/sensors/get" to ApiRequests.sensorList,
            "/api/v1/sensors/update" to ApiRequests.sensorDelete,
            "/api/v1/sensors/delete" to ApiRequests.sensorList,
            "/api/v1/sensors/heartbeat" to ApiRequests.sensorList,
            "/api/v1/templates/list" to ApiRequests.templateSave,
            "/api/v1/templates/save" to ApiRequests.templateList,
            "/api/v1/reports/query" to ApiRequests.infoElementList,
        )

        cases.forEach { (path, body) ->
            val response = client.postJson(path, body)
            assertEquals(HttpStatusCode.BadRequest, response.status, path)
            val error = response.dto(ErrorResponseDto::class.java)
            assertEquals("BAD_REQUEST", error.code, path)
            assertEquals("Bad request", error.message, path)
            assertTrue((error.details?.get("reason") as? String).orEmpty().isNotBlank(), path)
        }
    }

    @Test
    fun `returns internal error when handler fails`() = testApplication {
        val config = testConfig {
            copy(
                sensors = sensors.copy(
                    list = handlerChain {
                        step {
                            error("boom")
                        }
                    }
                )
            )
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/list", ApiRequests.sensorList)

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertEquals(
            ErrorResponseDto(
                code = "INTERNAL",
                message = "Internal server error",
            ),
            response.dto(ErrorResponseDto::class.java),
        )
    }

    @Test
    fun `starts application from yaml configuration`() = testApplication {
        configure("application.yaml")

        val response = client.postJson("/api/v1/sensors/list", ApiRequests.sensorList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorListResponse(),
            response.dto(SensorResponseDto::class.java),
        )
    }
}
