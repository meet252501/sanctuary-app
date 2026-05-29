package com.aistudio.sanctuary.lkmzpq

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.aistudio.sanctuary.lkmzpq.ui.SanctuaryMainLayout
import com.aistudio.sanctuary.lkmzpq.ui.SanctuaryScreen
import com.aistudio.sanctuary.lkmzpq.ui.SanctuaryViewModel
import com.aistudio.sanctuary.lkmzpq.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Sanctuary", appName)
  }

  @Test
  fun testSanctuaryLayoutStartup() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SanctuaryViewModel(app)
    
    composeTestRule.setContent {
      MyApplicationTheme {
        SanctuaryMainLayout(viewModel = viewModel)
      }
    }
    
    composeTestRule.waitForIdle()
  }

  @Test
  fun testNavigateAllScreens() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = SanctuaryViewModel(app)
    
    composeTestRule.setContent {
      MyApplicationTheme {
        SanctuaryMainLayout(viewModel = viewModel)
      }
    }
    
    val screens = listOf(
      SanctuaryScreen.Onboarding,
      SanctuaryScreen.Home,
      SanctuaryScreen.Explore,
      SanctuaryScreen.Sleep,
      SanctuaryScreen.BreatheSession,
      SanctuaryScreen.Reminders,
      SanctuaryScreen.Settings
    )

    for (screen in screens) {
      viewModel.navigateTo(screen)
      composeTestRule.waitForIdle()
    }
  }
}
