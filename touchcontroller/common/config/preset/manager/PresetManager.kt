/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.preset.manager

import com.ubertob.kondor.json.JJsonNode
import com.ubertob.kondor.json.JList
import com.ubertob.kondor.json.toJson
import kotlinx.collections.immutable.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import org.slf4j.LoggerFactory
import top.fifthlight.touchcontroller.common.condition.entity.serialization.JEntityConditionSelectorSchemaDefinition
import top.fifthlight.touchcontroller.common.condition.serialization.JConditionSchemaDefinition
import top.fifthlight.touchcontroller.common.config.item.serialization.JItemListSchemaDefinition
import top.fifthlight.touchcontroller.common.config.layout.serialization.JControllerLayoutLayerItemSchemaDefinition
import top.fifthlight.touchcontroller.common.config.preset.LayoutPreset
import top.fifthlight.touchcontroller.common.config.preset.PresetsContainer
import top.fifthlight.touchcontroller.common.config.preset.serialization.JLayoutPreset
import top.fifthlight.touchcontroller.common.control.action.serialization.JButtonTriggerSchemaDefinition
import top.fifthlight.touchcontroller.common.control.action.serialization.JWidgetTriggerActionSchemaDefinition
import top.fifthlight.touchcontroller.common.control.texture.serialization.JTextureCoordinateSchemaDefinition
import top.fifthlight.touchcontroller.common.control.widget.custom.serialization.JButtonTextureSchemaDefinition
import top.fifthlight.touchcontroller.common.control.widget.dpad.serialization.JDPadButtonInfoSchemaDefinition
import top.fifthlight.touchcontroller.common.gal.config.ConfigDirectoryProvider
import top.fifthlight.touchcontroller.common.gal.config.ConfigDirectoryProviderFactory
import top.fifthlight.touchcontroller.common.layout.align.serialization.JAlignSchemaDefinition
import top.fifthlight.touchcontroller.common.serialization.JIntOffsetSchemaDefinition
import top.fifthlight.touchcontroller.common.serialization.JIntPaddingSchemaDefinition
import top.fifthlight.touchcontroller.common.serialization.JItemSchemaDefinition
import top.fifthlight.touchcontroller.common.serialization.JObjWithSchema
import top.fifthlight.touchcontroller.common.serialization.JUuid
import top.fifthlight.touchcontroller.common.serialization.jsonStyle
import top.fifthlight.touchcontroller.common.serialization.schemaObj
import top.fifthlight.touchcontroller.common.util.name.serialization.JTranslatableNameSchemaDefinition
import java.io.IOException
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import kotlin.io.path.*
import kotlin.uuid.Uuid

object PresetManager {
    private val logger = LoggerFactory.getLogger(PresetManager::class.java)
    private val configDirectoryProvider: ConfigDirectoryProvider = ConfigDirectoryProviderFactory.of()
    val presetDir: Path = configDirectoryProvider.configDirectory.resolve("preset")
    private val orderFile = presetDir.resolve("order.json")
    private val _presets = MutableStateFlow(PresetsContainer())
    val presets = _presets.asStateFlow()

    private val schemaDir = presetDir.resolve("schema")
    private const val PRESET_SCHEMA_FILENAME = "preset.schema.json"
    private val presetSchemaFile = schemaDir.resolve(PRESET_SCHEMA_FILENAME)
    private val JLayoutPresetWithSchema = JObjWithSchema("./schema/$PRESET_SCHEMA_FILENAME", JLayoutPreset)

    fun load() {
        try {
            presetDir.createDirectories()
        } catch (ex: Exception) {
            logger.warn("Failed to create preset folder: ", ex)
            return
        }
        try {
            logger.info("Exporting TouchController preset schemas")
            schemaDir.createDirectories()
            presetSchemaFile.writeText(
                text = JJsonNode.toJson(
                    value = JLayoutPresetWithSchema.schemaObj(
                        definitions = mapOf(
                            JConditionSchemaDefinition,
                            JControllerLayoutLayerItemSchemaDefinition,
                            JWidgetTriggerActionSchemaDefinition,
                            JButtonTriggerSchemaDefinition,
                            JTranslatableNameSchemaDefinition,
                            JDPadButtonInfoSchemaDefinition,
                            JButtonTextureSchemaDefinition,
                            JTextureCoordinateSchemaDefinition,
                            JIntPaddingSchemaDefinition,
                            JIntOffsetSchemaDefinition,
                            JAlignSchemaDefinition,
                            JEntityConditionSelectorSchemaDefinition,
                            JItemListSchemaDefinition,
                            JItemSchemaDefinition,
                        ),
                    ),
                    renderer = jsonStyle,
                )
            )
        } catch (ex: Exception) {
            logger.warn("Failed to export preset schemas: ", ex)
        }
        try {
            logger.info("Reading TouchController preset file")
            val order = runCatching {
                JList(JUuid).fromJson(orderFile.readText()).orThrow()
            }.getOrNull()?.toPersistentList() ?: persistentListOf()
            val presets = buildMap {
                for (entry in presetDir.listDirectoryEntries("*.json")) {
                    val uuidStr = entry.fileName.toString().lowercase().removeSuffix(".json")
                    val uuid = runCatching {
                        Uuid.parse(uuidStr)
                    }.getOrNull() ?: continue
                    try {
                        put(uuid, JLayoutPresetWithSchema.fromJson(entry.readText()).orThrow())
                    } catch (ex: Exception) {
                        logger.warn("Failed to load preset $uuidStr", ex)
                        continue
                    }
                }
            }.toPersistentMap()
            _presets.value = PresetsContainer(
                presets = presets,
                order = order,
            )
        } catch (ex: Exception) {
            if (ex !is NoSuchFileException) {
                logger.warn("Failed to read presets", ex)
            }
        }
    }

    private fun getPresetFile(uuid: Uuid) = presetDir.resolve("$uuid.json")

    fun saveOrder(order: ImmutableList<Uuid>) {
        logger.info("Saving TouchController preset order file")
        _presets.updateAndGet { PresetsContainer(presets = it, order = order) }
        orderFile.writeText(JList(JUuid).toJson(order, jsonStyle))
    }

    fun savePreset(uuid: Uuid, preset: LayoutPreset, create: Boolean = true) {
        logger.info("Saving TouchController preset ${preset.name.asString()}($uuid)")
        presetDir.createDirectories()
        try {
            getPresetFile(uuid).writeText(
                text = JLayoutPresetWithSchema.toJson(preset, jsonStyle),
                options = if (create) {
                    arrayOf(StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE, StandardOpenOption.CREATE)
                } else {
                    arrayOf(StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)
                },
            )
            var addedPresets = false
            val newPresets = _presets.updateAndGet {
                if (it.containsKey(uuid)) {
                    addedPresets = false
                    val index = it.orderedEntries.indexOfFirst { (id, _) -> id == uuid }
                    PresetsContainer(it.orderedEntries.set(index, Pair(uuid, preset)))
                } else {
                    addedPresets = true
                    PresetsContainer(it.orderedEntries + (uuid to preset))
                }
            }
            if (addedPresets) {
                saveOrder(newPresets.order)
            }
        } catch (ex: NoSuchFileException) {
            if (create) {
                logger.warn("Failed to save preset: ", ex)
            }
        } catch (ex: IOException) {
            logger.warn("Failed to save preset: ", ex)
        }
    }

    fun removePreset(uuid: Uuid) {
        getPresetFile(uuid).deleteIfExists()
        val newPresets = _presets.updateAndGet {
            PresetsContainer(it.orderedEntries.removeAll { it.first == uuid })
        }
        saveOrder(newPresets.order)
    }
}
