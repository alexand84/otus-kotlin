package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementDto
import me.alexand.traffic.analyzer.api.v1.dto.IpfixTemplateDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateDefinitionDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDefinitionDto
import me.alexand.traffic.analyzer.api.v1.dto.TemplateFieldDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templateDefinition
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.InfoElement
import me.alexand.traffic.analyzer.common.models.IpfixTemplate
import me.alexand.traffic.analyzer.common.models.IpfixTemplateField
import me.alexand.traffic.analyzer.common.models.TemplateDefinition
import me.alexand.traffic.analyzer.common.models.TemplateFieldDefinition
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

    private val template = IpfixTemplate(
        id = 10L,
        sensorId = sensorId,
        observationDomainId = 42L,
        templateId = 256,
        exportedAt = Instant.parse("2026-11-27T10:38:05Z"),
        fields = listOf(
            IpfixTemplateField(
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
            IpfixTemplateDto(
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
                        informationElement = InformationElementDto(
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

        assertEquals(listOf(10L, 11L), context.toTransportTemplates().map { it.id })
    }

    @Test
    fun `keeps unresolved information element empty`() {
        val field = IpfixTemplateField(
            id = 1L,
            enterpriseId = 0L,
            templateId = 256L,
            position = 0,
            elementId = 1,
        )

        assertNull(field.toTransport().informationElement)
    }

    @Test
    fun `maps incoming template definition into context`() {
        val context = HandlerContext()

        context.fromTransport(
            TemplateDefinitionDto(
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

        assertEquals(
            TemplateDefinition(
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
            context.templateDefinition
        )
    }

    @Test
    fun `round trips template through internal model`() {
        val dto = template.toTransport()

        assertEquals(dto, dto.toInternal().toTransport())
    }

    @Test
    fun `fails when template is not formed`() {
        val context = HandlerContext()

        assertThrows(IllegalArgumentException::class.java) { context.toTransportTemplate() }
        assertThrows(IllegalArgumentException::class.java) { context.toTransportTemplates() }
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
}
