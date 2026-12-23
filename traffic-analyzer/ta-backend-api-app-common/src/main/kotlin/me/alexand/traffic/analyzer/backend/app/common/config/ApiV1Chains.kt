package me.alexand.traffic.analyzer.backend.app.common.config

import me.alexand.traffic.analyzer.backend.biz.handler.HandlerChain

data class InfoElementChains(
    val list: HandlerChain,
    val create: HandlerChain,
    val update: HandlerChain,
    val delete: HandlerChain
)

data class SensorChains(
    val list: HandlerChain,
    val get: HandlerChain,
    val update: HandlerChain,
    val delete: HandlerChain,
    val heartbeat: HandlerChain
)

data class TemplateChains(
    val list: HandlerChain,
    val save: HandlerChain
)

data class ReportChains(
    val query: HandlerChain
)

data class ApiV1Chains(
    val infoElements: InfoElementChains,
    val sensors: SensorChains,
    val templates: TemplateChains,
    val reports: ReportChains
)
