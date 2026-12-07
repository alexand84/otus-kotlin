package me.alexand.traffic.analyzer.api.v1.mapper

import me.alexand.traffic.analyzer.api.v1.dto.AggregationType as AggregationTypeDto
import me.alexand.traffic.analyzer.api.v1.dto.DataType as DataTypeDto
import me.alexand.traffic.analyzer.api.v1.dto.ElementRole as ElementRoleDto
import me.alexand.traffic.analyzer.api.v1.dto.FilterOperator as FilterOperatorDto
import me.alexand.traffic.analyzer.common.enums.AggregationType
import me.alexand.traffic.analyzer.common.enums.FilterOperator
import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType

/**
 * @author Alexander Sidorov
 */
internal fun DataTypeDto.toDomain(): IpfixDataType = when (this) {
    DataTypeDto.OCTET_ARRAY -> IpfixDataType.OCTET_ARRAY
    DataTypeDto.UNSIGNED8 -> IpfixDataType.UNSIGNED8
    DataTypeDto.UNSIGNED16 -> IpfixDataType.UNSIGNED16
    DataTypeDto.UNSIGNED32 -> IpfixDataType.UNSIGNED32
    DataTypeDto.UNSIGNED64 -> IpfixDataType.UNSIGNED64
    DataTypeDto.SIGNED8 -> IpfixDataType.SIGNED8
    DataTypeDto.SIGNED16 -> IpfixDataType.SIGNED16
    DataTypeDto.SIGNED32 -> IpfixDataType.SIGNED32
    DataTypeDto.SIGNED64 -> IpfixDataType.SIGNED64
    DataTypeDto.FLOAT32 -> IpfixDataType.FLOAT32
    DataTypeDto.FLOAT64 -> IpfixDataType.FLOAT64
    DataTypeDto.BOOLEAN -> IpfixDataType.BOOLEAN
    DataTypeDto.MAC_ADDRESS -> IpfixDataType.MAC_ADDRESS
    DataTypeDto.STRING -> IpfixDataType.STRING
    DataTypeDto.DATE_TIME_SECONDS -> IpfixDataType.DATE_TIME_SECONDS
    DataTypeDto.DATE_TIME_MILLISECONDS -> IpfixDataType.DATE_TIME_MILLISECONDS
    DataTypeDto.DATE_TIME_MICROSECONDS -> IpfixDataType.DATE_TIME_MICROSECONDS
    DataTypeDto.DATE_TIME_NANOSECONDS -> IpfixDataType.DATE_TIME_NANOSECONDS
    DataTypeDto.IPV4_ADDRESS -> IpfixDataType.IPV4_ADDRESS
    DataTypeDto.IPV6_ADDRESS -> IpfixDataType.IPV6_ADDRESS
    DataTypeDto.BASIC_LIST -> IpfixDataType.BASIC_LIST
    DataTypeDto.SUB_TEMPLATE_LIST -> IpfixDataType.SUB_TEMPLATE_LIST
    DataTypeDto.SUB_TEMPLATE_MULTI_LIST -> IpfixDataType.SUB_TEMPLATE_MULTI_LIST
}

internal fun IpfixDataType.toTransport(): DataTypeDto = when (this) {
    IpfixDataType.OCTET_ARRAY -> DataTypeDto.OCTET_ARRAY
    IpfixDataType.UNSIGNED8 -> DataTypeDto.UNSIGNED8
    IpfixDataType.UNSIGNED16 -> DataTypeDto.UNSIGNED16
    IpfixDataType.UNSIGNED32 -> DataTypeDto.UNSIGNED32
    IpfixDataType.UNSIGNED64 -> DataTypeDto.UNSIGNED64
    IpfixDataType.SIGNED8 -> DataTypeDto.SIGNED8
    IpfixDataType.SIGNED16 -> DataTypeDto.SIGNED16
    IpfixDataType.SIGNED32 -> DataTypeDto.SIGNED32
    IpfixDataType.SIGNED64 -> DataTypeDto.SIGNED64
    IpfixDataType.FLOAT32 -> DataTypeDto.FLOAT32
    IpfixDataType.FLOAT64 -> DataTypeDto.FLOAT64
    IpfixDataType.BOOLEAN -> DataTypeDto.BOOLEAN
    IpfixDataType.MAC_ADDRESS -> DataTypeDto.MAC_ADDRESS
    IpfixDataType.STRING -> DataTypeDto.STRING
    IpfixDataType.DATE_TIME_SECONDS -> DataTypeDto.DATE_TIME_SECONDS
    IpfixDataType.DATE_TIME_MILLISECONDS -> DataTypeDto.DATE_TIME_MILLISECONDS
    IpfixDataType.DATE_TIME_MICROSECONDS -> DataTypeDto.DATE_TIME_MICROSECONDS
    IpfixDataType.DATE_TIME_NANOSECONDS -> DataTypeDto.DATE_TIME_NANOSECONDS
    IpfixDataType.IPV4_ADDRESS -> DataTypeDto.IPV4_ADDRESS
    IpfixDataType.IPV6_ADDRESS -> DataTypeDto.IPV6_ADDRESS
    IpfixDataType.BASIC_LIST -> DataTypeDto.BASIC_LIST
    IpfixDataType.SUB_TEMPLATE_LIST -> DataTypeDto.SUB_TEMPLATE_LIST
    IpfixDataType.SUB_TEMPLATE_MULTI_LIST -> DataTypeDto.SUB_TEMPLATE_MULTI_LIST
}

internal fun ElementRoleDto.toDomain(): InfoElementRole = when (this) {
    ElementRoleDto.KEY -> InfoElementRole.KEY
    ElementRoleDto.METRIC -> InfoElementRole.METRIC
}

internal fun InfoElementRole.toTransport(): ElementRoleDto = when (this) {
    InfoElementRole.KEY -> ElementRoleDto.KEY
    InfoElementRole.METRIC -> ElementRoleDto.METRIC
}

internal fun AggregationTypeDto.toDomain(): AggregationType = when (this) {
    AggregationTypeDto.SUM -> AggregationType.SUM
    AggregationTypeDto.AVG -> AggregationType.AVG
    AggregationTypeDto.MIN -> AggregationType.MIN
    AggregationTypeDto.MAX -> AggregationType.MAX
    AggregationTypeDto.COUNT -> AggregationType.COUNT
    AggregationTypeDto.COUNT_DISTINCT -> AggregationType.COUNT_DISTINCT
}

internal fun AggregationType.toTransport(): AggregationTypeDto = when (this) {
    AggregationType.SUM -> AggregationTypeDto.SUM
    AggregationType.AVG -> AggregationTypeDto.AVG
    AggregationType.MIN -> AggregationTypeDto.MIN
    AggregationType.MAX -> AggregationTypeDto.MAX
    AggregationType.COUNT -> AggregationTypeDto.COUNT
    AggregationType.COUNT_DISTINCT -> AggregationTypeDto.COUNT_DISTINCT
}

internal fun FilterOperatorDto.toDomain(): FilterOperator = when (this) {
    FilterOperatorDto.EQ -> FilterOperator.EQ
    FilterOperatorDto.NEQ -> FilterOperator.NEQ
    FilterOperatorDto.GT -> FilterOperator.GT
    FilterOperatorDto.GTE -> FilterOperator.GTE
    FilterOperatorDto.LT -> FilterOperator.LT
    FilterOperatorDto.LTE -> FilterOperator.LTE
    FilterOperatorDto.LIKE -> FilterOperator.LIKE
}

internal fun FilterOperator.toTransport(): FilterOperatorDto = when (this) {
    FilterOperator.EQ -> FilterOperatorDto.EQ
    FilterOperator.NEQ -> FilterOperatorDto.NEQ
    FilterOperator.GT -> FilterOperatorDto.GT
    FilterOperator.GTE -> FilterOperatorDto.GTE
    FilterOperator.LT -> FilterOperatorDto.LT
    FilterOperator.LTE -> FilterOperatorDto.LTE
    FilterOperator.LIKE -> FilterOperatorDto.LIKE
}
