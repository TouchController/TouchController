/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.serialization

import com.ubertob.kondor.json.JsonConverter
import com.ubertob.kondor.json.jsonnode.JsonNode
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.serialization.localReferenceId
import top.fifthlight.touchcontroller.common.serialization.refSchema
import top.fifthlight.touchcontroller.common.serialization.withSchema

const val CONDITION_SCHEMA_REF = "condition"

private val conditionConverter: ConditionConverter<out JsonNode>
    get() = ConditionConverterFactory.of()

val JCondition: JsonConverter<Condition, out JsonNode> =
    conditionConverter.withSchema(refSchema(localReferenceId(CONDITION_SCHEMA_REF)))

val JConditionSchemaDefinition: Pair<String, JsonNode>
    get() = CONDITION_SCHEMA_REF to conditionConverter.schema()
