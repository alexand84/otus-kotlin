package me.alexand.traffic.analyzer.api.v1.mappers

import me.alexand.traffic.analyzer.api.v1.dto.AggregationType as AggregationTypeDto
import me.alexand.traffic.analyzer.api.v1.dto.DataType as DataTypeDto
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole as ElementRoleDto
import me.alexand.traffic.analyzer.api.v1.dto.FilterOperator as FilterOperatorDto
import me.alexand.traffic.analyzer.common.enums.AggregationType
import me.alexand.traffic.analyzer.common.enums.FilterOperator
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EnumMappersTest {

    @Test
    fun `maps every data type both ways`() {
        DataTypeDto.entries.forEach { dto ->
            assertEquals(dto, dto.toDomain().toTransport())
        }
        IpfixDataType.entries.forEach { domain ->
            assertEquals(domain, domain.toTransport().toDomain())
        }
    }

    @Test
    fun `maps every element role both ways`() {
        ElementRoleDto.entries.forEach { dto ->
            assertEquals(dto, dto.toDomain().toTransport())
        }
        InfoElementRole.entries.forEach { domain ->
            assertEquals(domain, domain.toTransport().toDomain())
        }
    }

    @Test
    fun `maps every aggregation type both ways`() {
        AggregationTypeDto.entries.forEach { dto ->
            assertEquals(dto, dto.toDomain().toTransport())
        }
        AggregationType.entries.forEach { domain ->
            assertEquals(domain, domain.toTransport().toDomain())
        }
    }

    @Test
    fun `maps every filter operator both ways`() {
        FilterOperatorDto.entries.forEach { dto ->
            assertEquals(dto, dto.toDomain().toTransport())
        }
        FilterOperator.entries.forEach { domain ->
            assertEquals(domain, domain.toTransport().toDomain())
        }
    }
}
