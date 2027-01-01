package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import com.example.viewmodel.AppScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Murir Tin", appName)
  }

  @Test
  fun `test viewModel initialization`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = AppViewModel(application)
    assertNotNull(viewModel)
    assertNull(viewModel.currentUser.value)
    viewModel.setGuestPassenger()
    assertEquals("guest", viewModel.currentUser.value?.id)
    viewModel.navigateTo(AppScreen.AdminDashboardView)
    assertEquals(AppScreen.PassengerHome, viewModel.currentScreen.value)
    viewModel.logout()
    assertNull(viewModel.currentUser.value)
  }
}
