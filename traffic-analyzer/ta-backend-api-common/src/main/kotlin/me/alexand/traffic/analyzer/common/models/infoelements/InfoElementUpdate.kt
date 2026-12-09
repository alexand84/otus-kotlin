package me.alexand.traffic.analyzer.common.models.infoelements

import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.enums.InfoElementRole

/**
 * Изменяемые поля информационного элемента.
 * Хотя бы одно из полей должно быть задано.
 *
 * @author Alexander Sidorov
 */
data class InfoElementUpdate(
    val displayName: String? = null,
    val dataType: IpfixDataType? = null,
    val role: InfoElementRole? = null
)
