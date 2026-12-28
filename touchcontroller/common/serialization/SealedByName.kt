/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.JSealed
import com.ubertob.kondor.json.ObjectNodeConverter
import com.ubertob.kondor.json.jsonnode.*
import kotlin.reflect.KClass

class SealedByNameEntry<T : Any>(
    val clazz: KClass<T>,
    val converter: ObjectNodeConverter<T>,
)

class SealedByNameBuilder<T : Any> {
    private val entries = mutableListOf<Registered<T>>()
    private val byName = HashMap<String, ObjectNodeConverter<out T>>()

    inline fun <reified X : T> subtype(converter: ObjectNodeConverter<X>) =
        SealedByNameEntry(X::class, converter)

    infix fun <X : T> String.encodes(entry: SealedByNameEntry<X>) {
        require(entries.none { it.clazz.java == entry.clazz.java }) {
            "${entry.clazz.simpleName} is already declared"
        }
        entries += Registered(entry.clazz, this)
        val existing = byName.put(this, entry.converter)
        require(existing == null) { "$this is already bound with converter $existing" }
    }

    infix fun <X : T> List<String>.encodes(entry: SealedByNameEntry<X>) {
        val primaryName = firstOrNull()
        requireNotNull(primaryName) { "No primary type name for ${entry.clazz.simpleName}" }
        require(entries.none { it.clazz.java == entry.clazz.java }) {
            "${entry.clazz.simpleName} is already declared"
        }
        entries += Registered(entry.clazz, primaryName)
        forEach { name ->
            val existing = byName.put(name, entry.converter)
            require(existing == null) { "$name is already bound with converter $existing" }
        }
    }

    internal fun build(): SealedByNameTable<T> {
        require(entries.isNotEmpty()) { "No sealed subtypes declared" }
        return SealedByNameTable(entries.toList(), byName.toMap())
    }
}

data class Registered<T : Any>(
    val clazz: KClass<out T>,
    val name: String,
)

data class SealedByNameTable<T : Any>(
    val entries: List<Registered<out T>>,
    val byName: Map<String, ObjectNodeConverter<out T>>,
) {
    fun nameOf(value: T): String =
        entries.firstOrNull { it.clazz.java.isInstance(value) }?.name
            ?: error("No type name declared for ${value.javaClass.simpleName}")
}

fun <T : Any> mergeTables(vararg tables: SealedByNameTable<out T>): SealedByNameTable<T> {
    val entries = mutableListOf<Registered<out T>>()
    val byName = mutableMapOf<String, ObjectNodeConverter<out T>>()
    for ((tableEntries, tableByName) in tables) {
        entries.addAll(tableEntries)
        for ((name, converter) in tableByName) {
            val existing = byName.put(name, converter)
            require(existing == null) { "$name is already bound with converter $existing" }
        }
    }
    return SealedByNameTable(
        entries = entries.toList(),
        byName = byName.toMap(),
    )
}

class JSealedByName<T : Any>(
    override val discriminatorFieldName: String,
    val table: SealedByNameTable<T>,
) : JSealed<T>() {
    override val subConverters = table.byName
    override fun extractTypeName(obj: T): String = table.nameOf(obj)

    override fun schema(): JsonNodeObject {
        val subMaps: List<JsonNode> = subConverters.map { (name, conv) ->
            val schema = conv.schema()
            val required = schema._fieldMap.map["required"] as JsonNodeArray? ?: JsonNodeArray(emptyList())
            val properties = schema._fieldMap.map["properties"] as JsonNodeObject? ?: JsonNodeObject(emptyMap())

            JsonNodeObject(buildMap {
                this += schema._fieldMap.map
                this["required"] =
                    JsonNodeArray(required.elements + listOf(JsonNodeString(discriminatorFieldName)))
                this["properties"] = JsonNodeObject(buildMap {
                    this += properties._fieldMap.map
                    this[discriminatorFieldName] = JsonNodeObject(mapOf("const" to JsonNodeString(name)))
                })
            })
        }

        val map = mapOf(
            "type" to JsonNodeString("object"),
            "description" to JsonNodeString("discriminant field: $discriminatorFieldName"),
            "oneOf" to JsonNodeArray(subMaps)
        )

        return JsonNodeObject(FieldNodeMap(map))
    }
}

fun <T : Any> sealedByName(
    discriminatorFieldName: String = "type",
    builder: SealedByNameBuilder<T>.() -> Unit,
): JSealedByName<T> = JSealedByName(
    discriminatorFieldName = discriminatorFieldName,
    table = SealedByNameBuilder<T>().apply(builder).build(),
)

fun <T : Any> mergeSealed(vararg others: JSealedByName<out T>): JSealedByName<T> {
    require(others.isNotEmpty()) { "No sealed subtypes to merge" }
    val discriminatorFieldName = others.first().discriminatorFieldName
    require(others.all { it.discriminatorFieldName == discriminatorFieldName }) { "Not all sealed subtypes have same discriminatorFieldName" }
    return JSealedByName(
        discriminatorFieldName = discriminatorFieldName,
        table = mergeTables(*others.map { it.table }.toTypedArray()),
    )
}
