package me.alexand.traffic.analyzer.common.models.infoelements

import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.enums.InfoElementRole

/**
 * Данные для создания пользовательского информационного элемента.
 *
 * @author Alexander Sidorov
 */
data class InfoElementCreate(
    val enterpriseId: Long,
    val elementId: Int,
    val fieldName: String,
    val displayName: String,
    val dataType: IpfixDataType,
    val role: InfoElementRole
)
