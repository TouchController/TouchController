/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.CharWriter
import com.ubertob.kondor.json.JsonConverter
import com.ubertob.kondor.json.JsonOutcome
import com.ubertob.kondor.json.JsonStyle
import com.ubertob.kondor.json.jsonnode.JsonNode
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import com.ubertob.kondor.json.jsonnode.NodeKind
import com.ubertob.kondor.json.jsonnode.NodePath
import com.ubertob.kondor.json.parser.TokensStream

class DeserializeMappingConvertor<T, R, JN : JsonNode>(
    private val wrapped: JsonConverter<T, JN>,
    private val transform: (T) -> R,
) : JsonConverter<R, JN> {
    override val _nodeType: NodeKind<JN>
        get() = wrapped._nodeType

    override fun fromJsonNode(node: JN, path: NodePath): JsonOutcome<R> =
        wrapped.fromJsonNode(node, path).transform(transform)

    override fun fromTokens(tokens: TokensStream, path: NodePath): JsonOutcome<R> =
        wrapped.fromTokens(tokens, path).transform(transform)

    override fun toJsonNode(value: R): JN =
        throw UnsupportedOperationException("Deserialize mapping converter cannot serialize")

    override fun appendValue(app: CharWriter, style: JsonStyle, offset: Int, value: R): CharWriter =
        throw UnsupportedOperationException("Deserialize mapping converter cannot serialize")

    override fun schema(): JsonNodeObject =
        wrapped.schema()
}

fun <T, R, JN : JsonNode> JsonConverter<T, JN>.mapDeserialize(transform: (T) -> R): JsonConverter<R, JN> =
    DeserializeMappingConvertor(this, transform)
