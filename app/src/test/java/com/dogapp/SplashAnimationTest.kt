package com.dogapp

import com.dogapp.ui.SplashFragment
import com.google.gson.JsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplashAnimationTest {
    @Test
    fun `splash delay is 5 seconds and lottie animation json is valid`() {
        assertEquals(5_000L, SplashFragment.SPLASH_DURATION.inWholeMilliseconds)
        val rawFile =
            listOf(
                    File("src/main/res/raw/dog_splash.json"),
                    File("app/src/main/res/raw/dog_splash.json"),
                )
                .first { it.exists() }
        val root = JsonParser.parseString(rawFile.readText()).asJsonObject
        assertEquals("5.7.4", root.get("v").asString)
        assertTrue(root.getAsJsonArray("layers").size() >= 1)
    }
}
