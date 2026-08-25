package com.github.gustavlindberg99.androidsuspendutils

import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.testing.TestLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class IterableUtilsTest {
    private class TestException : Exception()

    private val _testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(_testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Helper function to convert an int to a string while making sure that suspend functions are supported.
     */
    @Suppress("RedundantSuspendModifier")
    private suspend fun intToString(value: Int): String {
        return value.toString()
    }

    @Test
    fun testConcurrentForEach() = runTest {
        val items = listOf(1, 2, 3)
        val results = mutableListOf<Int>()
        val context = TestLifecycleOwner()

        items.concurrentForEach(context) {
            results.add(it)
        }

        assertEquals(results.toSet(), items.toSet())
    }

    @Test
    fun testConcurrentForEachException() = runTest {
        val items = listOf(1, 2, 3)
        val results = mutableListOf<Int>()
        val context = TestLifecycleOwner()

        val exception = try {
            items.concurrentForEach(context) {
                if (it == 2) {
                    throw TestException()
                }
                results.add(it)
            }
            null
        }
        catch (e: TestException) {
            e
        }

        assertNotNull(exception)
        assertEquals(results.toSet(), setOf(1, 3))
    }

    @Test
    fun testConcurrentForEachLimit() = runBlocking {
        val items = listOf(1, 2, 3)
        val results = mutableListOf<Int>()
        val context = TestLifecycleOwner()

        context.lifecycleScope.launch {
            items.concurrentForEach(context, 2) {
                results.add(it)
                delay(10.seconds)
            }
        }

        // It didn't have time to add the last element yet
        assertEquals(results.toSet(), setOf(1, 2))
    }

    @Test
    fun testConcurrentForEachLimitFreed() = runBlocking {
        val items = listOf(1, 2, 3)
        val results = mutableListOf<Int>()
        val context = TestLifecycleOwner()

        context.lifecycleScope.launch {
            items.concurrentForEach(context, 2) {
                results.add(it)
                if (it == 1) {
                    delay(10.seconds)
                }
            }
        }

        // It will only block on item 1, item 2 will become ready immediately and item 3 will take its place
        assertEquals(results.toSet(), items.toSet())
    }

    @Test
    fun sortedByAsyncTest() = runBlocking {
        val values = listOf(10, 1, 2)
        val sortedValues = values.sortedByAsync { intToString(it) }
        assertEquals(sortedValues, listOf(1, 10, 2))
    }
}