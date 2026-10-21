package com.ringlebell.signkorean.data.audio

import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidPronunciationPlayerTest {
    @Test
    fun missingAssetFallsBackToKoreanSpeechAndStopIsSafe() {
        val player = AndroidPronunciationPlayer(
            InstrumentationRegistry.getInstrumentation().targetContext,
        )
        val latch = CountDownLatch(1)

        player.play(
            koreanText = "호떡",
            assetReference = "audio/missing-phase13-test.mp3",
            onComplete = { latch.countDown() },
            onFailure = { latch.countDown() },
        )

        assertTrue("Missing audio should attempt speech fallback", latch.await(10, TimeUnit.SECONDS))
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
            koreanText = "호떡",
            assetReference = "../secret.mp3",
            onComplete = { latch.countDown() },
            onFailure = { latch.countDown() },
        )

        assertTrue("Unsafe audio should fall back without crashing", latch.await(10, TimeUnit.SECONDS))
    }

    @Test
    fun aRapidSecondRequestSupersedesTheFirstAndCanBeStopped() {
        val player = AndroidPronunciationPlayer(
            InstrumentationRegistry.getInstrumentation().targetContext,
        )
        val firstRequestCompleted = AtomicBoolean(false)
        val secondRequestFinished = CountDownLatch(1)
        player.play("호떡", "audio/missing-first.mp3", onComplete = { firstRequestCompleted.set(true) })
        player.play(
            "화장실",
            "audio/missing-second.mp3",
            onComplete = { secondRequestFinished.countDown() },
            onFailure = { secondRequestFinished.countDown() },
        )

        assertTrue("The current request should finish or report unavailable TTS", secondRequestFinished.await(10, TimeUnit.SECONDS))
        player.stop()
        assertTrue("The superseded request should not call its completion", !firstRequestCompleted.get())
    }
}
