/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.quickchat

import androidx.compose.runtime.Immutable

@Immutable
data class QuickChatItem(
    val text: String,
    val method: SendMethod = SendMethod.SEND_IMMEDIATELY,
) {
    enum class SendMethod {
        SEND_IMMEDIATELY,
        REPLACE,
        INSERT,
    }
}
