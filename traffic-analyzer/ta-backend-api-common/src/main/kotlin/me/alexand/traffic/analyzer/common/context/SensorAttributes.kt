package me.alexand.traffic.analyzer.common.context

import me.alexand.traffic.analyzer.common.models.sensors.Sensor
import me.alexand.traffic.analyzer.common.models.sensors.SensorAction
import me.alexand.traffic.analyzer.common.models.sensors.SensorFilter
import me.alexand.traffic.analyzer.common.models.sensors.SensorHeartbeat
import me.alexand.traffic.analyzer.common.models.sensors.SensorUpdate
import java.util.*

/**
 * Атрибуты контекста для сценариев работы с сенсорами.
 *
 * @author Alexander Sidorov
 */
var HandlerContext.sensorAction: SensorAction? by OptionalAttribute()

var HandlerContext.sensorId: UUID by RequiredAttribute()

var HandlerContext.sensorUpdate: SensorUpdate? by OptionalAttribute()

var HandlerContext.sensorHeartbeats: List<SensorHeartbeat>? by OptionalAttribute()

var HandlerContext.sensor: Sensor? by OptionalAttribute()

var HandlerContext.sensorFilter: SensorFilter? by OptionalAttribute()

var HandlerContext.sensors: List<Sensor>? by OptionalAttribute()
