package com.acalc.ui.screens.cnc

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.Composable
import com.acalc.ui.AcalcTheme
import com.acalc.ui.PHONE_QUALIFIERS
import com.acalc.ui.assertDoesNotShow
import com.acalc.ui.assertShows
import com.acalc.ui.assertShowsContaining
import com.acalc.ui.enterText
import com.acalc.ui.tap
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = PHONE_QUALIFIERS)
class AuditCncRegressionTest {

    @get:Rule
    val compose = createComposeRule()

    private fun show(content: @Composable () -> Unit) =
        compose.setContent { AcalcTheme(dynamicColor = false) { content() } }

    @Test
    fun `a 7-8 inch shaft takes a 3-16 key`() {
        show { KeywayCalculator() }
        compose.enterText("Shaft diameter", "0.875")
        compose.assertShows("0.1875")
    }

    @Test
    fun `a 22mm shaft takes a 6x6 key`() {
        show { KeywayCalculator() }
        compose.tap("Metric (ISO 773)")
        compose.enterText("Shaft diameter", "22")
        compose.assertShows("6.00")
        compose.assertDoesNotShow("8.00")
    }

    @Test
    fun `quarter-20 class 2A pitch diameter matches ASME B1-1`() {
        show { ThreadCalculator() }
        compose.enterText("Major Diameter", "0.25")
        compose.enterText("TPI", "20")
        compose.assertShows("0.2164")   // published max
        compose.assertShows("0.2127")   // published min
    }

    @Test
    fun `M10x1-5 6g pitch diameter is close to ISO 965`() {
        show { ThreadCalculator() }
        compose.tap("Metric (pitch)")
        compose.enterText("Major Diameter", "10")
        compose.enterText("Pitch", "1.5")
        compose.assertShowsContaining("8.994")   // table: 8.994
        compose.assertShowsContaining("8.861")   // table: 8.862
    }

    @Test
    fun `the 1 inch UNF thread is 12 TPI`() {
        show { ThreadCalculator() }
        compose.tap("Chart")
        compose.tap("UNF")
        compose.assertShows("1\"-12")
    }

    @Test
    fun `editing a value after solving re-solves instead of erroring`() {
        show { SfmRpmCalculator() }
        compose.enterText("SFM", "100")
        compose.enterText("Diameter", "1")
        compose.tap("Solve")
        compose.assertShows("381.972")
        compose.enterText("SFM", "200")
        compose.tap("Solve")
        compose.assertShows("763.944")
    }
}
