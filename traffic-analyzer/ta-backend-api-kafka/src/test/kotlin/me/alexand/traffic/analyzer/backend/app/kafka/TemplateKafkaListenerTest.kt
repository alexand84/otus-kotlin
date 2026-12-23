package me.alexand.traffic.analyzer.backend.app.kafka

import me.alexand.traffic.analyzer.api.v1.dto.TemplateResponseDto
import me.alexand.traffic.analyzer.backend.stubs.template.TemplateStubs
import me.alexand.traffic.analyzer.common.context.errors
import me.alexand.traffic.analyzer.common.context.template
import me.alexand.traffic.analyzer.common.context.templates
import me.alexand.traffic.analyzer.common.models.templates.TemplateAction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TemplateKafkaListenerTest : AbstractKafkaIntegrationTest() {

    @Test
    fun `list returns templates`() {
        assertEquals(
            expectedTemplateResponse(TemplateAction.LIST) {
                templates = TemplateStubs.templates
            },
            sendAndReceive(
                KafkaTopics.TEMPLATES_REQUEST,
                KafkaTopics.TEMPLATES_RESPONSE,
                KafkaRequests.templateList,
                TemplateResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `list returns errors`() {
        configureChains {
            copy(templates = templates.copy(list = errorChain()))
        }

        assertEquals(
            expectedTemplateResponse(TemplateAction.LIST) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.TEMPLATES_REQUEST,
                KafkaTopics.TEMPLATES_RESPONSE,
                KafkaRequests.templateList,
                TemplateResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `save returns saved template`() {
        assertEquals(
            expectedTemplateResponse(TemplateAction.SAVE) {
                template = expectedSavedTemplate
            },
            sendAndReceive(
                KafkaTopics.TEMPLATES_REQUEST,
                KafkaTopics.TEMPLATES_RESPONSE,
                KafkaRequests.templateSave,
                TemplateResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `save returns errors`() {
        configureChains {
            copy(templates = templates.copy(save = errorChain()))
        }

        assertEquals(
            expectedTemplateResponse(TemplateAction.SAVE) {
                errors += testError
            },
            sendAndReceive(
                KafkaTopics.TEMPLATES_REQUEST,
                KafkaTopics.TEMPLATES_RESPONSE,
                KafkaRequests.templateSave,
                TemplateResponseDto::class.java,
            ),
        )
    }

    @Test
    fun `skips invalid json`() {
        assertMalformedJsonSkipped(
            KafkaTopics.TEMPLATES_REQUEST,
            KafkaTopics.TEMPLATES_RESPONSE,
            KafkaRequests.templateList,
            TemplateResponseDto::class.java,
            expectedTemplateResponse(TemplateAction.LIST) {
                templates = TemplateStubs.templates
            },
        )
    }
}
