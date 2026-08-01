package com.github.gustavlindberg99.androidsuspendutils

import android.R
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.longClick
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.anything
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AsyncListenersTest {
    public class TestActivity : AppCompatActivity()

    @Test
    fun testSetOnClickListenerAsync(
    ) = ActivityScenario.launch(TestActivity::class.java).use { scenario ->
        var clicked = false
        val viewId = View.generateViewId()
        scenario.onActivity { activity ->
            val view = View(activity)
            view.id = viewId
            activity.setContentView(view)
            view.setOnClickListenerAsync {
                clicked = true
            }
        }
        onView(withId(viewId)).perform(click())
        assertTrue(clicked)
    }

    @Test
    fun testSetOnLongClickListenerAsync(
    ) = ActivityScenario.launch(TestActivity::class.java).use { scenario ->
        var clicked = false
        val viewId = View.generateViewId()
        scenario.onActivity { activity ->
            val view = View(activity)
            view.id = viewId
            activity.setContentView(view)
            view.setOnLongClickListenerAsync {
                clicked = true
            }
        }
        onView(withId(viewId)).perform(longClick())
        assertTrue(clicked)
    }

    @Test
    fun testDoAfterTextChangedAsync(
    ) = ActivityScenario.launch(TestActivity::class.java).use { scenario ->
        var text: String? = null
        val viewId = View.generateViewId()
        scenario.onActivity { activity ->
            val view = EditText(activity)
            view.id = viewId
            activity.setContentView(view)
            view.doAfterTextChangedAsync {
                text = it?.toString()
            }
        }
        onView(withId(viewId)).perform(replaceText("test"))
        assertEquals(text, "test")
    }

    @Test
    fun testSetOnItemSelectedAsyncManualTrigger(
    ) = ActivityScenario.launch(TestActivity::class.java).use { scenario ->
        var selectedIndex: Int? = null
        val viewId = View.generateViewId()
        scenario.onActivity { activity ->
            val view = Spinner(activity)
            view.id = viewId
            view.adapter = ArrayAdapter(
                activity,
                R.layout.simple_spinner_item,
                arrayOf("foo", "bar", "baz")
            )
            activity.setContentView(view)
            view.setOnItemSelectedAsync { _, _, position, _ ->
                selectedIndex = position
            }
        }
        onView(withId(viewId)).perform(click())
        onData(anything()).atPosition(2).perform(click())
        assertEquals(selectedIndex, 2)
    }

    @Test
    fun testSetOnItemSelectedAsyncAutomaticTrigger(
    ) = ActivityScenario.launch(TestActivity::class.java).use { scenario ->
        var selectedIndex: Int? = null
        var nothingSelected = false
        val viewId = View.generateViewId()
        scenario.onActivity { activity ->
            val view = Spinner(activity)
            view.id = viewId
            activity.setContentView(view)
            view.setOnItemSelectedAsync(
                onItemSelected = { _, _, position, _ ->
                    selectedIndex = position
                },
                onNothingSelected = {
                    nothingSelected = true
                }
            )
        }

        // Expect onItemSelected to trigger when the first item is selected automatically
        scenario.onActivity { activity ->
            val view: Spinner = activity.findViewById(viewId)
            view.adapter = ArrayAdapter(
                activity,
                R.layout.simple_spinner_item,
                mutableListOf("foo", "bar", "baz")
            )
        }
        Espresso.onIdle()
        assertEquals(selectedIndex, 0)

        // Expect onNothingSelected to trigger when all the options disappear
        scenario.onActivity { activity ->
            val view: Spinner = activity.findViewById(viewId)
            (view.adapter as ArrayAdapter<*>).clear()
        }
        Espresso.onIdle()
        assertTrue(nothingSelected)
    }
}