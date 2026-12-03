package com.dogapp

import android.graphics.Bitmap
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dogapp.model.AppDatabase
import com.dogapp.model.CitaEntity
import com.dogapp.view.MainActivity
import com.dogapp.viewmodel.SessionViewModel
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

/** Exercises real Room and screens. Auth is bypassed ONLY in test code, never in the APK. */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    private fun screenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        Thread.sleep(700) // Let RecyclerView and window transition frames finish before capture.
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
        val file = File(instrumentation.targetContext.getExternalFilesDir(null), "$name.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    @Test
    fun loginAndAuthenticatedEditDeleteFlow() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.databaseBuilder(context, AppDatabase::class.java, "dogapp.db").build()
        val id =
            db.citas()
                .insert(
                    CitaEntity(
                        nombre = "Luna",
                        raza = "akita",
                        propietario = "Ana Torres",
                        telefono = "3001234567",
                        sintoma = "No come",
                        imagenUrl = "https://images.dog.ceo/breeds/akita/akita_inu_blanc.jpg",
                    )
                )
        db.close()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            onView(withId(R.id.fingerprint)).check(matches(isDisplayed()))
            screenshot("01-login")
            scenario.onActivity { activity ->
                ViewModelProvider(activity)[SessionViewModel::class.java].authenticated = true
                (activity.supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment)
                    .navController
                    .navigate(R.id.login_to_home)
            }
            // Wait for the Room Flow to deliver on the main thread.
            waitUntil { onView(withText("Luna")).check(matches(isDisplayed())) }
            screenshot("02-agenda")
            onView(withText("Luna")).perform(click())
            waitUntil { onView(withId(R.id.owner)).check(matches(withText("Ana Torres"))) }
            screenshot("03-detalle")
            onView(withId(R.id.edit)).perform(click())
            waitUntil { onView(withId(R.id.name)).check(matches(withText("Luna"))) }
            onView(withId(R.id.name))
                .perform(
                    replaceText("Luna II"),
                    androidx.test.espresso.action.ViewActions.closeSoftKeyboard(),
                )
            scenario.recreate()
            onView(withId(R.id.name)).check(matches(withText("Luna II")))
            screenshot("04-editar")
            onView(withId(R.id.save)).perform(scrollTo(), click())
            waitUntil { onView(withId(R.id.add)).check(matches(isDisplayed())) }
            onView(withId(R.id.list))
                .perform(
                    object : androidx.test.espresso.ViewAction {
                        override fun getConstraints() =
                            isAssignableFrom(androidx.recyclerview.widget.RecyclerView::class.java)

                        override fun getDescription() =
                            "Wait for the appointment list layout and item animations"

                        override fun perform(
                            controller: androidx.test.espresso.UiController,
                            view: android.view.View,
                        ) {
                            val list = view as androidx.recyclerview.widget.RecyclerView
                            controller.loopMainThreadUntilIdle()
                            val deadline = System.currentTimeMillis() + 5000
                            do {
                                controller.loopMainThreadForAtLeast(100)
                            } while (
                                (list.isComputingLayout || list.itemAnimator?.isRunning == true) &&
                                    System.currentTimeMillis() < deadline
                            )
                        }
                    }
                )
            onView(withText("Luna II")).perform(click())
            waitUntil { onView(withId(R.id.owner)).check(matches(withText("Ana Torres"))) }
            onView(withId(R.id.delete)).perform(click())
            waitUntil { onView(withId(R.id.add)).check(matches(isDisplayed())) }
            onView(withId(R.id.add)).perform(click())
            onView(withId(R.id.save)).check(matches(isNotEnabled()))
            screenshot("05-nueva-cita")
            onView(withId(R.id.name)).perform(replaceText("Nala"))
            onView(withId(R.id.breed)).perform(replaceText("Akita"))
            onView(withId(R.id.owner)).perform(replaceText("Ana Torres"))
            onView(withId(R.id.phone))
                .perform(
                    replaceText("3001234567"),
                    androidx.test.espresso.action.ViewActions.closeSoftKeyboard(),
                )
            onView(withId(R.id.save)).perform(scrollTo(), click())
            onView(withText("Selecciona un síntoma")).check(matches(isDisplayed()))
            androidx.test.espresso.Espresso.pressBack()
            onView(withId(R.id.add)).check(matches(isDisplayed()))
        }
        val verify = Room.databaseBuilder(context, AppDatabase::class.java, "dogapp.db").build()
        org.junit.Assert.assertNull(verify.citas().get(id))
        verify.close()
    }

    private fun waitUntil(check: () -> Unit) {
        val deadline = System.currentTimeMillis() + 10000
        var last: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                check()
                return
            } catch (e: AssertionError) {
                last = e
            } catch (e: androidx.test.espresso.NoMatchingViewException) {
                last = e
            }
            Thread.sleep(100)
        }
        throw AssertionError("Screen did not reach expected state", last)
    }
}
