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
import com.ubertob.kondor.json.parser.TokensPath
import com.ubertob.kondor.json.parser.TokensStream
import com.ubertob.kondor.outcome.asSuccess
import com.ubertob.kondor.outcome.bind

class NullOnFailureConverter<T, JN : JsonNode>(
    private val wrapped: JsonConverter<T, JN>,
) : JsonConverter<T?, JN> {
    override val _nodeType: NodeKind<JN> get() = wrapped._nodeType

    override fun fromJsonNode(node: JN, path: NodePath): JsonOutcome<T?> =
        wrapped.fromJsonNode(node, path).orNull().asSuccess()

    override fun fromTokens(tokens: TokensStream, path: NodePath): JsonOutcome<T?> =
        _nodeType.parse(TokensPath(tokens, path)).bind { fromJsonNode(it, path) }

    override fun toJsonNode(value: T?): JN = wrapped.toJsonNode(requireNotNull(value))

    override fun appendValue(app: CharWriter, style: JsonStyle, offset: Int, value: T?): CharWriter =
        wrapped.appendValue(app, style, offset, requireNotNull(value))

    override fun schema(): JsonNodeObject = wrapped.schema()
}

fun <T : Any, JN : JsonNode> JsonConverter<T, JN>.nullOnFailure(): JsonConverter<T?, JN> =
    NullOnFailureConverter(this)
