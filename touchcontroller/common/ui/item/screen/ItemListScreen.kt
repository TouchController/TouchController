/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.item.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.drawing.border
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.item.widget.Item
import top.fifthlight.combine.theme.blackstone.widget.LocalListButtonTheme
import top.fifthlight.combine.widget.IconButton
import top.fifthlight.combine.widget.Text
import top.fifthlight.combine.widget.TintedIcon
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.gal.gamestate.GameState
import top.fifthlight.touchcontroller.common.ui.item.component.ItemListComponent
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState
import top.fifthlight.touchcontroller.common.ui.theme.LocalTouchControllerTheme
import top.fifthlight.touchcontroller.common.ui.widget.Scaffold
import top.fifthlight.touchcontroller.common.ui.widget.navigation.AppBar
import top.fifthlight.touchcontroller.common.ui.widget.navigation.BackButton

@Composable
fun ItemListScreen(component: ItemListComponent) {
    Scaffold(
        topBar = {
            AppBar(
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    BackButton(
                        screenName = Text.translatable(Texts.SCREEN_ITEM_LIST_TITLE),
                        onClick = component::onBack,
                    )
                },
            )
        },
    ) { modifier ->
        if (GameState.inGame) {
            Row(modifier) {
                Column(
                    modifier = Modifier
                        .padding(2)
                        .verticalScroll()
                        .border(LocalTouchControllerTheme.current.borderBackgroundDark)
                        .fillMaxHeight()
                        .weight(.4f),
                ) {
                    val items by component.value.subscribeAsState()
                    for ((index, item) in items.withIndex()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(LocalListButtonTheme.current.drawableSet.off.normal)
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4),
                            ) {
                                Item(item = item)
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = item.toStack().name,
                                )
                            }

                            IconButton(
                                modifier = Modifier.fillMaxHeight(),
                                onClick = { component.removeItem(index) },
                            ) {
                                TintedIcon(Textures.icon_delete)
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(.6f),
                ) {
                    ItemChooser(component.itemChooser)
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .border(LocalTouchControllerTheme.current.borderBackgroundDark)
                    .fillMaxSize(),
                alignment = Alignment.Center,
            ) {
                Text(Text.translatable(Texts.SCREEN_ITEM_LIST_WARNING_NOT_IN_GAME))
            }
        }
    }
}
