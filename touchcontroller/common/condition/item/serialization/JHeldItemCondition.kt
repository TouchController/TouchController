/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.item.serialization

import com.ubertob.kondor.json.JFieldMaybe
import com.ubertob.kondor.json.JObj
import com.ubertob.kondor.json.jsonnode.FieldsValues
import com.ubertob.kondor.json.jsonnode.NodePath
import top.fifthlight.touchcontroller.common.condition.item.MainHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.OffHandItemCondition
import top.fifthlight.touchcontroller.common.config.item.ItemList
import top.fifthlight.touchcontroller.common.config.item.serialization.JItemList

object JMainHandItemCondition : JObj<MainHandItemCondition>() {
    private val items by JFieldMaybe(MainHandItemCondition::items, JItemList)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = MainHandItemCondition(items = +items ?: ItemList())
}

object JOffHandItemCondition : JObj<OffHandItemCondition>() {
    private val items by JFieldMaybe(OffHandItemCondition::items, JItemList)

    override fun FieldsValues.deserializeOrThrow(path: NodePath) = OffHandItemCondition(items = +items ?: ItemList())
}
