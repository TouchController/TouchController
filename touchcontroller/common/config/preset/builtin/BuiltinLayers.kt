/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.preset.builtin

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.plus
import kotlinx.collections.immutable.toPersistentList
import top.fifthlight.data.IntOffset
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.common.assets.TextureSet
import top.fifthlight.touchcontroller.common.condition.compound.AndCondition
import top.fifthlight.touchcontroller.common.condition.compound.OrCondition
import top.fifthlight.touchcontroller.common.condition.compound.not
import top.fifthlight.touchcontroller.common.condition.compound.or
import top.fifthlight.touchcontroller.common.condition.entity.EntityCondition
import top.fifthlight.touchcontroller.common.condition.entity.RidingEntityCondition
import top.fifthlight.touchcontroller.common.condition.item.MainHandItemCondition
import top.fifthlight.touchcontroller.common.condition.item.OffHandItemCondition
import top.fifthlight.touchcontroller.common.condition.player.FlyingCondition
import top.fifthlight.touchcontroller.common.condition.player.SwimmingCondition
import top.fifthlight.touchcontroller.common.condition.player.UnderwaterCondition
import top.fifthlight.touchcontroller.common.config.layout.LayoutLayer
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey
import top.fifthlight.touchcontroller.common.control.ControllerWidget
import top.fifthlight.touchcontroller.common.control.builtin.BuiltInWidget
import top.fifthlight.touchcontroller.common.control.builtin.BuiltinWidgets
import top.fifthlight.touchcontroller.common.control.builtin.BuiltinWidgets.dpadDismountButton
import top.fifthlight.touchcontroller.common.control.builtin.BuiltinWidgets.dpadJumpButton
import top.fifthlight.touchcontroller.common.control.builtin.BuiltinWidgets.dpadJumpButtonWithoutLocking
import top.fifthlight.touchcontroller.common.control.builtin.BuiltinWidgets.dpadSneakButton
import top.fifthlight.touchcontroller.common.control.widget.boat.BoatButton
import top.fifthlight.touchcontroller.common.control.widget.boat.BoatButtonSide
import top.fifthlight.touchcontroller.common.control.widget.dpad.DPad
import top.fifthlight.touchcontroller.common.control.widget.joystick.Joystick
import top.fifthlight.touchcontroller.common.gal.entity.EntityTypeProvider
import top.fifthlight.touchcontroller.common.gal.itemlist.DefaultItemListProvider
import top.fifthlight.touchcontroller.common.layout.align.Align
import top.fifthlight.touchcontroller.common.util.name.TranslatableName

data class BuiltinLayers(
    val textureSet: TextureSet,
    val topBarWidgets: PersistentList<BuiltInWidget> = persistentListOf(
        BuiltinWidgets.chat,
        BuiltinWidgets.pause,
    ),
) {
    data class Layers(
        val name: TranslatableName,
        val condition: OrCondition,
        val dpadNormal: PersistentList<ControllerWidget>,
        val dpadSwap: PersistentList<ControllerWidget> = dpadNormal,
        val dpadNormalButtonInteract: PersistentList<ControllerWidget> = dpadNormal,
        val dpadSwapButtonInteract: PersistentList<ControllerWidget> = dpadSwap,
        val joystick: PersistentList<ControllerWidget> = dpadNormal,
    ) {
        fun getByKey(key: BuiltinPresetKey) = LayoutLayer(
            name = name,
            condition = condition,
            widgets = when (val moveMethod = key.moveMethod) {
                is BuiltinPresetKey.MoveMethod.Dpad -> {
                    val controlStyle = key.controlStyle
                    if (controlStyle is BuiltinPresetKey.ControlStyle.SplitControls && controlStyle.buttonInteraction) {
                        if (moveMethod.swapJumpAndSneak) {
                            dpadSwapButtonInteract
                        } else {
                            dpadNormalButtonInteract
                        }
                    } else {
                        if (moveMethod.swapJumpAndSneak) {
                            dpadSwap
                        } else {
                            dpadNormal
                        }
                    }
                }

                is BuiltinPresetKey.MoveMethod.Joystick -> joystick.map {
                    if (it is Joystick) {
                        it.copy(triggerSprint = moveMethod.triggerSprint)
                    } else {
                        it
                    }
                }.toPersistentList()
            }
        )
    }

    val controlLayer = LayoutLayer(
        name = TranslatableName.Translatable(Texts.LAYER_CONTROL_NAME),
        condition = OrCondition(),
        widgets = run {
            val widgets = topBarWidgets.map { it[textureSet] }
            val totalWidth = widgets.sumOf { it.size().width }
            return@run buildList {
                var x = -totalWidth / 2
                for (widget in widgets) {
                    val width = widget.size().width
                    add(
                        widget.cloneBase(
                            align = Align.CENTER_TOP,
                            offset = IntOffset(x + width / 2, 0),
                        )
                    )
                    x += width
                }
                add(BuiltinWidgets.inventory[textureSet])
            }.toPersistentList()
        }
    )

    val interactionLayer = LayoutLayer(
        name = TranslatableName.Translatable(Texts.LAYER_INTERACTION_NAME),
        condition = OrCondition(),
        widgets = persistentListOf(
            BuiltinWidgets.attack[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(86, 70),
            ),
            BuiltinWidgets.use[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 37),
            ),
        )
    )

    val sprintRightButton = BuiltinWidgets.sprint[textureSet].cloneBase(
        align = Align.RIGHT_BOTTOM,
        offset = IntOffset(86, 134),
    )

    val sprintRightTopButton = BuiltinWidgets.sprint[textureSet].cloneBase(
        align = Align.RIGHT_TOP,
        offset = IntOffset(42, 44),
    )

    val normalLayer = Layers(
        name = TranslatableName.Translatable(Texts.LAYER_NORMAL_NAME),
        condition = OrCondition(
            AndCondition(
                !SwimmingCondition,
                !FlyingCondition,
                !RidingEntityCondition(EntityCondition.Selector.Any),
            ),
        ),
        dpadNormal = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
                extraButton = textureSet.dpadSneakButton(),
            ),
            BuiltinWidgets.jump[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
        ),
        dpadSwap = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
                extraButton = textureSet.dpadJumpButton(),
            ),
            BuiltinWidgets.sneak[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
        ),
        dpadNormalButtonInteract = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.jump[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.sneak[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
        dpadSwapButtonInteract = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.jump[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.sneak[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
        joystick = persistentListOf(
            Joystick(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(29, 32),
            ),
            BuiltinWidgets.jump[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.sneak[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
    )

    val swimmingLayer = Layers(
        name = TranslatableName.Translatable(Texts.LAYER_SWIMMING_NAME),
        condition = OrCondition(
            AndCondition(
                !RidingEntityCondition(EntityCondition.Selector.Any),
                !FlyingCondition,
                (SwimmingCondition or UnderwaterCondition),
            ),
        ),
        dpadNormal = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.ascendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
            BuiltinWidgets.descendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 18),
            )
        ),
        dpadNormalButtonInteract = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.ascendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.descendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            )
        ),
        joystick = persistentListOf(
            Joystick(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(29, 32),
            ),
            BuiltinWidgets.ascendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.descendSwimming[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            )
        ),
    )

    val flyingLayer = Layers(
        name = TranslatableName.Translatable(Texts.LAYER_FLYING_NAME),
        condition = OrCondition(
            AndCondition(
                FlyingCondition,
                !RidingEntityCondition(EntityCondition.Selector.Any),
            ),
        ),
        dpadNormal = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.ascendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
            BuiltinWidgets.descendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 18),
            )
        ),
        dpadNormalButtonInteract = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.ascendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 164),
            ),
            BuiltinWidgets.descendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            )
        ),
        joystick = persistentListOf(
            Joystick(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(29, 32),
            ),
            BuiltinWidgets.ascendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.descendFlying[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
    )

    val onMinecartLayer = EntityTypeProvider.minecart?.let { minecart ->
        Layers(
            name = TranslatableName.Translatable(Texts.LAYER_ON_MINECART_NAME),
            condition = OrCondition(
                RidingEntityCondition(EntityCondition.Selector.Entity(minecart))
            ),
            dpadNormal = persistentListOf(
                BuiltinWidgets.forward[textureSet].cloneBase(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(59, 111),
                ),
                BuiltinWidgets.dismount[textureSet].cloneBase(
                    align = Align.RIGHT_BOTTOM,
                    offset = IntOffset(42, 68),
                ),
            ),
            dpadSwap = persistentListOf(
                BuiltinWidgets.forward[textureSet].cloneBase(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(59, 111)
                ),
                BuiltinWidgets.dismount[textureSet].cloneBase(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(59, 63),
                ),
            ),
            joystick = persistentListOf(
                Joystick(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(29, 32),
                ),
                BuiltinWidgets.dismount[textureSet].cloneBase(
                    align = Align.RIGHT_BOTTOM,
                    offset = IntOffset(22, 165),
                ),
            ),
        )
    }

    // TODO: use tag to filter
    val onBoatLayer = EntityTypeProvider.boats.takeIf { it.isNotEmpty() }?.let { boats ->
        Layers(
            name = TranslatableName.Translatable(Texts.LAYER_ON_BOAT_NAME),
            condition = OrCondition(boats.map {
                RidingEntityCondition(EntityCondition.Selector.Entity(it))
            }.toPersistentList()),
            dpadNormal = persistentListOf(
                BoatButton(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(16, 16),
                    side = BoatButtonSide.LEFT,
                ),
                BoatButton(
                    align = Align.RIGHT_BOTTOM,
                    offset = IntOffset(16, 16),
                    side = BoatButtonSide.RIGHT,
                ),
                BuiltinWidgets.dismount[textureSet].cloneBase(
                    align = Align.CENTER_BOTTOM,
                    offset = IntOffset(0, 24),
                ),
            ),
            joystick = persistentListOf(
                Joystick(
                    align = Align.LEFT_BOTTOM,
                    offset = IntOffset(29, 32),
                ),
                BuiltinWidgets.dismount[textureSet].cloneBase(
                    align = Align.RIGHT_BOTTOM,
                    offset = IntOffset(22, 165),
                ),
            ),
        )
    }

    val ridingOnEntityLayer = Layers(
        name = TranslatableName.Translatable(Texts.LAYER_RIDING_ON_ENTITY_NAME),
        condition = OrCondition(
            AndCondition(
                (EntityTypeProvider.boats + listOfNotNull(EntityTypeProvider.minecart)).map {
                    !RidingEntityCondition(EntityCondition.Selector.Entity(it))
                }.toPersistentList() + RidingEntityCondition(EntityCondition.Selector.Any)
            )
        ),
        dpadNormal = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
                extraButton = textureSet.dpadDismountButton(),
            ),
            BuiltinWidgets.jumpHorse[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
        ),
        dpadSwap = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
                extraButton = textureSet.dpadJumpButtonWithoutLocking(),
            ),
            BuiltinWidgets.dismount[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 68),
            ),
        ),
        dpadNormalButtonInteract = persistentListOf(
            DPad.create(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(12, 16),
            ),
            BuiltinWidgets.jumpHorse[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.dismount[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
        joystick = persistentListOf(
            Joystick(
                align = Align.LEFT_BOTTOM,
                offset = IntOffset(29, 32),
            ),
            BuiltinWidgets.jumpHorse[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 165),
            ),
            BuiltinWidgets.dismount[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 102),
            ),
        ),
    )

    val shieldLayer = Layers(
        name = TranslatableName.Translatable(Texts.LAYER_SHIELD_BUTTON_NAME),
        condition = OrCondition(
            MainHandItemCondition(DefaultItemListProvider.shieldItems),
            OffHandItemCondition(DefaultItemListProvider.shieldItems),
        ),
        dpadNormal = persistentListOf(
            BuiltinWidgets.shield[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(42, 118),
            ),
        ),
        dpadNormalButtonInteract = persistentListOf(),
        dpadSwapButtonInteract = persistentListOf(),
        joystick = persistentListOf(
            BuiltinWidgets.shield[textureSet].cloneBase(
                align = Align.RIGHT_BOTTOM,
                offset = IntOffset(22, 37),
            ),
        ),
    )
}
