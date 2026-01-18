package com.github.timetracker

import android.util.Log

object TimeTracker {

    private val startTimes = mutableMapOf<String, Long>()
    private val durations = mutableMapOf<String, Long>()

    var isEnabled: Boolean = true

    var logger: ((String, String) -> Unit)? = { tag, message ->
        Log.d(tag, message)
    }

    fun start(tag: String) {
        if (!isEnabled) return
        startTimes[tag] = System.currentTimeMillis()
        logger?.invoke("TimeTracker", "Started timer for [$tag]")
    }

    fun stop(tag: String) {
        if (!isEnabled) return
        val startTime = startTimes[tag]
        if (startTime != null) {
            val duration = System.currentTimeMillis() - startTime
            durations[tag] = duration
            logger?.invoke("TimeTracker", "Stopped timer for [$tag], duration: ${duration}ms")
        } else {
            logger?.invoke("TimeTracker", "No start time found for tag: $tag")
        }
    }

    fun getDuration(tag: String): Long? {
        return if (isEnabled) durations[tag] else null
    }

    fun printAllDurations() {
        if (!isEnabled) return
        durations.forEach { (tag, duration) ->
            logger?.invoke("TimeTracker", "[$tag] took ${duration}ms")
        }
    }

    fun reset() {
        startTimes.clear()
        durations.clear()
        logger?.invoke("TimeTracker", "All timers cleared")
    }

    inline fun <T> measure(tag: String, block: () -> T): T {
        start(tag)
        val result = block()
        stop(tag)
        return result
    }

}