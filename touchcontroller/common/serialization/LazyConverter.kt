/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.serialization

import com.ubertob.kondor.json.CharWriter
import com.ubertob.kondor.json.JsonConverter
import com.ubertob.kondor.json.JsonStyle
import com.ubertob.kondor.json.jsonnode.JsonNode
import com.ubertob.kondor.json.jsonnode.JsonNodeObject
import com.ubertob.kondor.json.jsonnode.NodeKind
import com.ubertob.kondor.json.jsonnode.NodePath
import com.ubertob.kondor.json.parser.TokensStream

class LazyConverter<T, JN : JsonNode>(val getter: () -> JsonConverter<T, JN>) : JsonConverter<T, JN> {
    private val inner by lazy { getter() }

    override val _nodeType: NodeKind<JN>
        get() = inner._nodeType

    override fun fromJsonNode(node: JN, path: NodePath) =
        inner.fromJsonNode(node, path)

    override fun fromTokens(tokens: TokensStream, path: NodePath) =
        inner.fromTokens(tokens, path)

    override fun toJsonNode(value: T): JN =
        inner.toJsonNode(value)

    override fun appendValue(app: CharWriter, style: JsonStyle, offset: Int, value: T) =
        inner.appendValue(app, style, offset, value)

    override fun schema(): JsonNodeObject =
        inner.schema()
}
