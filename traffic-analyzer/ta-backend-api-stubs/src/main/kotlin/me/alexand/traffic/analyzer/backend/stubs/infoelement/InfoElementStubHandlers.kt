package me.alexand.traffic.analyzer.backend.stubs.infoelement

import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.InfoElementStubs
import me.alexand.traffic.analyzer.common.context.infoElement
import me.alexand.traffic.analyzer.common.context.infoElementCreate
import me.alexand.traffic.analyzer.common.context.infoElementId
import me.alexand.traffic.analyzer.common.context.infoElementUpdate
import me.alexand.traffic.analyzer.common.context.infoElements
import me.alexand.traffic.analyzer.common.models.infoelements.InfoElement

/**
 * Заглушки цепочек обработчиков справочника информационных элементов.
 *
 * @author Alexander Sidorov
 */
val infoElementListStubChain = handlerChain {
    step {
        infoElements = InfoElementStubs.elements
    }
}

val infoElementCreateStubChain = handlerChain {
    step {
        val create = requireNotNull(infoElementCreate) {
            "Не заданы данные для создания информационного элемента"
        }
        infoElement = InfoElement(
            id = InfoElementStubs.CREATED_ID,
            enterpriseId = create.enterpriseId,
            elementId = create.elementId,
            fieldName = create.fieldName,
            displayName = create.displayName,
            dataType = create.dataType,
            role = create.role,
            isSystem = false
        )
    }
}

val infoElementUpdateStubChain = handlerChain {
    step {
        val update = requireNotNull(infoElementUpdate) {
            "Не заданы данные для обновления информационного элемента"
        }
        val base = InfoElementStubs.ciscoAppName
        infoElement = base.copy(
            id = infoElementId,
            displayName = update.displayName ?: base.displayName,
            dataType = update.dataType ?: base.dataType,
            role = update.role ?: base.role
        )
    }
}

val infoElementDeleteStubChain = handlerChain {
    step {
        // TODO: проверить существование и системность элемента, затем удалить
    }
}
