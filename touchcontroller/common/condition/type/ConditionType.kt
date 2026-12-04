/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.type

import com.ubertob.kondor.json.JsonConverter
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import top.fifthlight.combine.core.data.Text
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import kotlin.reflect.KClass

data class ConditionType<C : Condition>(
    val clazz: KClass<C>,
    val name: Text?,
    val editor: ConditionEditor<C>,
    val converter: JsonConverter<C, JsonNodeObject>,
    val factory: (() -> C)?,
)

inline fun <reified C : Condition> ConditionType(
    editor: ConditionEditor<C>,
    name: Text?,
    converter: JsonConverter<C, JsonNodeObject>,
    noinline factory: (() -> C)? = null,
) = ConditionType(
    clazz = C::class,
    name = name,
    editor = editor,
    converter = converter,
    factory = factory,
)
