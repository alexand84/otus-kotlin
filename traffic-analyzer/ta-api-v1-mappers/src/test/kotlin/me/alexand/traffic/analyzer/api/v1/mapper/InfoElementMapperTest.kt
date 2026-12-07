package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementCreateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementDto
import me.alexand.traffic.analyzer.api.v1.dto.InformationElementUpdateRequestDto
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElementCreate
import me.alexand.traffic.analyzer.common.context.infoElementId
import me.alexand.traffic.analyzer.common.context.infoElementUpdate
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.InfoElement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class InfoElementMapperTest {

    private val element = InfoElement(
        id = 1L,
        enterpriseId = 0L,
        elementId = 1,
        fieldName = "src_ip",
        displayName = "IP отправителя",
        dataType = IpfixDataType.IPV4_ADDRESS,
        role = InfoElementRole.KEY,
        isSystem = true
    )

    @Test
    fun `maps create request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            InformationElementCreateRequestDto(
                enterpriseId = 0L,
                elementId = 1,
                fieldName = "src_ip",
                displayName = "IP отправителя",
                dataType = DataType.IPV4_ADDRESS,
                role = ElementRole.KEY,
            )
        )

        val create = requireNotNull(context.infoElementCreate)
        assertEquals(0L, create.enterpriseId)
        assertEquals(1, create.elementId)
        assertEquals("src_ip", create.fieldName)
        assertEquals(IpfixDataType.IPV4_ADDRESS, create.dataType)
        assertEquals(InfoElementRole.KEY, create.role)
    }

    @Test
    fun `maps update request and path id into context`() {
        val context = HandlerContext()

        context.fromTransport(
            10L,
            InformationElementUpdateRequestDto(
                displayName = "Новое имя",
                dataType = DataType.UNSIGNED64,
                role = ElementRole.METRIC,
            )
        )

        assertEquals(10L, context.infoElementId)
        val update = requireNotNull(context.infoElementUpdate)
        assertEquals("Новое имя", update.displayName)
        assertEquals(IpfixDataType.UNSIGNED64, update.dataType)
        assertEquals(InfoElementRole.METRIC, update.role)
    }

    @Test
    fun `maps single info element to transport`() {
        val context = HandlerContext()
        context.infoElement = element

        assertEquals(
            InformationElementDto(
                id = 1L,
                enterpriseId = 0L,
                elementId = 1,
                fieldName = "src_ip",
                displayName = "IP отправителя",
                dataType = DataType.IPV4_ADDRESS,
                role = ElementRole.KEY,
                isSystem = true,
            ),
            context.toTransportInfoElement()
        )
    }

    @Test
    fun `maps info element list to transport`() {
        val context = HandlerContext()
        context.infoElements = listOf(element, element.copy(id = 2L, elementId = 2))

        assertEquals(
            listOf(1L, 2L),
            context.toTransportInfoElements().map { it.id }
        )
    }

    @Test
    fun `fails when info element is not formed`() {
        val context = HandlerContext()

        assertThrows(IllegalArgumentException::class.java) { context.toTransportInfoElement() }
        assertThrows(IllegalArgumentException::class.java) { context.toTransportInfoElements() }
    }

    @Test
    fun `fails to map info element without id`() {
        assertThrows(IllegalArgumentException::class.java) { element.copy(id = null).toTransport() }
    }
}
