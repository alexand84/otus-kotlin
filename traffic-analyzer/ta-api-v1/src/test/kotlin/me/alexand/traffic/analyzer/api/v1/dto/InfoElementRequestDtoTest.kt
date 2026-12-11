package me.alexand.traffic.analyzer.api.v1.dto

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class InfoElementRequestDtoTest : AbstractDtoTest() {

    @Test
    fun `serializes and deserializes list request`() {
        val dto = InfoElementListRequestDto(
            action = "LIST",
            search = "src",
            role = ElementRole.KEY,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes create request`() {
        val dto = InfoElementCreateRequestDto(
            action = "CREATE",
            enterpriseId = 0L,
            elementId = 1,
            fieldName = "src_ip",
            displayName = "IP отправителя",
            dataType = DataType.IPV4_ADDRESS,
            role = ElementRole.KEY,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes update request`() {
        val dto = InfoElementUpdateRequestDto(
            action = "UPDATE",
            id = 10L,
            displayName = "Новое имя",
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementRequestDto::class.java)

        assertEquals(dto, result)
    }

    @Test
    fun `serializes and deserializes delete request`() {
        val dto = InfoElementDeleteRequestDto(
            action = "DELETE",
            id = 10L,
        )

        val json = mapper.writeValueAsString(dto)
        val result = mapper.readValue(json, InfoElementRequestDto::class.java)

        assertEquals(dto, result)
    }
}
