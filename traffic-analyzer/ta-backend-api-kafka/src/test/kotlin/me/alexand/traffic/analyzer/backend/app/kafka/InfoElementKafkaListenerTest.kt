package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.api.v1.dto.ErrorResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementDeleteResponseDto
import me.alexand.traffic.analyzer.api.v1.dto.InfoElementResponseDto
import me.alexand.traffic.analyzer.backend.stubs.infoelement.InfoElementStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElementAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InfoElementKafkaListenerTest : AbstractKafkaIntegrationTest() {

    @Test
    fun `list returns info elements`() {
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.LIST) {
                infoElements = InfoElementStubs.elements
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementList,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `list returns errors`() {
        configureChains {
            copy(infoElements = infoElements.copy(list = errorChain()))
        }

        assertEquals(
            expectedInfoElementResponse(InfoElementAction.LIST) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementList,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `create returns created info element`() {
        val expectedCreated = InfoElement(
            id = InfoElementStubs.CREATED_ID,
            enterpriseId = KafkaRequests.infoElementCreateEnterpriseId,
            elementId = KafkaRequests.infoElementCreateElementId,
            fieldName = KafkaRequests.infoElementCreateFieldName,
            displayName = KafkaRequests.infoElementCreateDisplayName,
            dataType = KafkaRequests.infoElementCreateDataType,
            role = KafkaRequests.infoElementCreateRole,
            isSystem = false,
        )
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.CREATE) {
                infoElement = expectedCreated
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementCreate,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `create returns errors`() {
        configureChains {
            copy(infoElements = infoElements.copy(create = errorChain()))
        }

        assertEquals(
            expectedInfoElementResponse(InfoElementAction.CREATE) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementCreate,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `update returns updated info element`() {
        val expectedUpdated = InfoElementStubs.ciscoAppName.copy(
            id = KafkaRequests.infoElementId,
            displayName = KafkaRequests.infoElementUpdateDisplayName,
            dataType = KafkaRequests.infoElementUpdateDataType,
            role = KafkaRequests.infoElementUpdateRole,
        )
        assertEquals(
            expectedInfoElementResponse(InfoElementAction.UPDATE) {
                infoElement = expectedUpdated
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementUpdate,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `update returns errors`() {
        configureChains {
            copy(infoElements = infoElements.copy(update = errorChain()))
        }

        assertEquals(
            expectedInfoElementResponse(InfoElementAction.UPDATE) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.INFO_ELEMENTS_REQUEST,
                KafkaTopics.INFO_ELEMENTS_RESPONSE,
                KafkaRequests.infoElementUpdate,
                InfoElementResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `delete returns success`() {
        val delete = sendAndReceive(
            KafkaTopics.INFO_ELEMENTS_REQUEST,
            KafkaTopics.INFO_ELEMENTS_RESPONSE,
            KafkaRequests.infoElementDelete,
            InfoElementResponseDto::class.java,
        )

        assertTrue(delete is InfoElementDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(emptyList<ErrorResponseDto>(), delete.errors)
    }

    @Test
    fun `delete returns errors`() {
        configureChains {
            copy(infoElements = infoElements.copy(delete = errorChain()))
        }

        val delete = sendAndReceive(
            KafkaTopics.INFO_ELEMENTS_REQUEST,
            KafkaTopics.INFO_ELEMENTS_RESPONSE,
            KafkaRequests.infoElementDelete,
            InfoElementResponseDto::class.java,
        )

        assertTrue(delete is InfoElementDeleteResponseDto)
        assertEquals("DELETE", delete.action)
        assertEquals(listOf(testErrorResponse), delete.errors)
    }

    @Test
    fun `skips invalid json`() {
        assertMalformedJsonSkipped(
            KafkaTopics.INFO_ELEMENTS_REQUEST,
            KafkaTopics.INFO_ELEMENTS_RESPONSE,
            KafkaRequests.infoElementList,
            InfoElementResponseDto::class.java,
            expectedInfoElementResponse(InfoElementAction.LIST) {
                infoElements = InfoElementStubs.elements
            },
        )
    }
}
