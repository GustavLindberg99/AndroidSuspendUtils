package com.github.gustavlindberg99.androidsuspendutils

import android.content.Context
import android.content.ContextWrapper
import android.text.Editable
import android.view.View
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.widget.doAfterTextChanged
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
 * @param l The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun View.setOnClickListenerAsync(l: suspend (View) -> Unit) {
    val context = this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.setOnClickListener { view ->
        context.lifecycleScope.launch { l(view) }
    }
}

/**
 * Similar to `View.setLongOnClickListener`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param l The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun View.setOnLongClickListenerAsync(l: suspend (View) -> Unit) {
    val context = this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.setOnLongClickListener { view ->
        context.lifecycleScope.launch { l(view) }
        return@setOnLongClickListener true
    }
}

/**
 * Similar to `TextView.doAfterTextChanged`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param l The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a ComponentActivity.
 */
public fun TextView.doAfterTextChangedAsync(l: suspend (Editable?) -> Unit) {
    val context = this.context.findComponentActivity()
        ?: throw IllegalArgumentException("setOnClickListenerAsync may only be called on a View inside a ComponentActivity")
    this.doAfterTextChanged { text ->
        context.lifecycleScope.launch { l(text) }
    }
}