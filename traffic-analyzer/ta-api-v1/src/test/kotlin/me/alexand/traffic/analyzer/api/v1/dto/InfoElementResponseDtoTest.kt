package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class InfoElementResponseDtoTest : AbstractDtoTest() {

    private val element = InfoElementDto(
        id = 1L,
        enterpriseId = 0L,
        elementId = 1,
        fieldName = "src_ip",
        displayName = "IP отправителя",
        dataType = DataType.IPV4_ADDRESS,
        role = ElementRole.KEY,
        isSystem = false,
    )

    @Test
    fun `serializes and deserializes list response`() {
        val dto = InfoElementListResponseDto(
            elements = listOf(element),
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"LIST\""))
        assertEquals(dto.copy(action = "LIST"), result)
    }

    @Test
    fun `serializes and deserializes create response`() {
        val dto = InfoElementCreateResponseDto(
            element = element,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"CREATE\""))
        assertEquals(dto.copy(action = "CREATE"), result)
    }

    @Test
    fun `serializes and deserializes update response`() {
        val dto = InfoElementUpdateResponseDto(
            element = element,
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"UPDATE\""))
        assertEquals(dto.copy(action = "UPDATE"), result)
    }

    @Test
    fun `serializes and deserializes delete response`() {
        val dto = InfoElementDeleteResponseDto(
            errors = emptyList(),
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementResponseDto::class.java)

        assertTrue(json.contains("\"action\":\"DELETE\""))
        assertTrue(result is InfoElementDeleteResponseDto)
        assertEquals("DELETE", result.action)
        assertEquals(dto.errors, result.errors)
    }
}
