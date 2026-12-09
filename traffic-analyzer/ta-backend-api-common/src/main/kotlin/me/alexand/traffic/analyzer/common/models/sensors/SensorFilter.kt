package me.alexand.traffic.analyzer.common.models.sensors

/**
 * Параметры выборки сенсоров.
 *
 * @author Alexander Sidorov
 */
data class SensorFilter(
    val includeArchived: Boolean = false
)
