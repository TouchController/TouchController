/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.quickchat.holder.file

import com.ubertob.kondor.json.toJson
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import org.slf4j.LoggerFactory
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.common.gal.config.ConfigDirectoryProviderFactory
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem
import top.fifthlight.touchcontroller.common.quickchat.holder.QuickChatHolder
import top.fifthlight.touchcontroller.common.quickchat.serialization.JQuickChatItem
import top.fifthlight.touchcontroller.common.serialization.JPersistentList
import top.fifthlight.touchcontroller.common.serialization.jsonStyle
import java.io.IOException
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.moveTo
import kotlin.io.path.readText
import kotlin.io.path.writeText

@ActualImpl(QuickChatHolder::class)
object FileQuickChatHolder: QuickChatHolder {
    @ActualConstructor
    @JvmStatic
    fun of(): QuickChatHolder = this

    private val logger = LoggerFactory.getLogger(FileQuickChatHolder::class.java)

    private val _config = MutableStateFlow(persistentListOf<QuickChatItem>())
    override val items = _config.asStateFlow()

    private val configDir = ConfigDirectoryProviderFactory.of().configDirectory
    private val file = configDir.resolve("quickchat.json")

    private val serializer = JPersistentList(JQuickChatItem)

    private fun createConfigDirectory() {
        try {
            configDir.createDirectories()
        } catch (_: IOException) {
        }
    }

    override fun load() {
        createConfigDirectory()
        try {
            logger.info("Reading TouchController quick chat file")
            _config.value = serializer.fromJson(file.readText()).orThrow()
        } catch (ex: Exception) {
            if (ex !is NoSuchFileException) {
                logger.warn("Failed to read quick chat: ", ex)
            }
            val timeStamp = System.currentTimeMillis()
            val backupFileName = file.resolveSibling("${file.fileName}-backup-$timeStamp")
            runCatching {
                file.moveTo(backupFileName, overwrite = true)
            }
        }
    }

    override fun update(editor: (PersistentList<QuickChatItem>) -> PersistentList<QuickChatItem>) {
        val config = _config.updateAndGet(editor)
        createConfigDirectory()
        logger.info("Saving TouchController config file")
        file.writeText(serializer.toJson(config, jsonStyle))
    }
}
