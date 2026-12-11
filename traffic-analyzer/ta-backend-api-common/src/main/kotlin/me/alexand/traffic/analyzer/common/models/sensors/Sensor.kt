package me.alexand.traffic.analyzer.common.models.sensors

import java.time.Instant
import java.util.*

/**
 * Зарегистрированный сенсор IPFIX
 *
 * @author Alexander Sidorov
 */
data class Sensor(
    val id: UUID,
    val name: String,
    val currentIp: String,
    val observationDomainId: Long,
    val firstSeenAt: Instant,
    val lastSeenAt: Instant?,
    val packetsReceived: Long,
    val isArchived: Boolean,
) {

}
