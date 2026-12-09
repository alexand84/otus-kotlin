package me.alexand.traffic.analyzer.api.v1.mappers.exceptions

/**
 * Неизвестный сценарий использования API.
 *
 * @author Alexander Sidorov
 */
class UnknownActionException(message: String) : RuntimeException(message)
