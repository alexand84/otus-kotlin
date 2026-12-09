package me.alexand.traffic.analyzer.common.models.templates

import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement

/**
 * @author Alexander Sidorov
 */
data class TemplateField(
    val id: Long? = null,
    val enterpriseId: Long,
    val templateId: Long,
    val position: Int,
    val elementId: Int,
    val informationElement: InfoElement? = null
)
