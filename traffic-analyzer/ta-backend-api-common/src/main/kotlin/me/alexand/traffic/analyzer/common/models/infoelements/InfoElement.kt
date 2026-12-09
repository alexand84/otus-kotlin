package me.alexand.traffic.analyzer.common.models.infoelements

import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.enums.InfoElementRole

/**
 * Информационный элемент IPFIX
 *
 * @author Alexander Sidorov
 */
data class InfoElement(
    val id: Long? = null,
    val enterpriseId: Long,
    val elementId: Int,
    val fieldName: String,
    val displayName: String,
    val dataType: IpfixDataType,
    val role: InfoElementRole,
    val isSystem: Boolean
) {
}
