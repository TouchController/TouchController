/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.registry.serialization

import com.ubertob.kondor.json.JSealed
import com.ubertob.kondor.json.ObjectNodeConverter
import com.ubertob.kondor.json.jsonnode.JsonNodeArray
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import com.ubertob.kondor.json.jsonnode.JsonNodeString
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.registry.ConditionRegistry
import top.fifthlight.touchcontroller.common.condition.serialization.ConditionConverter

@ActualImpl(ConditionConverter::class)
object ConditionConverterImpl : ConditionConverter<JsonNodeObject>, JSealed<Condition>() {
    override val discriminatorFieldName = "type"

    @Suppress("UNCHECKED_CAST")
    override val subConverters: Map<String, ObjectNodeConverter<out Condition>> by lazy {
        ConditionRegistry.entries.associate { (key, type) -> key to type.converter as ObjectNodeConverter<out Condition> }
    }

    override fun extractTypeName(obj: Condition): String {
        val type = ConditionRegistry[obj::class] ?: error("Condition not registered: $obj")
        return ConditionRegistry.getKey(type)!!
    }

    override fun schema(): JsonNodeObject {
        val subSchemas = ConditionRegistry.entries.map { (key, type) ->
            val schemaMap = type.converter.schema()._fieldMap.map
            val properties = (schemaMap["properties"] as? JsonNodeObject)?._fieldMap?.map ?: emptyMap()
            val required = (schemaMap["required"] as? JsonNodeArray)?.elements?.toList().orEmpty()
            val typeProperty = discriminatorFieldName to JsonNodeObject(
                mapOf(
                    "type" to JsonNodeString("string"),
                    "const" to JsonNodeString(key),
                )
            )
            JsonNodeObject(
                mapOf(
                    "properties" to JsonNodeObject(properties + typeProperty),
                    "required" to JsonNodeArray(listOf(JsonNodeString(discriminatorFieldName)) + required),
                )
            )
        }
        return JsonNodeObject(
            mapOf(
                "type" to JsonNodeString("object"),
                "description" to JsonNodeString("discriminant field: $discriminatorFieldName"),
                "oneOf" to JsonNodeArray(subSchemas),
            )
        )
    }

    @JvmStatic
    @ActualConstructor
    fun of(): ConditionConverter<*> = ConditionConverterImpl
}
