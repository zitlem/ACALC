package com.acalc.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import com.acalc.ui.AcalcTheme
import com.acalc.ui.PHONE_QUALIFIERS
import com.acalc.ui.assertShows
import com.acalc.ui.clearAppPreferences
import com.acalc.ui.tap
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A blank field has only cursor offset 0, so tapping it never produces a selection change. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = PHONE_QUALIFIERS)
class ConverterBlankFieldTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() {
        clearAppPreferences()
        compose.setContent {
            AcalcTheme(dynamicColor = false) { ConverterScreen() }
        }
    }

    @Test
    fun `tapping a blank field selects its row`() {
        val inch = compose.onAllNodes(hasSetTextAction())[2]
        inch.performTouchInput { click(Offset(centerX, centerY)) }
        compose.waitForIdle()
        inch.assertIsFocused()

        compose.tap("2")
        compose.assertShows("50.8")   // 2 in = 50.8 mm
    }
}
