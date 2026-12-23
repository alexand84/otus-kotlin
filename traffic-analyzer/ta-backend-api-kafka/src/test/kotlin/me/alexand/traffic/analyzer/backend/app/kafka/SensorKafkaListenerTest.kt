package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorHeartbeatResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.backend.stubs.sensor.SensorStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensors
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SensorKafkaListenerTest : AbstractKafkaIntegrationTest() {

    @Test
    fun `list returns sensors`() {
        assertEquals(
            expectedSensorListResponse(),
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorList,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `list returns errors`() {
        configureChains {
            copy(sensors = sensors.copy(list = errorChain()))
        }

        assertEquals(
            expectedSensorResponse(SensorAction.LIST) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorList,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `get returns sensor with templates`() {
        assertEquals(
            expectedSensorResponse(SensorAction.GET) {
                sensor = SensorStubs.coreSensor.copy(id = KafkaRequests.sensorId)
            },
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorGet,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `get returns errors`() {
        configureChains {
            copy(sensors = sensors.copy(get = errorChain()))
        }

        assertEquals(
            expectedSensorResponse(SensorAction.GET) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorGet,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `update returns updated sensor`() {
        assertEquals(
            expectedSensorResponse(SensorAction.UPDATE) {
                sensor = SensorStubs.coreSensor.copy(
                    id = KafkaRequests.sensorId,
                    name = KafkaRequests.sensorUpdateName,
                )
            },
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorUpdate,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `update returns errors`() {
        configureChains {
            copy(sensors = sensors.copy(update = errorChain()))
        }

        assertEquals(
            expectedSensorResponse(SensorAction.UPDATE) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                KafkaRequests.sensorUpdate,
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `delete returns success`() {
        val delete = sendAndReceive(
            KafkaTopics.SENSORS_REQUEST,
            KafkaTopics.SENSORS_RESPONSE,
            KafkaRequests.sensorDelete,
            SensorResponseDto::class.java,
        )

        assertTrue(delete is SensorDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(emptyList<ErrorResponseDto>(), delete.errors)
    }

    @Test
    fun `delete returns errors`() {
        configureChains {
            copy(sensors = sensors.copy(delete = errorChain()))
        }

        val delete = sendAndReceive(
            KafkaTopics.SENSORS_REQUEST,
            KafkaTopics.SENSORS_RESPONSE,
            KafkaRequests.sensorDelete,
            SensorResponseDto::class.java,
        )

        assertTrue(delete is SensorDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(listOf(testErrorResponse), delete.errors)
    }

    @Test
    fun `heartbeat returns success`() {
        val heartbeat = sendAndReceive(
            KafkaTopics.SENSORS_REQUEST,
            KafkaTopics.SENSORS_RESPONSE,
            KafkaRequests.sensorHeartbeat,
            SensorResponseDto::class.java,
        )

        assertTrue(heartbeat is SensorHeartbeatResponseDto)
        assertEquals("HEARTBEAT", heartbeat.action)
        assertEquals(emptyList<ErrorResponseDto>(), heartbeat.errors)
    }

    @Test
    fun `heartbeat returns errors`() {
        configureChains {
            copy(sensors = sensors.copy(heartbeat = errorChain()))
        }

        val heartbeat = sendAndReceive(
            KafkaTopics.SENSORS_REQUEST,
            KafkaTopics.SENSORS_RESPONSE,
            KafkaRequests.sensorHeartbeat,
            SensorResponseDto::class.java,
        )

        assertTrue(heartbeat is SensorHeartbeatResponseDto)
        assertEquals("HEARTBEAT", heartbeat.action)
        assertEquals(listOf(testErrorResponse), heartbeat.errors)
    }

    @Test
    fun `skips invalid json`() {
        assertMalformedJsonSkipped(
            KafkaTopics.SENSORS_REQUEST,
            KafkaTopics.SENSORS_RESPONSE,
            KafkaRequests.sensorList,
            SensorResponseDto::class.java,
            expectedSensorListResponse(),
        )
    }
}
