package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDefinitionDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateSaveRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateSaveResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templateAction
import me.alexand.traffic.analyzer.common.context.templateCreate
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.AppError
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.templates.Template
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import me.alexand.traffic.analyzer.common.models.templates.TemplateCreate
import me.alexand.traffic.analyzer.common.models.templates.TemplateField
import me.alexand.traffic.analyzer.common.models.templates.TemplateFieldDefinition
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class TemplateMapperTest {

    private val sensorId = UUID.fromString("00000000-0000-0000-0000-000000000001")

    private val infoElement = InfoElement(
        id = 1L,
        enterpriseId = 0L,
        elementId = 1,
        fieldName = "src_ip",
        displayName = "IP отправителя",
        dataType = IpfixDataType.IPV4_ADDRESS,
        role = InfoElementRole.KEY,
        isSystem = true,
    )

    private val template = Template(
        id = 10L,
        sensorId = sensorId,
        observationDomainId = 42L,
        templateId = 256,
        exportedAt = Instant.parse("2026-11-27T10:38:05Z"),
        fields = listOf(
            TemplateField(
                id = 1L,
                enterpriseId = 0L,
                templateId = 256L,
                position = 0,
                elementId = 1,
                informationElement = infoElement,
            ),
        ),
    )

    @Test
    fun `maps single template to transport`() {
        val context = HandlerContext()
        context.template = template

        assertEquals(
            TemplateDto(
                id = 10L,
                sensorId = sensorId,
                observationDomainId = 42L,
                templateId = 256,
                exportedAt = Instant.parse("2026-11-27T10:38:05Z").atOffset(ZoneOffset.UTC),
                fields = listOf(
                    TemplateFieldDto(
                        id = 1L,
                        templateId = 256L,
                        position = 0,
                        enterpriseId = 0L,
                        elementId = 1,
                        informationElement = InfoElementDto(
                            id = 1L,
                            enterpriseId = 0L,
                            elementId = 1,
                            fieldName = "src_ip",
                            displayName = "IP отправителя",
                            dataType = DataType.IPV4_ADDRESS,
                            role = ElementRole.KEY,
                            isSystem = true,
                        ),
                    ),
                ),
            ),
            context.toTransportTemplate()
        )
    }

    @Test
    fun `maps template list to transport`() {
        val context = HandlerContext()
        context.templates = listOf(template, template.copy(id = 11L, templateId = 257))

        assertEquals(listOf(10L, 11L), context.toTransportTemplates()?.map { it.id })
    }

    @Test
    fun `keeps unresolved information element empty`() {
        val field = TemplateField(
            id = 1L,
            enterpriseId = 0L,
            templateId = 256L,
            position = 0,
            elementId = 1,
        )

        assertNull(field.toTransport().informationElement)
    }

    @Test
    fun `maps list request into context`() {
        val context = HandlerContext()

        context.fromTransport(TemplateListRequestDto(action = "LIST"))

        assertEquals(TemplateAction.LIST, context.templateAction)
        assertNull(context.templateCreate)
    }

    @Test
    fun `maps save request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            TemplateSaveRequestDto(
                action = "SAVE",
                exporterIp = "192.168.1.45",
                observationDomainId = 42L,
                templateId = 256,
                exportedAt = OffsetDateTime.parse("2026-11-27T10:38:05Z"),
                fields = listOf(
                    TemplateFieldDefinitionDto(
                        position = 0,
                        enterpriseId = 0L,
                        elementId = 1,
                    ),
                ),
            )
        )

        assertEquals(TemplateAction.SAVE, context.templateAction)
        assertEquals(
            TemplateCreate(
                exporterIp = "192.168.1.45",
                observationDomainId = 42L,
                templateId = 256,
                exportedAt = Instant.parse("2026-11-27T10:38:05Z"),
                fields = listOf(
                    TemplateFieldDefinition(
                        position = 0,
                        enterpriseId = 0L,
                        elementId = 1,
                    ),
                ),
            ),
            context.templateCreate
        )
    }

    @Test
    fun `returns null when template is not formed`() {
        val context = HandlerContext()

        assertNull(context.toTransportTemplate())
        assertNull(context.toTransportTemplates())
    }

    @Test
    fun `fails to map unsaved template or field`() {
        assertThrows(IllegalArgumentException::class.java) {
            template.copy(id = null).toTransport()
        }
        assertThrows(IllegalArgumentException::class.java) {
            template.fields.single().copy(id = null).toTransport()
        }
    }

    @Test
    fun `maps list response by action`() {
        val context = HandlerContext()
        context.templates = listOf(template)
        context.templateAction = TemplateAction.LIST

        assertEquals(
            TemplateListResponseDto(
                templates = listOf(template.toTransport()),
                errors = emptyList(),
            ),
            context.toTransportTemplateResponse()
        )
    }

    @Test
    fun `maps save response by action`() {
        val context = HandlerContext()
        context.template = template
        context.templateAction = TemplateAction.SAVE

        assertEquals(
            TemplateSaveResponseDto(
                template = template.toTransport(),
                errors = emptyList(),
            ),
            context.toTransportTemplateResponse()
        )
    }

    @Test
    fun `maps list response with errors and without templates`() {
        val context = HandlerContext()
        context.templateAction = TemplateAction.LIST
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            TemplateListResponseDto(
                templates = null,
                errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка")),
            ),
            context.toTransportTemplateResponse()
        )
    }

    @Test
    fun `maps save response with errors and without template`() {
        val context = HandlerContext()
        context.templateAction = TemplateAction.SAVE
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            TemplateSaveResponseDto(
                template = null,
                errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка")),
            ),
            context.toTransportTemplateResponse()
        )
    }

    @Test
    fun `fails to map missing action`() {
        val context = HandlerContext()

        val exception = assertThrows(UnknownActionException::class.java) { context.toTransportTemplateResponse() }
        assertEquals("Тип сценария шаблона не задан", exception.message)
    }
}
