/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.config.tab.layout.custom.layers.state

import androidx.compose.runtime.Immutable
import top.fifthlight.touchcontroller.common.config.preset.LayoutPreset
import kotlin.uuid.Uuid

@Immutable
data class LayersTabState(
    val selectedPreset: LayoutPreset?,
    val selectedLayerUuid: Uuid?,
)
