package com.kazu.ggufchat.domain.runner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenerationTimerTest {
    @Test
    fun excludesPromptTimeAndCountsTokensEvenWhenTextIsIncomplete() {
        val timer = GenerationTimer(100_000_000)
        assertNull(timer.metrics())
        timer.recordToken(350_000_000)
        assertNull(timer.metrics()!!.tokensPerSecond)
        timer.recordToken(400_000_000)
        timer.recordToken(450_000_000)
        val metrics = timer.metrics()!!
        assertEquals(250L, metrics.timeToFirstTokenMs)
        assertEquals(3, metrics.generatedTokenCount)
        assertEquals(20f, metrics.tokensPerSecond!!, 0.001f)
    }
}
