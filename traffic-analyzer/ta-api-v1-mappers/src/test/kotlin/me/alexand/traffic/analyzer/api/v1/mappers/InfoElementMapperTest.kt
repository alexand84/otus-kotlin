package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.DataType
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole
import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementCreateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementCreateResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementListRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementListResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementUpdateRequestDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementUpdateResponseDto
import me.alexand.traffic.analyzer.api.v1.mappers.exceptions.UnknownActionException
import me.alexand.traffic.analyzer.common.context.HandlerContext
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElementAction
import me.alexand.traffic.analyzer.common.context.infoElementCreate
import me.alexand.traffic.analyzer.common.context.infoElementFilter
import me.alexand.traffic.analyzer.common.context.infoElementId
import me.alexand.traffic.analyzer.common.context.infoElementUpdate
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.AppError
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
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
    fun `maps list use case request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            InfoElementListRequestDto(
                action = "LIST",
                search = "src",
                role = ElementRole.KEY,
            )
        )

        assertEquals(InfoElementAction.LIST, context.infoElementAction)
        val filter = requireNotNull(context.infoElementFilter)
        assertEquals("src", filter.search)
        assertEquals(InfoElementRole.KEY, filter.role)
    }

    @Test
    fun `maps create use case request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            InfoElementCreateRequestDto(
                action = "CREATE",
                enterpriseId = 0L,
                elementId = 1,
                fieldName = "src_ip",
                displayName = "IP отправителя",
                dataType = DataType.IPV4_ADDRESS,
                role = ElementRole.KEY,
            )
        )

        assertEquals(InfoElementAction.CREATE, context.infoElementAction)
        assertEquals("src_ip", requireNotNull(context.infoElementCreate).fieldName)
    }

    @Test
    fun `maps update use case request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            InfoElementUpdateRequestDto(
                action = "UPDATE",
                id = 10L,
                displayName = "Новое имя",
            )
        )

        assertEquals(InfoElementAction.UPDATE, context.infoElementAction)
        assertEquals(10L, context.infoElementId)
        assertEquals("Новое имя", requireNotNull(context.infoElementUpdate).displayName)
    }

    @Test
    fun `maps delete use case request into context`() {
        val context = HandlerContext()

        context.fromTransport(
            InfoElementDeleteRequestDto(
                action = "DELETE",
                id = 10L,
            )
        )

        assertEquals(InfoElementAction.DELETE, context.infoElementAction)
        assertEquals(10L, context.infoElementId)
    }

    @Test
    fun `maps single info element to transport`() {
        val context = HandlerContext()
        context.infoElement = element

        assertEquals(
            InfoElementDto(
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
            context.toTransportInfoElements()?.map { it.id }
        )
    }

    @Test
    fun `returns null when info element is not formed`() {
        val context = HandlerContext()

        assertNull(context.toTransportInfoElement())
        assertNull(context.toTransportInfoElements())
    }

    @Test
    fun `fails to map info element without id`() {
        assertThrows(IllegalArgumentException::class.java) { element.copy(id = null).toTransport() }
    }

    @Test
    fun `maps list response by action`() {
        val context = HandlerContext()
        context.infoElements = listOf(element)
        context.infoElementAction = InfoElementAction.LIST

        assertEquals(
            InfoElementListResponseDto(
                elements = listOf(element.toTransport()),
                errors = emptyList(),
            ),
            context.toInfoElementResponseDto()
        )
    }

    @Test
    fun `maps create response by action`() {
        val context = HandlerContext()
        context.infoElement = element
        context.infoElementAction = InfoElementAction.CREATE

        assertEquals(
            InfoElementCreateResponseDto(
                element = element.toTransport(),
                errors = emptyList(),
            ),
            context.toInfoElementResponseDto()
        )
    }

    @Test
    fun `maps update response by action`() {
        val context = HandlerContext()
        context.infoElement = element
        context.infoElementAction = InfoElementAction.UPDATE

        assertEquals(
            InfoElementUpdateResponseDto(
                element = element.toTransport(),
                errors = emptyList(),
            ),
            context.toInfoElementResponseDto()
        )
    }

    @Test
    fun `maps delete response by action`() {
        val context = HandlerContext()
        context.infoElementAction = InfoElementAction.DELETE

        val result = context.toInfoElementResponseDto()

        assertTrue(result is InfoElementDeleteResponseDto)
        assertEquals(emptyList<ErrorResponseDto>(), result.errors)
    }

    @Test
    fun `maps list response with errors and without elements`() {
        val context = HandlerContext()
        context.infoElementAction = InfoElementAction.LIST
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            InfoElementListResponseDto(
                elements = null,
                errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка")),
            ),
            context.toInfoElementResponseDto()
        )
    }

    @Test
    fun `maps create response with errors and without element`() {
        val context = HandlerContext()
        context.infoElementAction = InfoElementAction.CREATE
        context.errors += AppError(code = "INTERNAL", message = "Ошибка", throwable = null)

        assertEquals(
            InfoElementCreateResponseDto(
                element = null,
                errors = listOf(ErrorResponseDto(code = "INTERNAL", message = "Ошибка")),
            ),
            context.toInfoElementResponseDto()
        )
    }

    @Test
    fun `fails to map missing action`() {
        val context = HandlerContext()

        val exception = assertThrows(UnknownActionException::class.java) { context.toInfoElementResponseDto() }
        assertEquals("Тип сценария информационного элемента не задан", exception.message)
    }
}
