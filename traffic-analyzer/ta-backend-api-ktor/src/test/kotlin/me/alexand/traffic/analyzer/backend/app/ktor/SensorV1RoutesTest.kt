package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.backend.stubs.sensor.SensorStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SensorV1RoutesTest {

    @Test
    fun `list returns sensors`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/sensors/list", ApiRequests.sensorList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorListResponse(),
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `list returns errors`() = testApplication {
        val config = testConfig {
            copy(sensors = sensors.copy(list = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/list", ApiRequests.sensorList)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorResponse(SensorAction.LIST) {
                errors += testError
            },
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `get returns sensor with templates`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/sensors/get", ApiRequests.sensorGet)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorResponse(SensorAction.GET) {
                sensor = SensorStubs.coreSensor.copy(id = ApiRequests.sensorId)
            },
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `get returns errors`() = testApplication {
        val config = testConfig {
            copy(sensors = sensors.copy(get = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/get", ApiRequests.sensorGet)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorResponse(SensorAction.GET) {
                errors += testError
            },
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `update returns updated sensor`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/sensors/update", ApiRequests.sensorUpdate)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorResponse(SensorAction.UPDATE) {
                sensor = SensorStubs.coreSensor.copy(
                    id = ApiRequests.sensorId,
                    name = ApiRequests.sensorUpdateName,
                )
            },
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `update returns errors`() = testApplication {
        val config = testConfig {
            copy(sensors = sensors.copy(update = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/update", ApiRequests.sensorUpdate)

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(
            expectedSensorResponse(SensorAction.UPDATE) {
                errors += testError
            },
            response.dto(SensorResponseDto::class.java),
        )
    }

    @Test
    fun `delete returns success`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/sensors/delete", ApiRequests.sensorDelete)

        assertEquals(HttpStatusCode.OK, response.status)
        val delete = response.dto(SensorResponseDto::class.java)
        assertTrue(delete is SensorDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(emptyList<ErrorResponseDto>(), delete.errors)
    }

    @Test
    fun `delete returns errors`() = testApplication {
        val config = testConfig {
            copy(sensors = sensors.copy(delete = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/delete", ApiRequests.sensorDelete)

        assertEquals(HttpStatusCode.OK, response.status)
        val delete = response.dto(SensorResponseDto::class.java)
        assertTrue(delete is SensorDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(listOf(testErrorResponse), delete.errors)
    }

    @Test
    fun `heartbeat returns success`() = testApplication {
        application { installApi() }

        val response = client.postJson("/api/v1/sensors/heartbeat", ApiRequests.sensorHeartbeat)

        assertEquals(HttpStatusCode.OK, response.status)
        val heartbeat = response.dto(SensorResponseDto::class.java)
        assertTrue(heartbeat is SensorHeartbeatResponseDto)
        assertEquals("HEARTBEAT", heartbeat.action)
        assertEquals(emptyList<ErrorResponseDto>(), heartbeat.errors)
    }

    @Test
    fun `heartbeat returns errors`() = testApplication {
        val config = testConfig {
            copy(sensors = sensors.copy(heartbeat = errorChain()))
        }
        application { installApi(config) }

        val response = client.postJson("/api/v1/sensors/heartbeat", ApiRequests.sensorHeartbeat)

        assertEquals(HttpStatusCode.OK, response.status)
        val heartbeat = response.dto(SensorResponseDto::class.java)
        assertTrue(heartbeat is SensorHeartbeatResponseDto)
        assertEquals("HEARTBEAT", heartbeat.action)
        assertEquals(listOf(testErrorResponse), heartbeat.errors)
    }

    @Test
    fun `returns bad request for invalid json`() = testApplication {
        application { installApi() }

        client.assertMalformedJson("/api/v1/sensors/list")
    }
}
