package me.alexand.traffic.analyzer.backend.stubs.infoelement

import me.alexand.traffic.analyzer.common.enums.InfoElementRole
import me.alexand.traffic.analyzer.common.enums.IpfixDataType
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement

/**
 * Заглушечные модели справочника информационных элементов.
 *
 * @author Alexander Sidorov
 */
object InfoElementStubs {

    const val CREATED_ID = 5L

    val srcIp = InfoElement(
        id = 1,
        enterpriseId = 0,
        elementId = 8,
        fieldName = "src_ip",
        displayName = "IP отправителя",
        dataType = IpfixDataType.IPV4_ADDRESS,
        role = InfoElementRole.KEY,
        isSystem = true
    )

    val dstIp = InfoElement(
        id = 2,
        enterpriseId = 0,
        elementId = 12,
        fieldName = "dst_ip",
        displayName = "IP получателя",
        dataType = IpfixDataType.IPV4_ADDRESS,
        role = InfoElementRole.KEY,
        isSystem = true
    )

    val bytes = InfoElement(
        id = 3,
        enterpriseId = 0,
        elementId = 1,
        fieldName = "bytes",
        displayName = "Трафик",
        dataType = IpfixDataType.UNSIGNED64,
        role = InfoElementRole.METRIC,
        isSystem = true
    )

    val ciscoAppName = InfoElement(
        id = 4,
        enterpriseId = 9,
        elementId = 12234,
        fieldName = "cisco_app_name",
        displayName = "Имя приложения",
        dataType = IpfixDataType.STRING,
        role = InfoElementRole.KEY,
        isSystem = false
    )

    val elements: List<InfoElement> = listOf(srcIp, dstIp, bytes, ciscoAppName)
}
