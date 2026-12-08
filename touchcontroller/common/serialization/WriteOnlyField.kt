/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.JConverter
import com.ubertob.kondor.json.JField
import com.ubertob.kondor.json.JFieldMaybe

private val failBinder: (Any?) -> Nothing = {
    throw UnsupportedOperationException("Can't serialize this field")
}

fun <T: Any, PT : Any> writeOnlyField(converter: JConverter<T>) = JField<T, PT>(failBinder, converter)
fun <T, PT : Any> writeOnlyFieldMaybe(converter: JConverter<T>) = JFieldMaybe<T, PT>(failBinder, converter)
