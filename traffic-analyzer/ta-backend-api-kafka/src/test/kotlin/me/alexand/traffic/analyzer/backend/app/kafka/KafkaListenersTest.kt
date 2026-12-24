package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class KafkaListenersTest : AbstractKafkaIntegrationTest() {

    @Test
    fun `ignores unknown request fields`() {
        assertEquals(
            expectedSensorListResponse(),
            sendAndReceive(
                KafkaTopics.SENSORS_REQUEST,
                KafkaTopics.SENSORS_RESPONSE,
                """{"action":"LIST","unknownField":true}""",
                SensorResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `does not respond to unsupported action`() {
        val cases = listOf(
            Triple(KafkaTopics.INFO_ELEMENTS_REQUEST, KafkaTopics.INFO_ELEMENTS_RESPONSE, """{"action":"GET"}"""),
            Triple(KafkaTopics.SENSORS_REQUEST, KafkaTopics.SENSORS_RESPONSE, """{"action":"QUERY"}"""),
            Triple(KafkaTopics.TEMPLATES_REQUEST, KafkaTopics.TEMPLATES_RESPONSE, """{"action":"DELETE"}"""),
            Triple(KafkaTopics.REPORTS_REQUEST, KafkaTopics.REPORTS_RESPONSE, """{"action":"LIST"}"""),
        )

        cases.forEach { (requestTopic, responseTopic, requestBody) ->
            assertNoResponse(requestTopic, responseTopic, requestBody)
        }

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
    fun `does not respond when handler fails`() {
        configureChains {
            copy(
                sensors = sensors.copy(
                    list = mockChain { error("boom") }
                )
            )
        }

        assertNoResponse(KafkaTopics.SENSORS_REQUEST, KafkaTopics.SENSORS_RESPONSE, KafkaRequests.sensorList)

        resetChains()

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
}
