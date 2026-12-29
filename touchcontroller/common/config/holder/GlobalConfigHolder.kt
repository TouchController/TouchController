/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.config.holder

import com.ubertob.kondor.json.JJsonNode
import com.ubertob.kondor.json.toJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import org.slf4j.LoggerFactory
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.common.config.GlobalConfig
import top.fifthlight.touchcontroller.common.config.PresetConfig
import top.fifthlight.touchcontroller.common.config.item.serialization.JItemListSchemaDefinition
import top.fifthlight.touchcontroller.common.config.platform.PlatformConfigProvider
import top.fifthlight.touchcontroller.common.config.preset.builtin.key.BuiltinPresetKey
import top.fifthlight.touchcontroller.common.config.preset.manager.PresetManager
import top.fifthlight.touchcontroller.common.config.serialization.JGlobalConfig
import top.fifthlight.touchcontroller.common.gal.config.ConfigDirectoryProviderFactory
import top.fifthlight.touchcontroller.common.gal.gameconfig.GameConfigEditor
import top.fifthlight.touchcontroller.common.gal.gameconfig.GameConfigEditorFactory
import top.fifthlight.touchcontroller.common.serialization.JItemSchemaDefinition
import top.fifthlight.touchcontroller.common.serialization.JObjWithSchema
import top.fifthlight.touchcontroller.common.serialization.jsonStyle
import top.fifthlight.touchcontroller.common.serialization.schemaObj
import top.fifthlight.touchcontroller.common.util.state.combineStates
import top.fifthlight.touchcontroller.common.util.state.mapState
import java.io.IOException
import java.nio.file.NoSuchFileException
import kotlin.io.path.*

@ActualImpl(PlatformConfigProvider::class)
object GlobalConfigHolder : PlatformConfigProvider {
    @ActualConstructor
    @JvmStatic
    fun of(): PlatformConfigProvider = this

    private val logger = LoggerFactory.getLogger(GlobalConfigHolder::class.java)
    private val gameConfigEditor: GameConfigEditor = GameConfigEditorFactory.of()
    private val configDir = ConfigDirectoryProviderFactory.of().configDirectory
    private val configFile = configDir.resolve("config.json")

    private val _config = MutableStateFlow(GlobalConfig.default)
    val config = _config.asStateFlow()
    override val platformConfig
        get() = config.mapState { it.platform }

    private val defaultPreset = BuiltinPresetKey.DEFAULT.preset
    val currentPreset = combineStates(config, PresetManager.presets) { config, presets ->
        when (val preset = config.preset) {
            is PresetConfig.BuiltIn -> preset.key.preset
            is PresetConfig.Custom -> presets[preset.uuid] ?: defaultPreset
        }
    }
    val currentPresetUuid = config.mapState { (it.preset as? PresetConfig.Custom)?.uuid }

    private val schemaDir = configDir.resolve("schema")
    private const val CONFIG_SCHEMA_FILENAME = "config.schema.json"
    private val configSchemaFile = schemaDir.resolve(CONFIG_SCHEMA_FILENAME)
    private val JGlobalConfigWithSchema = JObjWithSchema("./schema/$CONFIG_SCHEMA_FILENAME", JGlobalConfig)

    fun load() {
        createConfigDirectory()
        try {
            logger.info("Exporting TouchController config schema")
            schemaDir.createDirectories()
            configSchemaFile.writeText(
                text = JJsonNode.toJson(
                    JGlobalConfigWithSchema.schemaObj(
                        definitions = mapOf(
                            JItemListSchemaDefinition,
                            JItemSchemaDefinition,
                        ),
                    ),
                    jsonStyle,
                )
            )
        } catch (ex: Exception) {
            logger.warn("Failed to export config schema: ", ex)
        }
        try {
            logger.info("Reading TouchController config file")
            _config.value = JGlobalConfig.fromJson(configFile.readText()).orThrow()
        } catch (ex: Exception) {
            if (ex !is NoSuchFileException) {
                logger.warn("Failed to read config: ", ex)
            }
            val timeStamp = System.currentTimeMillis()
            val backupFileName = configFile.resolveSibling("${configFile.fileName}-backup-$timeStamp")
            runCatching {
                configFile.moveTo(backupFileName, overwrite = true)
            }
        }
    }

    private fun createConfigDirectory() {
        try {
            if (!configDir.exists()) {
                // Change Minecraft options
                logger.info("First startup of TouchController, turn on auto jumping")
                gameConfigEditor.submit { editor ->
                    editor.autoJump = true
                }
            }
        } catch (ex: Exception) {
            logger.warn("Failed to set auto jumping", ex)
        }
        try {
            configDir.createDirectories()
        } catch (ex: IOException) {
            logger.warn("Failed to create config folder: ", ex)
        }
    }

    fun updateConfig(editor: GlobalConfig.() -> GlobalConfig) {
        val config = _config.updateAndGet(editor)
        createConfigDirectory()
        logger.info("Saving TouchController config file")
        configFile.writeText(JGlobalConfigWithSchema.toJson(config, jsonStyle))
    }
}
