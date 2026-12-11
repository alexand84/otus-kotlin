package me.alexand.traffic.analyzer.common.models.templates

import java.time.Instant
import java.util.*

/**
 * Шаблон данных IPFIX
 *
 * @author Alexander Sidorov
 */
data class Template(
    val id: Long? = null,
    val sensorId: UUID,
    val observationDomainId: Long,
    val templateId: Int,
    val exportedAt: Instant,
    val fields: List<TemplateField> = emptyList()
)
