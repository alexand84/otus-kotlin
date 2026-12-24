package me.alexand.traffic.analyzer.backend.stubs.sensor

import me.alexand.traffic.analyzer.backend.biz.handler.handlerChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.SensorStubs
import me.alexand.traffic.analyzer.common.context.sensor
import me.alexand.traffic.analyzer.common.context.sensorId
import me.alexand.traffic.analyzer.common.context.sensorUpdate
import me.alexand.traffic.analyzer.common.context.sensors

/**
 * Заглушки цепочек обработчиков справочника сенсоров.
 *
 * @author Alexander Sidorov
 */
val sensorListStubChain = handlerChain {
    step {
        sensors = SensorStubs.sensors
    }
}

val sensorGetStubChain = handlerChain {
    step {
        sensor = SensorStubs.coreSensor.copy(id = sensorId)
    }
}

val sensorUpdateStubChain = handlerChain {
    step {
        val update = requireNotNull(sensorUpdate) {
            "Не заданы данные для обновления сенсора"
        }
        sensor = SensorStubs.coreSensor.copy(id = sensorId, name = update.name)
    }
}

val sensorDeleteStubChain = handlerChain {
    step {
        // TODO: проверить существование сенсора и удалить его
    }
}

val sensorHeartbeatStubChain = handlerChain {
    step {
        // TODO: зарегистрировать сенсоры по exporterIp/домену и обновить статистику
    }
}
