/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.ConverterJsonError
import com.ubertob.kondor.json.JsonOutcome
import com.ubertob.kondor.json.ObjectNodeConverter
import com.ubertob.kondor.json.jsonnode.FieldNodeMap
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import com.ubertob.kondor.json.jsonnode.NodePath
import com.ubertob.kondor.json.parser.TokensPath
import com.ubertob.kondor.json.parser.TokensStream
import com.ubertob.kondor.outcome.asFailure
import com.ubertob.kondor.outcome.bind

class JObjectWithForbiddenFields<T : Any>(
    private val forbiddenFields: Set<String>,
    private val wrapped: ObjectNodeConverter<T>,
) : ObjectNodeConverter<T> by wrapped {
    private fun check(fieldNames: Set<String>, path: NodePath): JsonOutcome<T>? {
        val forbidden = fieldNames.filter { it in forbiddenFields }.sorted()
        if (forbidden.isEmpty()) return null
        return ConverterJsonError(
            path,
            "Forbidden top-level fields: ${forbidden.joinToString()}",
        ).asFailure()
    }

    override fun fromFieldNodeMap(fieldNodeMap: FieldNodeMap, path: NodePath): JsonOutcome<T> =
        check(fieldNodeMap.map.keys, path) ?: wrapped.fromFieldNodeMap(fieldNodeMap, path)

    override fun fromJsonNode(node: JsonNodeObject, path: NodePath): JsonOutcome<T> =
        check(node._fieldMap.map.keys, path) ?: wrapped.fromJsonNode(node, path)

    override fun fromTokens(tokens: TokensStream, path: NodePath): JsonOutcome<T> =
        _nodeType.parse(TokensPath(tokens, path)).bind { node ->
            fromJsonNode(node, path)
        }
}

fun <T : Any> ObjectNodeConverter<T>.withForbiddenFields(vararg fields: String): ObjectNodeConverter<T> =
    JObjectWithForbiddenFields(setOf(*fields), this)
