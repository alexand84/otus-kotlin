package me.alexand.traffic.analyzer.common.models

/**
 * Данные для регистрации нового сенсора.
 * Идентификатор, время первого обнаружения и счётчики назначаются системой.
 *
 * @author Alexander Sidorov
 */
data class SensorCreate(
    val name: String,
    val currentIp: String,
    val observationDomainId: Long
)
