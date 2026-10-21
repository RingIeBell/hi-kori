package com.ringlebell.signkorean.data.audio

import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidPronunciationPlayerTest {
    @Test
    fun missingAssetReportsFailureAndStopIsSafe() {
        val player = AndroidPronunciationPlayer(
            InstrumentationRegistry.getInstrumentation().targetContext,
        )
        val latch = CountDownLatch(1)

        player.play(
            assetReference = "audio/missing-phase13-test.mp3",
            onFailure = { latch.countDown() },
        )

        assertTrue("Missing audio should report a playback failure", latch.await(2, TimeUnit.SECONDS))
        player.stop()
        player.stop()
    }

    @Test
    fun rejectsAssetPathTraversalThroughFailureCallback() {
        val player = AndroidPronunciationPlayer(
            InstrumentationRegistry.getInstrumentation().targetContext,
        )
        val latch = CountDownLatch(1)

        player.play(
            assetReference = "../secret.mp3",
            onFailure = { latch.countDown() },
        )

        assertTrue("Unsafe asset paths should fail", latch.await(2, TimeUnit.SECONDS))
    }
}
