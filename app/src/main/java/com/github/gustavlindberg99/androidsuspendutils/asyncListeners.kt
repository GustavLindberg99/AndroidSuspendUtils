package com.github.gustavlindberg99.androidsuspendutils

import android.content.Context
import android.content.ContextWrapper
import android.text.Editable
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.Spinner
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
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 * @param listener          The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a [ComponentActivity] and [lifecycleOwner] is not specified.
 */
public fun View.setOnClickListenerAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (View) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("lifecycleOwner must be specified unless the view is inside a ComponentActivity")
    this.setOnClickListener { view ->
        context.lifecycleScope.launch { listener(view) }
    }
}

/**
 * Similar to `View.setLongOnClickListener`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 * @param listener          The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a [ComponentActivity] and [lifecycleOwner] is not specified.
 */
public fun View.setOnLongClickListenerAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (View) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("lifecycleOwner must be specified unless the view is inside a ComponentActivity")
    this.setOnLongClickListener { view ->
        context.lifecycleScope.launch { listener(view) }
        return@setOnLongClickListener true
    }
}

/**
 * Similar to `TextView.doAfterTextChanged`, but allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 * @param listener          The callback that will run.
 *
 * @throws IllegalArgumentException If the view is not inside a [ComponentActivity] and [lifecycleOwner] is not specified.
 */
public fun TextView.doAfterTextChangedAsync(
    lifecycleOwner: LifecycleOwner? = null,
    listener: suspend (Editable?) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("lifecycleOwner must be specified unless the view is inside a ComponentActivity")
    this.doAfterTextChanged { text ->
        context.lifecycleScope.launch { listener(text) }
    }
}

/**
 * Similar to `Spinner.setOnItemSelectedListener`, but with lambdas instead of interfaces, and allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created. If null, uses the activity that the view is inside.
 * @param onNothingSelected The callback that will run when nothing is selected.
 * @param onItemSelected    The callback that will run when an item is selected.
 *
 * @throws IllegalArgumentException If the view is not inside a [ComponentActivity] and [lifecycleOwner] is not specified.
 */
public fun Spinner.setOnItemSelectedAsync(
    lifecycleOwner: LifecycleOwner? = null,
    onNothingSelected: suspend (AdapterView<*>) -> Unit = {},
    onItemSelected: suspend (AdapterView<*>, View?, Int, Long) -> Unit
) {
    val context = lifecycleOwner
        ?: this.context.findComponentActivity()
        ?: throw IllegalArgumentException("lifecycleOwner must be specified unless the view is inside a ComponentActivity")
    this.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        public override fun onItemSelected(
            parent: AdapterView<*>,
            view: View?,
            position: Int,
            id: Long
        ) {
            context.lifecycleScope.launch { onItemSelected(parent, view, position, id) }
        }

        public override fun onNothingSelected(parent: AdapterView<*>) {
            context.lifecycleScope.launch { onNothingSelected(parent) }
        }
    }
}

/**
 * Similar to `Spinner.setOnItemSelectedListener`, but with lambdas instead of interfaces, and allows the lambda parameter to be a suspend function, and starts a new coroutine for it when the view is clicked.
 *
 * @param lifecycleOwner    The lifecycle owner of the coroutine that will be created.
 * @param listener          The callback that will run.
 */
public fun MenuItem.setOnMenuItemClickListenerAsync(
    lifecycleOwner: LifecycleOwner,
    listener: suspend (MenuItem) -> Unit
){
    this.setOnMenuItemClickListener { menuItem ->
        lifecycleOwner.lifecycleScope.launch { listener(menuItem) }
        return@setOnMenuItemClickListener true
    }
}