package com.github.gustavlindberg99.androidsuspendutils

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Semaphore

/**
 * Runs the given action on each element of the collection concurrently. Returns when all actions have finished.
 *
 * @param context   The context to run the action in.
 * @param limit     The maximum number of actions to run concurrently. Can be useful for large collections to avoid out of memory errors.
 * @param action    The action to run on each element.
 *
 * @throws Exception If an exception is thrown while running the action. The action will still be run on the remaining elements.
 */
public suspend fun <T> Iterable<T>.concurrentForEach(
    context: LifecycleOwner,
    limit: Int = Int.MAX_VALUE,
    action: suspend (T) -> Unit
) {
    val semaphore = Semaphore(limit)
    val promises = mutableSetOf<Deferred<Exception?>>()
    for (element in this) {
        // Wait for an available slot if the limit is reached
        semaphore.acquire()

        val promise = context.lifecycleScope.async {
            try {
                action(element)
                return@async null
            }
            catch (e: Exception) {
                return@async e
            }
            finally {
                semaphore.release()
            }
        }
        promises.add(promise)
    }
    val errors = promises.awaitAll().filterNotNull()
    val error = errors.firstOrNull()
    if (error != null) {
        throw error
    }
}

/**
 * Similar to `sortedBy`, but allows the callback to be a suspend function.
 *
 * @param callback  A callback returning the value to sort by.
 *
 * @return The sorted list.
 */
public suspend fun <T, R : Comparable<R>> Iterable<T>.sortedByAsync(callback: suspend (T) -> R?): List<T> {
    return this.map { it to callback(it) }.sortedBy { it.second }.map { it.first }
}