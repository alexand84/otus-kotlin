package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TemplateFieldDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes template field with information element`() {
        val dto = TemplateFieldDto(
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
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateFieldDto::class.java)

        assertEquals(dto, result)
        assertEquals(false, json.contains("\"length\""))
    }

    @Test
    fun `omits information element when it is not resolved`() {
        val dto = TemplateFieldDto(
            id = 1L,
            templateId = 256L,
            position = 0,
            enterpriseId = 0L,
            elementId = 1,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, TemplateFieldDto::class.java)

        assertEquals(false, json.contains("\"informationElement\""))
        assertEquals(null, result.informationElement)
        assertEquals(dto, result)
    }
}
