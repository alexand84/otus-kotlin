package me.alexand.traffic.analyzer.common.models

import java.time.Instant
import java.util.*

/**
 * Шаблон данных IPFIX
 *
 * @author Alexander Sidorov
 */
data class IpfixTemplate(
    val id: Long? = null,
    val sensorId: UUID,
    val observationDomainId: Long,
    val templateId: Int,
    val exportedAt: Instant,
    val fields: List<IpfixTemplateField> = emptyList()
)
