/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.state

import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

fun <T : Any> Value<T>.asStateFlow(
    scope: CoroutineScope,
    initialValue: T,
): StateFlow<T> = callbackFlow {
    var cancellation: Cancellation? = null
    try {
        cancellation = subscribe {
            // State flow never reject values, so no problem here
            trySend(it)
        }
        awaitCancellation()
    } finally {
        cancellation?.cancel()
    }
}.stateIn(
    scope = scope,
    started = SharingStarted.WhileSubscribed(),
    initialValue = initialValue,
)
