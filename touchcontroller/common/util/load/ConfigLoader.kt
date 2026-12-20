/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.util.load

import top.fifthlight.touchcontroller.common.config.holder.GlobalConfigHolder
import top.fifthlight.touchcontroller.common.config.preset.manager.PresetManager
import top.fifthlight.touchcontroller.common.config.widget.WidgetPresetManager
import top.fifthlight.touchcontroller.common.quickchat.holder.file.FileQuickChatHolder

object ConfigLoader {
    fun load() {
        GlobalConfigHolder.load()
        PresetManager.load()
        WidgetPresetManager.load()
        FileQuickChatHolder.load()
    }
}
