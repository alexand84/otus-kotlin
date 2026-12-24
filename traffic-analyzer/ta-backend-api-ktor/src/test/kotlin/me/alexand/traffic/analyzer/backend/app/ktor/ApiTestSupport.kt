package me.alexand.traffic.analyzer.backend.app.ktor

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.json.JsonMapper
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.application.Application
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
import me.alexand.traffic.analyzer.backend.app.ktor.plugins.configureContentNegotiation
import me.alexand.traffic.analyzer.backend.app.ktor.plugins.configureStatusPages
import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain
import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.InfoElementStubs
import me.alexand.traffic.analyzer.backend.stubs.sensor.SensorStubs
import me.alexand.traffic.analyzer.backend.stubs.stubApiV1Chains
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
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import me.alexand.traffic.analyzer.common.models.reports.ReportAction
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.slf4j.LoggerFactory

private val testObjectMapper: ObjectMapper = JsonMapper.builder()
    .findAndAddModules()
    .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    .configure(DeserializationFeature.USE_LONG_FOR_INTS, true)
    .build()

internal fun Application.installApi(config: AppConfig = defaultAppConfig()) {
    configureContentNegotiation()
    configureStatusPages()
    configureRouting(config)
}

internal suspend fun HttpClient.postJson(path: String, body: String): HttpResponse =
    post(path) {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

internal suspend fun <T> HttpResponse.dto(type: Class<T>): T =
    testObjectMapper.readValue(bodyAsText(), type)

internal suspend fun HttpClient.assertMalformedJson(path: String) {
    val response = postJson(path, """{"action":""")
    assertEquals(HttpStatusCode.BadRequest, response.status)
    val error = response.dto(ErrorResponseDto::class.java)
    assertEquals("BAD_REQUEST", error.code)
    assertEquals("Bad request", error.message)
    assertTrue((error.details?.get("reason") as? String).orEmpty().isNotBlank())
}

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

internal val testError = AppError(
    code = "HANDLER_ERROR",
    message = "Ошибка обработки",
    throwable = null,
)

internal val testErrorResponse = ErrorResponseDto(
    code = testError.code,
    message = testError.message,
)

internal fun errorChain(): HandlerChain = handlerChain {
    step {
        errors += testError
    }
}

internal fun testConfig(configure: ApiV1Chains.() -> ApiV1Chains): AppConfig {
    val stubChains = stubApiV1Chains()
    return object : AppConfig {
        override val apiV1Chains: ApiV1Chains = stubChains.configure()
        override val loggerFactory = LoggerFactory.getILoggerFactory()
    }
}

internal object ApiRequests {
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
