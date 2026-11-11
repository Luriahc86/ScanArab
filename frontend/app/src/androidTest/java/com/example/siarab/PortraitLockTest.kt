package com.example.siarab

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PortraitLockTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun phoneStaysPortraitWhenSystemRotationChanges() {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        try {
            compose.runOnIdle {
                assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, compose.activity.requestedOrientation)
            }
            ui.executeShellCommand("wm user-rotation lock 1").close()
            compose.waitForIdle()
            compose.runOnIdle {
                assertEquals(Configuration.ORIENTATION_PORTRAIT, compose.activity.resources.configuration.orientation)
            }
        } finally {
            ui.executeShellCommand("wm user-rotation free").close()
        }
    }
}
