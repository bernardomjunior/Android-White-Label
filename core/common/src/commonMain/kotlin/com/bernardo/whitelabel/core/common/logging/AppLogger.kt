package com.bernardo.whitelabel.core.common.logging

/**
 * Logging contract used by all modules. Implementations decide where logs go,
 * so the logging library can be replaced without touching callers.
 */
interface AppLogger {
    fun debug(tag: String, message: String)
    fun info(tag: String, message: String)
    fun warn(tag: String, message: String, throwable: Throwable? = null)
    fun error(tag: String, message: String, throwable: Throwable? = null)
}
