/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.condition.registry

import top.fifthlight.mergetools.api.ExpectFactory
import top.fifthlight.touchcontroller.common.condition.Condition
import top.fifthlight.touchcontroller.common.condition.ConditionGroup
import top.fifthlight.touchcontroller.common.condition.editor.ConditionEditor
import top.fifthlight.touchcontroller.common.condition.type.ConditionType
import top.fifthlight.touchcontroller.common.util.registry.SimpleRegistry
import kotlin.reflect.KClass

object ConditionGroupRegistry : SimpleRegistry<ConditionGroup>()

object ConditionRegistry : SimpleRegistry<ConditionType<out Condition>>() {
    private val typesWithoutGroup = mutableListOf<ConditionType<out Condition>>()
    private val groupToTypes = mutableMapOf<ConditionGroup, MutableList<ConditionType<out Condition>>>()
    private val classToType = mutableMapOf<KClass<out Condition>, ConditionType<out Condition>>()

    init {
        ConditionRegistryRegisterFactory.of().register()
    }

    @Suppress("UNCHECKED_CAST")
    operator fun <C : Condition> get(clazz: KClass<C>): ConditionType<C>? =
        classToType[clazz]?.let { it as ConditionType<C> }

    @Suppress("UNCHECKED_CAST")
    fun <C : Condition> getEditor(clazz: KClass<out C>): ConditionEditor<C>? =
        classToType[clazz]?.editor?.let { it as ConditionEditor<C>? }

    override fun register(id: String, value: ConditionType<out Condition>) = register(
        id = id,
        group = null,
        value = value,
    )

    fun register(
        id: String,
        group: ConditionGroup?,
        value: ConditionType<out Condition>,
    ): ConditionRegistry = apply {
        if (value.clazz in classToType.keys) {
            throw IllegalArgumentException("Class ${value.clazz} is already registered")
        }
        if (group != null && group !in ConditionGroupRegistry.values) {
            throw IllegalArgumentException("Group $group is not registered")
        }
        super.register(id, value)
        classToType[value.clazz] = value
        if (group != null) {
            groupToTypes.computeIfAbsent(group) { mutableListOf() }.add(value)
        } else {
            typesWithoutGroup += value
        }
    }

    fun getGroupItems(group: ConditionGroup?): List<ConditionType<out Condition>> = group
        ?.let { groupToTypes[group] ?: emptyList() }
        ?: typesWithoutGroup
}

interface ConditionRegistryRegister {
    fun register()

    @ExpectFactory
    interface Factory {
        fun of(): ConditionRegistryRegister
    }
}
