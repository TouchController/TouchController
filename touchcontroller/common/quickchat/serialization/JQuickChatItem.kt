/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.quickchat.serialization

import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.JString
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import com.ubertob.kondor.json.str
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem
import top.fifthlight.touchcontroller.common.serialization.enumByName

val JQuickChatItemSendMethod = enumByName<QuickChatItem.SendMethod> {
    "send_immediately" encodes QuickChatItem.SendMethod.SEND_IMMEDIATELY
    "replace" encodes QuickChatItem.SendMethod.REPLACE
    "insert" encodes QuickChatItem.SendMethod.INSERT
}

object JQuickChatItem : JObj<QuickChatItem>() {
    val text by str(JString, QuickChatItem::text)
    val method by JFieldMaybe(QuickChatItem::method, JQuickChatItemSendMethod)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = QuickChatItem(
        text = +text,
        method = (+method) ?: QuickChatItem.SendMethod.SEND_IMMEDIATELY,
    )
}
