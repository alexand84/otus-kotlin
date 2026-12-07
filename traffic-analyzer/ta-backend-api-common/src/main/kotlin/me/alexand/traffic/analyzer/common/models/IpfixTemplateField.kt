package me.alexand.traffic.analyzer.common.models

/**
 * @author Alexander Sidorov
 */
data class IpfixTemplateField(
    val id: Long? = null,
    val enterpriseId: Long,
    val templateId: Long,
    val position: Int,
    val elementId: Int,
    val informationElement: InfoElement? = null
)
