package me.alexand.traffic.analyzer.common.models.sensors

/**
 * Сценарий использования справочника сенсоров.
 *
 * @author Alexander Sidorov
 */
enum class SensorAction {
    LIST,
    GET,
    UPDATE,
    DELETE,
    HEARTBEAT
}
