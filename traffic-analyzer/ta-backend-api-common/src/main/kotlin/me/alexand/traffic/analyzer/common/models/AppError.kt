package me.alexand.traffic.analyzer.common.models

/**
 * @author Alexander Sidorov
 */
data class AppError(val code: String, val message: String, val throwable: Throwable?)
