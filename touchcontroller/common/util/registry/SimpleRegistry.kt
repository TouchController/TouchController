/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.util.registry

open class SimpleRegistry<T> : MutableRegistry<T> {
    private val idToValue = mutableMapOf<String, T>()
    private val valueToId = mutableMapOf<T, String>()

    override val size: Int
        get() = idToValue.size

    override val keys
        get() = idToValue.keys

    override val values
        get() = valueToId.keys

    override val entries: Set<Map.Entry<String, T>>
        get() = idToValue.entries

    override fun isEmpty() = idToValue.isEmpty()

    override fun containsKey(key: String) = idToValue.containsKey(key)

    override fun containsValue(value: T) = valueToId.containsKey(value)

    override fun register(
        id: String,
        value: T,
    ): MutableRegistry<T> = also {
        if (id in idToValue) {
            throw IllegalArgumentException("ID $id is already registered")
        }
        if (value in valueToId) {
            throw IllegalArgumentException("Value $value is already registered")
        }
        idToValue[id] = value
        valueToId[value] = id
    }

    override fun get(key: String): T? = idToValue[key]

    override fun getKey(value: T): String? = valueToId[value]
}
