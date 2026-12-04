/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.JStringRepresentable
import com.ubertob.kondor.json.jsonnode.JsonNodeArray
import com.ubertob.kondor.json.jsonnode.JsonNodeString
import com.ubertob.kondor.json.jsonnode.nodeObject
import com.ubertob.kondor.json.jsonnode.toNode
import java.util.*
import kotlin.enums.EnumEntries
import kotlin.enums.enumEntries

class EnumByNameBuilder<E : Enum<E>>(
    enumClass: Class<E>,
    private val enumEntries: EnumEntries<E>,
) {
    private val enumName = enumClass.simpleName
    private val byValue = EnumMap<E, String>(enumClass)
    private val byString = HashMap<String, E>()

    infix fun String.encodes(value: E) {
        val existingName = byValue.put(value, this)
        require(existingName == null) { "$enumName.$value is already bound with name $existingName" }
        val existingEnum = byString.put(this, value)
        require(existingEnum == null) { "$this is already bound with enum value $existingEnum" }
    }

    infix fun List<String>.encodes(value: E) {
        val primaryName = firstOrNull()
        requireNotNull(primaryName) { "No primary value for $enumName.$value" }
        val existingName = byValue.put(value, primaryName)
        require(existingName == null) { "$enumName.$value is already bound with name $existingName" }
        forEach { name ->
            val existingEnum = byString.put(name, value)
            require(existingEnum == null) { "$name is already bound with enum value $existingEnum" }
        }
    }

    fun build(): EnumByNameTable<E> {
        val missing = enumEntries.filterNot { it in byValue }
        require(missing.isEmpty()) { "Bad enum table for $enumName: missing entries $missing" }
        return EnumByNameTable(byValue.toMap(), byString.toMap())
    }
}

data class EnumByNameTable<E : Enum<E>>(
    val byValue: Map<E, String>,
    val byString: Map<String, E>,
)

fun <E : Enum<E>> mergeTables(vararg tables: EnumByNameTable<out E>): EnumByNameTable<E> {
    val byValue = mutableMapOf<E, String>()
    val byString = mutableMapOf<String, E>()
    for ((tableByValue, tableByName) in tables) {
        for ((value, name) in tableByValue) {
            val existingName = byValue.put(value, name)
            require(existingName == null) { "$value is already bound with name $existingName" }
        }
        for ((name, value) in tableByName) {
            val existingEnum = byString.put(name, value)
            require(existingEnum == null) { "$name is already bound with enum value $existingEnum" }
        }
    }
    return EnumByNameTable(
        byValue = byValue.toMap(),
        byString = byString.toMap(),
    )
}

class JEnumByName<E : Enum<E>>(
    val enumName: String,
    val table: EnumByNameTable<E>,
) : JStringRepresentable<E>() {
    override val cons: (String) -> E = { name ->
        table.byString[name] ?: error("Unknown $enumName value: $name")
    }

    override val render: (E) -> String = { value ->
        requireNotNull(table.byValue[value]) { "Unregistered $enumName value: $value" }
    }

    override fun schema() = if (table.byValue.isEmpty()) {
        nodeObject("type" toNode "string")
    } else {
        nodeObject(
            "type" toNode "string",
            "enum" to JsonNodeArray(table.byValue.values.map { JsonNodeString(it) }),
        )
    }
}

inline fun <reified E : Enum<E>> enumByName(
    crossinline builder: EnumByNameBuilder<E>.() -> Unit,
): JStringRepresentable<E> {
    val enumClass = E::class.java
    val enumName = enumClass.simpleName
    val table = EnumByNameBuilder(enumClass, enumEntries<E>()).apply(builder).build()
    return JEnumByName(
        enumName = enumName,
        table = table,
    )
}

fun <E : Enum<E>> mergeEnums(newName: String, vararg others: JEnumByName<out E>) = JEnumByName(
    enumName = newName,
    table = mergeTables(*others.map { it.table }.toTypedArray()),
)
