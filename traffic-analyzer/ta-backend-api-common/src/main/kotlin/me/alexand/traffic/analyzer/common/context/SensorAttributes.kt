package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.Sensor
import me.alexand.traffic.analyzer.common.models.SensorCreate
import me.alexand.traffic.analyzer.common.models.SensorFilter
import me.alexand.traffic.analyzer.common.models.SensorHeartbeat
import me.alexand.traffic.analyzer.common.models.SensorUpdate
import java.util.*

/**
 * Атрибуты контекста для сценариев работы с сенсорами.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.sensorId: UUID by RequiredAttribute()

var HandlerContext.sensorCreate: SensorCreate? by OptionalAttribute()

var HandlerContext.sensorUpdate: SensorUpdate? by OptionalAttribute()

var HandlerContext.sensorHeartbeats: List<SensorHeartbeat>? by OptionalAttribute()

var HandlerContext.sensor: Sensor? by OptionalAttribute()

var HandlerContext.sensorFilter: SensorFilter? by OptionalAttribute()

var HandlerContext.sensors: List<Sensor>? by OptionalAttribute()
