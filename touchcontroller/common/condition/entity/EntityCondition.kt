/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.entity

import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.gal.entity.EntityType

sealed interface EntityCondition : Condition {
    val selector: Selector

    sealed interface Selector {
        fun matches(entityType: EntityType?): Boolean

        data class Entity(
            val entityType: EntityType?,
        ) : Selector {
            override fun matches(entityType: EntityType?) = this.entityType == entityType
        }

        data object Empty : Selector {
            override fun matches(entityType: EntityType?) = entityType == null
        }

        data object Any : Selector {
            override fun matches(entityType: EntityType?) = entityType != null
        }
    }
}
