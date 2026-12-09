package me.alexand.traffic.analyzer.common.models.templates

/**
 * Описание поля входящего шаблона IPFIX.
 * Используется при создании и обновлении шаблона.
 *
 * @author Alexander Sidorov
 */
data class TemplateFieldDefinition(
    val position: Int,
    val enterpriseId: Long,
    val elementId: Int
)
