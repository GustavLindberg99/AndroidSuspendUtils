package com.github.gustavlindberg99.androidsuspendutils

import androidx.lifecycle.testing.TestLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ThisPreservingOverloadsTest {
    private val _testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(_testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testFlow() = runTest {
        val flow = flow {
            it.emit(1)
            it.emit(2)
            it.emit(3)
        }
        val result = flow.toList()
        assertEquals(listOf(1, 2, 3), result)
    }

    @Test
    fun testChannelFlow() = runTest {
        val context = TestLifecycleOwner()
        val flow = channelFlow {
            listOf(1, 2, 3).concurrentForEach(context) { value ->
                it.send(value)
            }
        }
        val result = flow.toSet()
        assertEquals(setOf(1, 2, 3), result)
    }
}