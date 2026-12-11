package com.foldscreen.toggle

/**
 * Talks to Android's device-state service through the `cmd device_state`
 * shell command, the same route Fold Switcher's "user mode" uses.
 *
 * The device state decides which screen is on: CLOSED -> outer screen,
 * OPENED / HALF_OPENED -> inner screen. Requesting a state overrides what
 * the hinge sensor says; `reset` hands control back to the hinge.
 */
object DeviceStates {
    private val STATE_PATTERN = Regex("""DeviceState\{identifier=(\d+), name='([^']+)'""")

    // Fallback ids are the usual Pixel Fold values.
    private const val DEFAULT_CLOSED = 0
    private const val DEFAULT_OPENED = 2

    class Ids(val closed: Int, val opened: Int)

    val ids: Ids by lazy { findIds() }

    fun current(): Int = run("cmd device_state print-state").trim().toInt()

    fun request(state: Int) {
        run("cmd device_state state $state")
    }

    fun reset() {
        run("cmd device_state state reset")
    }

    fun isOuterScreen(): Boolean = current() == ids.closed

    /** Switches to the other screen and returns true if the outer screen is now on. */
    fun toggle(): Boolean {
        val wantOuter = !isOuterScreen()
        // Always drop any earlier override first, so folding or unfolding the
        // phone later behaves normally again.
        reset()
        if (waitFor(wantOuter)) return wantOuter
        // The hinge does not match the wanted screen: force it.
        request(if (wantOuter) ids.closed else ids.opened)
        waitFor(wantOuter)
        return isOuterScreen()
    }

    // Polls briefly, because the state change is applied asynchronously
    private fun waitFor(outer: Boolean, timeoutMs: Long = 600): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (isOuterScreen() == outer) return true
            Thread.sleep(50)
        }
        return isOuterScreen() == outer
    }

    private fun findIds(): Ids {
        val states = STATE_PATTERN.findAll(run("cmd device_state print-states"))
            .map { it.groupValues[2].uppercase() to it.groupValues[1].toInt() }
            .toList()
        val closed = states.firstOrNull { (name, _) -> name == "CLOSED" || name == "FOLDED" }
        val opened = states.firstOrNull { (name, _) -> name == "OPENED" || name == "UNFOLDED" }
        return Ids(closed?.second ?: DEFAULT_CLOSED, opened?.second ?: DEFAULT_OPENED)
    }

    // Runs a shell command as this app and returns its output; throws on failure
    private fun run(command: String): String {
        val process = ProcessBuilder("sh", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val exitCode = process.waitFor()
        if (exitCode != 0 || output.contains("Exception") || output.startsWith("Error")) {
            throw IllegalStateException(output.trim().ifEmpty { "exit code $exitCode" })
        }
        return output
    }
}
