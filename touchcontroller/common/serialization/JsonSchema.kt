/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.*
import com.ubertob.kondor.json.JsonStyle.Companion.appendObjectValue
import com.ubertob.kondor.json.jsonnode.JsonNode
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import com.ubertob.kondor.json.jsonnode.JsonNodeString
import com.ubertob.kondor.json.jsonnode.asObjFieldMap

const val JSON_SCHEMA_DRAFT = "https://json-schema.org/draft/2020-12/schema"
const val DEFS_NAME = $$"$defs"

class JObjWithSchema<T : Any>(
    private val uri: String,
    private val wrapped: ObjectNodeConverter<T>,
) : ObjectNodeConverter<T> by wrapped {
    override fun fieldAppenders(valueObject: T) = listOf<NamedAppender>(
        $$"$schema" to { style, offset ->
            JString.appendValue(this, style, offset, uri)
        },
    ) + wrapped.fieldAppenders(valueObject)

    override fun appendValue(app: CharWriter, style: JsonStyle, offset: Int, value: T) =
        app.appendObjectValue(style, offset, fieldAppenders(value))

    override fun schema(): JsonNodeObject = wrapped.schema()
}

fun JsonConverter<*, *>.schemaObj(definitions: Map<String, JsonNode> = emptyMap()) = JsonNodeObject(
    buildMap {
        putAll(schema().asObjFieldMap()!!)
        if (definitions.isNotEmpty()) put(DEFS_NAME, JsonNodeObject(definitions))
        put($$"$schema", JsonNodeString(JSON_SCHEMA_DRAFT))
    }
)

fun localReferenceId(name: String) = "#/$DEFS_NAME/$name"

fun refSchema(ref: String) = JsonNodeObject(mapOf($$"$ref" to JsonNodeString(ref)))

class JSchemaOverride<T : Any, JN : JsonNode>(
    private val overrideSchema: JsonNodeObject,
    wrapped: JsonConverter<T, JN>,
) : JsonConverter<T, JN> by wrapped {
    override fun schema(): JsonNodeObject = overrideSchema
}

fun <T : Any, JN : JsonNode> JsonConverter<T, JN>.withSchema(schema: JsonNodeObject): JsonConverter<T, JN> =
    JSchemaOverride(schema, this)

class JObjectSchemaOverride<T : Any>(
    private val overrideSchema: JsonNodeObject,
    wrapped: ObjectNodeConverter<T>,
) : ObjectNodeConverter<T> by wrapped {
    override fun schema(): JsonNodeObject = overrideSchema
}

fun <T : Any> ObjectNodeConverter<T>.withSchema(schema: JsonNodeObject): ObjectNodeConverter<T> =
    JObjectSchemaOverride(schema, this)
