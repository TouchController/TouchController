/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.gal.item.v1_20_1

import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import net.minecraft.world.item.*
import top.fifthlight.combine.backend.minecraft.item.v1_20_1.toVanilla
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.item.data.Item
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.common.gal.item.ItemSubclass
import top.fifthlight.touchcontroller.common.gal.item.ItemSubclassProvider

class ItemSubclassImpl<Clazz>(
    override val name: Text,
    override val configId: String,
    val clazz: Class<Clazz>,
) : ItemSubclass {
    override fun contains(item: Item) = clazz.isInstance(item.toVanilla())
}

@ActualImpl(ItemSubclassProvider::class)
object ItemSubclassProviderImpl : ItemSubclassProvider {
    @JvmStatic
    @ActualConstructor
    fun of(): ItemSubclassProvider = ItemSubclassProviderImpl

    val rangedWeaponSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_RANGED_WEAPON),
        configId = "RangedWeaponItem",
        clazz = ProjectileWeaponItem::class.java
    )

    val armorSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_ARMOR),
        configId = "ArmorItem",
        clazz = ArmorItem::class.java
    )

    val elytraSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_ELYTRA),
        configId = "ElytraItem",
        clazz = ElytraItem::class.java,
    )

    val shieldSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_SHIELD),
        configId = "ShieldItem",
        clazz = ShieldItem::class.java,
    )

    val equipmentSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_EQUIPMENT),
        configId = "Equipment",
        clazz = Equipable::class.java
    )

    val bundleSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_BUNDLE),
        configId = "BundleItem",
        clazz = BundleItem::class.java
    )

    val bucketSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_BUCKET),
        configId = "BucketItem",
        clazz = BucketItem::class.java,
    )

    val boatSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_BOAT),
        configId = "BoatItem",
        clazz = BoatItem::class.java,
    )

    val placeableOnWaterSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_PLACEABLE_ON_WATER),
        configId = "PlaceableOnWaterItem",
        clazz = PlaceOnWaterBlockItem::class.java,
    )

    val spawnEggSubclass = ItemSubclassImpl(
        name = Text.translatable(Texts.ITEM_SUBCLASS_SPAWN_EGG),
        configId = "SpawnEggItem",
        clazz = SpawnEggItem::class.java,
    )

    override val itemSubclasses: PersistentList<ItemSubclass> = persistentListOf(
        rangedWeaponSubclass,
        armorSubclass,
        elytraSubclass,
        shieldSubclass,
        equipmentSubclass,
        bundleSubclass,
        bucketSubclass,
        boatSubclass,
        placeableOnWaterSubclass,
        spawnEggSubclass,
    )
}
