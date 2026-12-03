package ma.projet.soapclient

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import android.graphics.Bitmap
import org.hamcrest.Matchers.containsString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class CompteFlowTest {
    @get:Rule val activity = ActivityScenarioRule(MainActivity::class.java)

    private fun awaitStatus(expected: String) {
        val deadline = System.currentTimeMillis() + 20000
        var failure: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try { onView(withId(R.id.status)).check(matches(withText(containsString(expected)))); return }
            catch (e: AssertionError) { failure = e }
            Thread.sleep(200)
        }
        throw AssertionError("État attendu : $expected", failure)
    }
    private fun capture(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        val directory = File(instrumentation.targetContext.getExternalFilesDir(null), "screenshots")
        directory.mkdirs()
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(directory, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
    @Test fun listeAjoutSuppression() {
        awaitStatus("2 compte(s)")
        capture("01-liste.png")
        onView(withId(R.id.fabAdd)).perform(click())
        onView(withId(R.id.etSolde)).perform(typeText("450.75"), closeSoftKeyboard())
        onView(withId(R.id.radioEpargne)).perform(click())
        capture("02-ajout.png")
        onView(withText("Ajouter")).perform(click())
        awaitStatus("3 compte(s)")
        capture("03-apres-ajout.png")
        // Supprimer le premier compte : le test valide ensuite l'état renvoyé par SOAP.
        onView(withId(R.id.recyclerView)).perform(swipeDown())
        onView(withId(R.id.recyclerView)).perform(object : androidx.test.espresso.ViewAction {
            override fun getConstraints() = isAssignableFrom(androidx.recyclerview.widget.RecyclerView::class.java)
            override fun getDescription() = "Supprimer le premier compte visible"
            override fun perform(controller: androidx.test.espresso.UiController, view: android.view.View) {
                val list = view as androidx.recyclerview.widget.RecyclerView
                list.findViewHolderForAdapterPosition(0)!!.itemView.findViewById<android.view.View>(R.id.btnDelete).performClick()
                controller.loopMainThreadUntilIdle()
            }
        })
        capture("04-confirmation.png")
        onView(withId(android.R.id.button1)).perform(click())
        awaitStatus("2 compte(s)")
        capture("05-apres-suppression.png")
    }
}
