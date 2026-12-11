package me.alexand.traffic.analyzer.common.models.infoelements

import me.alexand.traffic.analyzer.common.enums.InfoElementRole

/**
 * Параметры выборки информационного элемента.
 *
 * @author Alexander Sidorov
 */
data class InfoElementFilter(
    val search: String? = null,
    val role: InfoElementRole? = null
)
