/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.serialization

import com.ubertob.kondor.json.JsonConverter
import com.ubertob.kondor.json.jsonnode.JsonNode
import top.fifthlight.mergetools.api.ExpectFactory
import top.fifthlight.touchcontroller.common.condition.Condition

interface ConditionConverter<N : JsonNode> : JsonConverter<Condition, N> {
    @ExpectFactory
    interface Factory {
        fun of(): ConditionConverter<out JsonNode>
    }
}
