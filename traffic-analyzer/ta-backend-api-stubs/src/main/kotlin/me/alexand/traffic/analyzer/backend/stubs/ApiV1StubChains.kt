package me.alexand.traffic.analyzer.backend.stubs

import me.alexand.traffic.analyzer.backend.app.common.config.ApiV1Chains
import me.alexand.traffic.analyzer.backend.app.common.config.InfoElementChains
import me.alexand.traffic.analyzer.backend.app.common.config.ReportChains
import me.alexand.traffic.analyzer.backend.app.common.config.SensorChains
import me.alexand.traffic.analyzer.backend.app.common.config.TemplateChains
import me.alexand.traffic.analyzer.backend.stubs.infoelement.infoElementCreateStubChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.infoElementDeleteStubChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.infoElementListStubChain
import me.alexand.traffic.analyzer.backend.stubs.infoelement.infoElementUpdateStubChain
import me.alexand.traffic.analyzer.backend.stubs.report.reportQueryStubChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.sensorDeleteStubChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.sensorGetStubChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.sensorHeartbeatStubChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.sensorListStubChain
import me.alexand.traffic.analyzer.backend.stubs.sensor.sensorUpdateStubChain
import me.alexand.traffic.analyzer.backend.stubs.template.templateListStubChain
import me.alexand.traffic.analyzer.backend.stubs.template.templateSaveStubChain

/**
 * Конфигурация API v1 на заглушках.
 *
 * @author Alexander Sidorov
 */
fun stubApiV1Chains(): ApiV1Chains = ApiV1Chains(
    infoElements = InfoElementChains(
        list = infoElementListStubChain,
        create = infoElementCreateStubChain,
        update = infoElementUpdateStubChain,
        delete = infoElementDeleteStubChain
    ),
    sensors = SensorChains(
        list = sensorListStubChain,
        get = sensorGetStubChain,
        update = sensorUpdateStubChain,
        delete = sensorDeleteStubChain,
        heartbeat = sensorHeartbeatStubChain
    ),
    templates = TemplateChains(
        list = templateListStubChain,
        save = templateSaveStubChain
    ),
    reports = ReportChains(
        query = reportQueryStubChain
    )
)
