package me.alexand.traffic.analyzer.backend.stubs.sensor

import me.alexand.traffic.analyzer.common.models.sensors.Sensor
import java.time.Instant
import java.util.UUID

/**
 * Заглушечные модели справочника сенсоров.
 *
 * @author Alexander Sidorov
 */
object SensorStubs {

    val coreSensor = Sensor(
        id = UUID.fromString("11111111-1111-1111-1111-111111111111"),
        name = "Core-Router-MSK",
        currentIp = "10.255.255.1",
        observationDomainId = 1001,
        firstSeenAt = Instant.parse("2026-01-01T10:00:00Z"),
        lastSeenAt = Instant.parse("2026-01-01T12:00:00Z"),
        packetsReceived = 1_450_230,
        isArchived = false
    )

    val testSensor = Sensor(
        id = UUID.fromString("22222222-2222-2222-2222-222222222222"),
        name = "Linux-Test-Agent",
        currentIp = "192.168.1.100",
        observationDomainId = 0,
        firstSeenAt = Instant.parse("2026-01-02T09:00:00Z"),
        lastSeenAt = null,
        packetsReceived = 14_820,
        isArchived = false
    )

    val sensors: List<Sensor> = listOf(coreSensor, testSensor)
}
