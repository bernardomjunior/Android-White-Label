package com.bernardo.whitelabel.core.common.logging

import co.touchlab.kermit.Logger

/**
 * [AppLogger] backed by Kermit (multiplatform: Logcat on Android, console on Desktop).
 */
class KermitAppLogger(private val logger: Logger = Logger) : AppLogger {
    override fun debug(tag: String, message: String) {
        logger.d(tag = tag) { message }
    }

    override fun info(tag: String, message: String) {
        logger.i(tag = tag) { message }
    }

    override fun warn(tag: String, message: String, throwable: Throwable?) {
        logger.w(throwable = throwable, tag = tag) { message }
    }

    override fun error(tag: String, message: String, throwable: Throwable?) {
        logger.e(throwable = throwable, tag = tag) { message }
    }
}
