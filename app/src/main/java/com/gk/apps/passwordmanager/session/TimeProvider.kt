package com.gk.apps.passwordmanager.session

interface TimeProvider {
    fun getMonotonicTimeMillis(): Long
}

class SystemTimeProvider : TimeProvider {
    override fun getMonotonicTimeMillis(): Long = System.currentTimeMillis()
}

class TestTimeProvider(
    private var currentTime: Long = 1_000_000L
) : TimeProvider {
    override fun getMonotonicTimeMillis(): Long = currentTime

    fun advanceTimeBy(millis: Long) {
        currentTime += millis
    }

    fun setTime(timeMillis: Long) {
        currentTime = timeMillis
    }
}
