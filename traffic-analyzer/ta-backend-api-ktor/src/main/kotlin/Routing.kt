package me.alexand.traffic.analyzer.backend.app.ktor

import io.ktor.server.application.*
import io.ktor.server.routing.*
import me.alexand.traffic.analyzer.backend.app.common.config.AppConfig
import me.alexand.traffic.analyzer.backend.app.ktor.routes.infoElementV1Routes
import me.alexand.traffic.analyzer.backend.app.ktor.routes.reportV1Routes
import me.alexand.traffic.analyzer.backend.app.ktor.routes.sensorV1Routes
import me.alexand.traffic.analyzer.backend.app.ktor.routes.templateV1Routes

fun Application.configureRouting(config: AppConfig = defaultAppConfig()) {
    routing {
        route("/api/v1") {
            infoElementV1Routes(config)
            sensorV1Routes(config)
            templateV1Routes(config)
            reportV1Routes(config)
        }
    }
}
