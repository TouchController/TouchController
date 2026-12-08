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
import com.ubertob.kondor.outcome.Failure
import com.ubertob.kondor.outcome.bind

class FallbackConverter<T, JN : JsonNode>(
    private val primary: JsonConverter<T, JN>,
    private val fallbacks: List<JsonConverter<T, JN>>,
) : JsonConverter<T, JN> {
    override val _nodeType: NodeKind<JN>
        get() = primary._nodeType

    override fun fromJsonNode(node: JN, path: NodePath): JsonOutcome<T> {
        val primaryOutcome = primary.fromJsonNode(node, path)
        if (primaryOutcome !is Failure) return primaryOutcome
        for (fallback in fallbacks) {
            val outcome = fallback.fromJsonNode(node, path)
            if (outcome !is Failure) return outcome
        }
        return primaryOutcome
    }

    // tokens cannot be replayed, so the node is parsed once and shared by all converters
    override fun fromTokens(tokens: TokensStream, path: NodePath): JsonOutcome<T> =
        _nodeType.parse(TokensPath(tokens, path)).bind { fromJsonNode(it, path) }

    override fun toJsonNode(value: T): JN =
        primary.toJsonNode(value)

    override fun appendValue(app: CharWriter, style: JsonStyle, offset: Int, value: T): CharWriter =
        primary.appendValue(app, style, offset, value)

    override fun schema(): JsonNodeObject =
        primary.schema()
}

fun <T, JN : JsonNode> JsonConverter<T, JN>.withFallback(vararg fallbacks: JsonConverter<T, JN>): JsonConverter<T, JN> =
    FallbackConverter(this, fallbacks.toList())
