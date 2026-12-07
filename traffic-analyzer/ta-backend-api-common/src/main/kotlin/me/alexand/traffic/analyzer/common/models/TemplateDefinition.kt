package me.alexand.traffic.analyzer.common.models

import java.time.Instant

/**
 * Определение шаблона IPFIX, полученное от сенсора.
 * Сенсор и шаблон определяются по IP экспортёра, домену наблюдения и
 * идентификатору шаблона; создание или обновление решается при обработке.
 *
 * @author Alexander Sidorov
 */
data class TemplateDefinition(
    val exporterIp: String,
    val observationDomainId: Long,
    val templateId: Int,
    val exportedAt: Instant,
    val fields: List<TemplateFieldDefinition>
)
