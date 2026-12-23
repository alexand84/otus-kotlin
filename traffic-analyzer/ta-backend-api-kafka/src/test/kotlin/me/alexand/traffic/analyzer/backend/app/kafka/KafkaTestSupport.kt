package me.alexand.traffic.analyzer.backend.app.kafka

import kotlinx.coroutines.runBlocking
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementCreateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementUpdateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportQueryResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.ReportResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorGetResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.SensorUpdateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateSaveResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.toInfoElementResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportReportResponse
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportSensorResponse
import me.alexand.traffic.analyzer.api.v1.mappers.toTransportTemplateResponse
import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.common.config.InfoElementChains
import me.alexand.traffic.analyzer.backend.app.common.config.ReportChains
import me.alexand.traffic.analyzer.backend.app.common.config.SensorChains
import me.alexand.traffic.analyzer.backend.app.common.config.TemplateChains
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.InfoElementStubs
import me.alexand.traffic.analyzer.backend.stubs.report.ReportStubs
import me.alexand.traffic.analyzer.backend.stubs.sensor.SensorStubs
import me.alexand.traffic.analyzer.backend.stubs.template.TemplateStubs
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElementAction
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.context.reportAction
import me.alexand.traffic.analyzer.common.context.reportQueryResult
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensorAction
import me.alexand.traffic.analyzer.common.context.sensors
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templateAction
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.AppError
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import me.alexand.traffic.analyzer.common.models.templates.TemplateField
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.slf4j.ILoggerFactory
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit

internal val testMapper: JsonMapper = JsonMapper.builder()
    .findAndAddModules()
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    .configure(DeserializationFeature.USE_LONG_FOR_INTS, true)
    .build()

internal val testError = AppError(
    code = "HANDLER_ERROR",
    message = "Ошибка обработки",
    throwable = null,
)

internal val testErrorResponse = ErrorResponseDto(
    code = testError.code,
    message = testError.message,
)

internal fun mockChain(block: HandlerContext.() -> Unit = {}): HandlerChain {
    val chain = mock(HandlerChain::class.java)
    runBlocking {
        doAnswer { invocation ->
            invocation.getArgument<HandlerContext>(0).block()
            Unit
        }.`when`(chain).execute(any<HandlerContext>() ?: HandlerContext())
    }
    return chain
}

internal fun errorChain(): HandlerChain = mockChain {
    errors += testError
}

internal fun fixtureChains(): ApiV1Chains = ApiV1Chains(
    infoElements = InfoElementChains(
        list = mockChain { infoElements = InfoElementStubs.elements },
        create = mockChain {
            infoElement = InfoElement(
                id = InfoElementStubs.CREATED_ID,
                enterpriseId = KafkaRequests.infoElementCreateEnterpriseId,
                elementId = KafkaRequests.infoElementCreateElementId,
                fieldName = KafkaRequests.infoElementCreateFieldName,
                displayName = KafkaRequests.infoElementCreateDisplayName,
                dataType = KafkaRequests.infoElementCreateDataType,
                role = KafkaRequests.infoElementCreateRole,
                isSystem = false,
            )
        },
        update = mockChain {
            infoElement = InfoElementStubs.ciscoAppName.copy(
                id = KafkaRequests.infoElementId,
                displayName = KafkaRequests.infoElementUpdateDisplayName,
                dataType = KafkaRequests.infoElementUpdateDataType,
                role = KafkaRequests.infoElementUpdateRole,
            )
        },
        delete = mockChain(),
    ),
    sensors = SensorChains(
        list = mockChain { sensors = SensorStubs.sensors },
        get = mockChain { sensor = SensorStubs.coreSensor.copy(id = KafkaRequests.sensorId) },
        update = mockChain {
            sensor = SensorStubs.coreSensor.copy(
                id = KafkaRequests.sensorId,
                name = KafkaRequests.sensorUpdateName,
            )
        },
        delete = mockChain(),
        heartbeat = mockChain(),
    ),
    templates = TemplateChains(
        list = mockChain { templates = TemplateStubs.templates },
        save = mockChain { template = expectedSavedTemplate },
    ),
    reports = ReportChains(
        query = mockChain { reportQueryResult = ReportStubs.queryResult },
    ),
)

internal val expectedSavedTemplate: Template = Template(
    id = TemplateStubs.SAVED_ID,
    sensorId = TemplateStubs.sensorId,
    observationDomainId = KafkaRequests.templateSaveObservationDomainId,
    templateId = KafkaRequests.templateSaveTemplateId,
    exportedAt = Instant.parse(KafkaRequests.templateSaveExportedAt),
    fields = listOf(
        TemplateField(
            id = 1L,
            enterpriseId = KafkaRequests.templateSaveFieldEnterpriseId,
            templateId = TemplateStubs.SAVED_ID,
            position = KafkaRequests.templateSaveField0Position,
            elementId = KafkaRequests.templateSaveField0ElementId,
        ),
        TemplateField(
            id = 2L,
            enterpriseId = KafkaRequests.templateSaveFieldEnterpriseId,
            templateId = TemplateStubs.SAVED_ID,
            position = KafkaRequests.templateSaveField1Position,
            elementId = KafkaRequests.templateSaveField1ElementId,
        ),
    ),
)

internal fun expectedInfoElementResponse(
    action: InfoElementAction,
    configure: HandlerContext.() -> Unit = {},
): InfoElementResponseDto =
    HandlerContext().apply {
        infoElementAction = action
        configure()
    }.toInfoElementResponseDto().withAction(action.name)

internal fun expectedSensorResponse(
    action: SensorAction,
    configure: HandlerContext.() -> Unit = {},
): SensorResponseDto =
    HandlerContext().apply {
        sensorAction = action
        configure()
    }.toTransportSensorResponse().withAction(action.name)

internal fun expectedSensorListResponse() =
    expectedSensorResponse(SensorAction.LIST) { sensors = SensorStubs.sensors }

internal fun expectedTemplateResponse(
    action: TemplateAction,
    configure: HandlerContext.() -> Unit = {},
): TemplateResponseDto =
    HandlerContext().apply {
        templateAction = action
        configure()
    }.toTransportTemplateResponse().withAction(action.name)

internal fun expectedReportResponse(
    action: ReportAction,
    configure: HandlerContext.() -> Unit = {},
): ReportResponseDto =
    HandlerContext().apply {
        reportAction = action
        configure()
    }.toTransportReportResponse().withAction(action.name)

private fun InfoElementResponseDto.withAction(action: String): InfoElementResponseDto = when (this) {
    is InfoElementCreateResponseDto -> copy(action = action)
    is InfoElementListResponseDto -> copy(action = action)
    is InfoElementUpdateResponseDto -> copy(action = action)
    else -> this
}

private fun SensorResponseDto.withAction(action: String): SensorResponseDto = when (this) {
    is SensorGetResponseDto -> copy(action = action)
    is SensorListResponseDto -> copy(action = action)
    is SensorUpdateResponseDto -> copy(action = action)
    else -> this
}

private fun TemplateResponseDto.withAction(action: String): TemplateResponseDto = when (this) {
    is TemplateListResponseDto -> copy(action = action)
    is TemplateSaveResponseDto -> copy(action = action)
    else -> this
}

private fun ReportResponseDto.withAction(action: String): ReportResponseDto = when (this) {
    is ReportQueryResponseDto -> copy(action = action)
    else -> this
}

internal fun testConfig(configure: ApiV1Chains.() -> ApiV1Chains): ApiV1Chains =
    fixtureChains().configure()

class MutableAppConfig : AppConfig {
    @Volatile
    var chains: ApiV1Chains = fixtureChains()

    override val apiV1Chains: ApiV1Chains
        get() = chains

    override val loggerFactory: ILoggerFactory = LoggerFactory.getILoggerFactory()
}

@TestConfiguration
class KafkaTestConfiguration {
    @Bean
    @Primary
    fun testAppConfig(): MutableAppConfig = MutableAppConfig()
}

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(KafkaTestConfiguration::class)
abstract class AbstractKafkaIntegrationTest {

    @Autowired
    protected lateinit var testAppConfig: MutableAppConfig

    @AfterEach
    fun resetChains() {
        testAppConfig.chains = fixtureChains()
    }

    protected fun configureChains(configure: ApiV1Chains.() -> ApiV1Chains) {
        testAppConfig.chains = testConfig(configure)
    }

    protected fun <T : Any> sendAndReceive(
        requestTopic: String,
        responseTopic: String,
        requestBody: String,
        responseType: Class<T>,
    ): T {
        val key = UUID.randomUUID().toString()
        testKafkaClient.send(requestTopic, key, requestBody)
        val response = testKafkaClient.receive(responseTopic, key)
            ?: error("No response for key $key in topic $responseTopic")
        return testMapper.readValue(response, responseType)
    }

    protected fun <T : Any> assertMalformedJsonSkipped(
        requestTopic: String,
        responseTopic: String,
        validRequest: String,
        responseType: Class<T>,
        expected: T,
    ) {
        val invalidKey = UUID.randomUUID().toString()
        testKafkaClient.send(requestTopic, invalidKey, """{"action":""")
        assertNull(testKafkaClient.receive(responseTopic, invalidKey, NO_RESPONSE_TIMEOUT))
        assertEquals(expected, sendAndReceive(requestTopic, responseTopic, validRequest, responseType))
    }

    protected fun assertNoResponse(
        requestTopic: String,
        responseTopic: String,
        requestBody: String,
    ) {
        val key = UUID.randomUUID().toString()
        testKafkaClient.send(requestTopic, key, requestBody)
        assertNull(testKafkaClient.receive(responseTopic, key, NO_RESPONSE_TIMEOUT))
    }

    companion object {
        private val NO_RESPONSE_TIMEOUT: Duration = Duration.ofSeconds(2)

        private val kafka: KafkaContainer = KafkaContainer(DockerImageName.parse("apache/kafka:3.8.0"))
            .also { it.start() }

        private val testKafkaClient: KafkaTestClient

        init {
            testKafkaClient = KafkaTestClient(kafka.bootstrapServers)
        }

        @JvmStatic
        @DynamicPropertySource
        fun kafkaProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.kafka.bootstrap-servers") { kafka.bootstrapServers }
        }
    }
}

internal class KafkaTestClient(private val bootstrapServers: String) : AutoCloseable {

    private val producer = KafkaProducer<String, String>(
        mapOf(
            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
            ProducerConfig.ACKS_CONFIG to "all",
            ProducerConfig.MAX_BLOCK_MS_CONFIG to 10_000,
        )
    )

    fun send(topic: String, key: String, value: String) {
        producer.send(ProducerRecord(topic, key, value)).get(10, TimeUnit.SECONDS)
    }

    fun receive(topic: String, key: String, timeout: Duration = Duration.ofSeconds(10)): String? {
        val config = mapOf(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to bootstrapServers,
            ConsumerConfig.GROUP_ID_CONFIG to "test-${UUID.randomUUID()}",
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest",
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false,
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
        )
        KafkaConsumer<String, String>(config).use { consumer ->
            consumer.subscribe(listOf(topic))
            val deadline = System.nanoTime() + timeout.toNanos()
            while (System.nanoTime() < deadline) {
                val remainingMs = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime())
                val pollTimeout = remainingMs.coerceIn(1L, 200L)
                val records = consumer.poll(Duration.ofMillis(pollTimeout))
                for (record in records) {
                    if (record.key() == key) return record.value()
                }
            }
        }
        return null
    }

    override fun close() {
        producer.close()
    }
}

internal object KafkaTopics {
    const val INFO_ELEMENTS_REQUEST = "info-elements-request"
    const val INFO_ELEMENTS_RESPONSE = "info-elements-response"
    const val SENSORS_REQUEST = "sensors-request"
    const val SENSORS_RESPONSE = "sensors-response"
    const val TEMPLATES_REQUEST = "templates-request"
    const val TEMPLATES_RESPONSE = "templates-response"
    const val REPORTS_REQUEST = "reports-request"
    const val REPORTS_RESPONSE = "reports-response"

    val all = listOf(
        INFO_ELEMENTS_REQUEST,
        INFO_ELEMENTS_RESPONSE,
        SENSORS_REQUEST,
        SENSORS_RESPONSE,
        TEMPLATES_REQUEST,
        TEMPLATES_RESPONSE,
        REPORTS_REQUEST,
        REPORTS_RESPONSE,
    )
}

internal object KafkaRequests {
    val infoElementId: Long = requireNotNull(InfoElementStubs.ciscoAppName.id)

    const val infoElementCreateEnterpriseId = 9L
    const val infoElementCreateElementId = 123
    const val infoElementCreateFieldName = "custom_field"
    const val infoElementCreateDisplayName = "Пользовательское поле"
    val infoElementCreateDataType = IpfixDataType.STRING
    val infoElementCreateRole = InfoElementRole.METRIC

    const val infoElementUpdateDisplayName = "Обновлённое имя"
    val infoElementUpdateDataType = IpfixDataType.UNSIGNED32
    val infoElementUpdateRole = InfoElementRole.METRIC

    val infoElementList = """{"action":"LIST"}""".trimIndent()

    val infoElementCreate = """
        {
          "action": "CREATE",
          "enterpriseId": $infoElementCreateEnterpriseId,
          "elementId": $infoElementCreateElementId,
          "fieldName": "$infoElementCreateFieldName",
          "displayName": "$infoElementCreateDisplayName",
          "dataType": "${infoElementCreateDataType.name}",
          "role": "${infoElementCreateRole.name}"
        }
    """.trimIndent()

    val infoElementUpdate = """
        {
          "action": "UPDATE",
          "id": $infoElementId,
          "displayName": "$infoElementUpdateDisplayName",
          "dataType": "${infoElementUpdateDataType.name}",
          "role": "${infoElementUpdateRole.name}"
        }
    """.trimIndent()

    val infoElementDelete = """{"action":"DELETE","id":$infoElementId}""".trimIndent()

    val sensorId = SensorStubs.coreSensor.id
    const val sensorUpdateName = "Renamed-Router"

    val sensorList = """{"action":"LIST"}""".trimIndent()

    val sensorGet = """
        {
          "action": "GET",
          "id": "$sensorId"
        }
    """.trimIndent()

    val sensorUpdate = """
        {
          "action": "UPDATE",
          "id": "$sensorId",
          "name": "$sensorUpdateName"
        }
    """.trimIndent()

    val sensorDelete = """
        {
          "action": "DELETE",
          "id": "$sensorId"
        }
    """.trimIndent()

    val sensorHeartbeat = """
        {
          "action": "HEARTBEAT",
          "sensors": [
            {
              "exporterIp": "192.168.1.45",
              "observationDomainId": 42,
              "packetsReceived": 10,
              "lastSeenAt": "2026-11-27T10:38:05Z"
            }
          ]
        }
    """.trimIndent()

    val templateList = """{"action":"LIST"}""".trimIndent()

    const val templateSaveExporterIp = "192.168.1.45"
    const val templateSaveObservationDomainId = 42L
    const val templateSaveTemplateId = 512
    const val templateSaveExportedAt = "2026-11-27T10:38:05Z"
    const val templateSaveFieldEnterpriseId = 0L
    const val templateSaveField0Position = 0
    const val templateSaveField0ElementId = 8
    const val templateSaveField1Position = 1
    const val templateSaveField1ElementId = 12

    val templateSave = """
        {
          "action": "SAVE",
          "exporterIp": "$templateSaveExporterIp",
          "observationDomainId": $templateSaveObservationDomainId,
          "templateId": $templateSaveTemplateId,
          "exportedAt": "$templateSaveExportedAt",
          "fields": [
            {
              "position": $templateSaveField0Position,
              "enterpriseId": $templateSaveFieldEnterpriseId,
              "elementId": $templateSaveField0ElementId
            },
            {
              "position": $templateSaveField1Position,
              "enterpriseId": $templateSaveFieldEnterpriseId,
              "elementId": $templateSaveField1ElementId
            }
          ]
        }
    """.trimIndent()

    val reportQuery = """
        {
          "action": "QUERY",
          "from": "2026-11-27T10:00:00Z",
          "to": "2026-11-27T11:00:00Z",
          "metrics": [{"field": "bytes", "aggregation": "SUM"}],
          "sensorIds": ["$sensorId"],
          "step": "5m",
          "groupBy": ["src_ip"],
          "filters": [{"field": "src_ip", "operator": "EQ", "value": "192.168.1.10"}],
          "limit": 100
        }
    """.trimIndent()
}
