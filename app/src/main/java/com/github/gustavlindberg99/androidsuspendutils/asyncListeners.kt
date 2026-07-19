package com.github.gustavlindberg99.androidsuspendutils

import android.content.Context
import android.content.ContextWrapper
import android.text.Editable
import android.view.View
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope

/**
 * Finds the ComponentActivity from a context, unwrapping it if necessary.
 */
private fun Context.findComponentActivity(): ComponentActivity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is ComponentActivity) return context
        context = context.baseContext
    }
    return null
}

/**
 * Similar to `View.setOnClickListener`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param listener          The callback that will run.
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun View.setOnClickListenerAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (View) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.setOnClickListener { view ->
        context.lifecycleScope.launch { listener(view) }
    }
}

/**
 * Similar to `View.setLongOnClickListener`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param listener          The callback that will run.
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun View.setOnLongClickListenerAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (View) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.setOnLongClickListener { view ->
        context.lifecycleScope.launch { listener(view) }
        return@setOnLongClickListener true
    }
}

/**
 * Similar to `TextView.doAfterTextChanged`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param listener          The callback that will run.
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun TextView.doAfterTextChangedAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (Editable?) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.doAfterTextChanged { text ->
        context.lifecycleScope.launch { listener(text) }
    }
}