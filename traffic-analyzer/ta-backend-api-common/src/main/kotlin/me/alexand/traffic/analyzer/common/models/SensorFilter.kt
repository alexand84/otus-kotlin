package me.alexand.traffic.analyzer.common.models

/**
 * Параметры выборки сенсоров.
 *
 * @author Alexander Sidorov
 */
data class SensorFilter(
    val includeArchived: Boolean = false
)
