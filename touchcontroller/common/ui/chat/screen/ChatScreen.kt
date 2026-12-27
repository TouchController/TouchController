/*
 * SPDX-License-Identifier: LGPL-3.0-or-later
 * Copyright (C) 2026 fifth_light
 */

package top.fifthlight.touchcontroller.common.ui.chat.screen

import androidx.compose.runtime.*
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import kotlinx.collections.immutable.PersistentList
import top.fifthlight.combine.core.animation.animateFloatAsState
import top.fifthlight.combine.core.data.Text
import top.fifthlight.combine.core.input.interaction.MutableInteractionSource
import top.fifthlight.combine.core.layout.Alignment
import top.fifthlight.combine.core.layout.Arrangement
import top.fifthlight.combine.core.modifier.Modifier
import top.fifthlight.combine.core.modifier.drawing.background
import top.fifthlight.combine.core.modifier.focus.FocusInteraction
import top.fifthlight.combine.core.modifier.focus.FocusRequester
import top.fifthlight.combine.core.modifier.focus.focusRequester
import top.fifthlight.combine.core.modifier.placement.*
import top.fifthlight.combine.core.modifier.scroll.verticalScroll
import top.fifthlight.combine.core.paint.Color
import top.fifthlight.combine.core.paint.Colors
import top.fifthlight.combine.core.screen.LocalCloseHandler
import top.fifthlight.combine.core.screen.ScreenFactory
import top.fifthlight.combine.core.text.TextHitTestResult
import top.fifthlight.combine.core.widget.layout.Box
import top.fifthlight.combine.core.widget.layout.Column
import top.fifthlight.combine.core.widget.layout.Row
import top.fifthlight.combine.theme.blackstone.widget.ListButton
import top.fifthlight.combine.widget.*
import top.fifthlight.data.IntRect
import top.fifthlight.mergetools.api.ActualConstructor
import top.fifthlight.mergetools.api.ActualImpl
import top.fifthlight.touchcontroller.assets.lang.Texts
import top.fifthlight.touchcontroller.assets.texture.Textures
import top.fifthlight.touchcontroller.common.control.action.provider.ChatScreenProvider
import top.fifthlight.touchcontroller.common.gal.chat.ChatMessageProvider
import top.fifthlight.touchcontroller.common.gal.chat.ChatMessageProviderFactory
import top.fifthlight.touchcontroller.common.quickchat.QuickChatItem
import top.fifthlight.touchcontroller.common.ui.chat.component.ChatComponent
import top.fifthlight.touchcontroller.common.ui.navigation.BackController
import top.fifthlight.touchcontroller.common.ui.navigation.LifecycleController
import top.fifthlight.touchcontroller.common.ui.state.subscribeAsState
import top.fifthlight.touchcontroller.common.ui.theme.TouchControllerTheme
import top.fifthlight.touchcontroller.common.ui.widget.Scaffold
import top.fifthlight.touchcontroller.common.ui.widget.navigation.AppBar
import top.fifthlight.touchcontroller.common.ui.widget.navigation.BackButton

@Composable
private fun ChatList(
    modifier: Modifier = Modifier,
    lineSpacing: Int,
    textColor: Color,
    onTextUpdated: (String) -> Unit,
    onTextAppended: (String) -> Unit,
) {
    val messageProvider: ChatMessageProvider = ChatMessageProviderFactory.of()
    var messages by remember { mutableStateOf(messageProvider.getMessages()) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { _ ->
                messages = messageProvider.getMessages()
            }
        }
    }

    CompositionLocalProvider(
        LocalTextHitHandler provides {
            when (it) {
                is TextHitTestResult.InsertText -> if (it.overwrite) {
                    onTextUpdated(it.text)
                } else {
                    // TODO: append after cursor. there is no good way to do it currently
                    onTextAppended(it.text)
                }

                is TextHitTestResult.Native -> it.action()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(true)
                .then(modifier),
            verticalArrangement = Arrangement.spacedBy(lineSpacing, Alignment.Bottom),
        ) {
            for (message in messages) {
                ClickableText(
                    text = message.message,
                    color = textColor,
                    acceptInsertion = false, // No shift key in touch interface
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    modifier: Modifier = Modifier,
    text: String,
    onTextUpdated: (String) -> Unit,
    onSent: () -> Unit,
    onOpenSettingsDialog: () -> Unit,
) {
    val bottomBarHeight = 32
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(bottomBarHeight)
            .then(modifier),
    ) {
        val focusRequester = remember { FocusRequester() }
        val interactionSource = remember { MutableInteractionSource() }
        var focused by remember { mutableStateOf(false) }
        LaunchedEffect(interactionSource) {
            interactionSource.interactions.collect {
                when (it) {
                    FocusInteraction.Blur -> {
                        focused = false
                    }

                    FocusInteraction.Focus -> {
                        focused = true
                    }
                }
            }
        }
        IconButton(
            modifier = Modifier
                .fillMaxHeight()
                .width(bottomBarHeight),
            focusable = false,
            onClick = {
                if (focused) {
                    focusRequester.requestBlur()
                } else {
                    focusRequester.requestFocus()
                }
            },
        ) {
            TintedIcon(Textures.icon_chat_keyboard)
        }
        IconButton(
            modifier = Modifier
                .fillMaxHeight()
                .width(bottomBarHeight),
            onClick = {
                onOpenSettingsDialog()
            },
        ) {
            Icon(Textures.icon_chat_setting)
        }
        EditText(
            interactionSource = interactionSource,
            modifier = Modifier
                .focusRequester(focusRequester)
                .weight(1f)
                .fillMaxHeight(),
            value = text,
            onValueChanged = onTextUpdated,
            onEnter = onSent,
        )
        IconButton(
            modifier = Modifier
                .width(64)
                .fillMaxHeight(),
            onClick = onSent,
        ) {
            Icon(Textures.icon_chat_send)
        }
    }
}

@Composable
private fun QuickChatList(
    modifier: Modifier = Modifier,
    items: PersistentList<QuickChatItem>,
    onItemClicked: (QuickChatItem) -> Unit,
) {
    if (items.isNotEmpty()) {
        Column(
            modifier = Modifier
                .verticalScroll()
                .then(modifier),
        ) {
            for (item in items) {
                ListButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onItemClicked(item)
                    },
                ) {
                    Text(
                        modifier = Modifier.alignment(Alignment.CenterLeft),
                        text = item.text,
                    )
                }
            }
        }
    } else {
        Box(
            modifier = modifier,
            alignment = Alignment.Center,
        ) {
            Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT_EMPTY))
        }
    }
}

@Composable
fun ChatScreen(component: ChatComponent) {
    TouchControllerTheme {
        val uiState by component.uiState.subscribeAsState()

        val dialog by component.dialog.subscribeAsState()
        val instance = dialog.child?.instance
        ChatSettingsDialog(
            component = (instance as? ChatComponent.ChildModel.Settings)?.component,
            onClose = component::closeSettingsDialog,
        )
        QuickChatEditDialog(
            component = (instance as? ChatComponent.ChildModel.QuickChatEdit)?.component,
            onClose = component::closeQuickChatEditDialog,
        )

        Scaffold(
            topBar = {
                AppBar(
                    modifier = Modifier.fillMaxWidth(),
                    leading = {
                        BackButton(
                            screenName = Text.translatable(Texts.SCREEN_CHAT_EXIT),
                            onClick = {
                                component.onBack()
                            },
                        )
                    },
                    title = {
                        Text(Text.translatable(Texts.SCREEN_CHAT_TITLE))
                    },
                    trailing = {
                        IconButton(
                            onClick = component::openQuickChatEditDialog,
                        ) {
                            TintedIcon(Textures.icon_edit)
                        }
                        Button(
                            onClick = {
                                component.setQuickChatExpanded(!uiState.quickChatExpanded)
                            },
                        ) {
                            Text(Text.translatable(Texts.SCREEN_CHAT_QUICK_CHAT))
                        }
                    },
                )
            },
        ) { modifier ->
            Column(
                modifier = modifier,
            ) {
                var anchor by remember { mutableStateOf(IntRect()) }
                Row(
                    modifier = Modifier
                        .background(Colors.TRANSPARENT_BLACK)
                        .fillMaxWidth()
                        .weight(1f)
                        .anchor { anchor = it },
                ) {
                    val quickChatSize = .3f
                    ChatList(
                        modifier = Modifier
                            .weight(1f - quickChatSize)
                            .fillMaxHeight(),
                        lineSpacing = uiState.lineSpacing,
                        textColor = uiState.textColor,
                        onTextUpdated = component::updateText,
                        onTextAppended = {
                            component.updateText(uiState.text + it)
                        }
                    )

                    val expandProgress by animateFloatAsState(if (uiState.quickChatExpanded) quickChatSize else 0f)
                    if (expandProgress > 0f) {
                        Box(
                            modifier = Modifier
                                .weight(expandProgress)
                                .fillMaxHeight(),
                        ) {
                            QuickChatList(
                                modifier = Modifier
                                    .width((anchor.size.width * quickChatSize).toInt())
                                    .fillMaxHeight(),
                                items = uiState.quickChatItems,
                                onItemClicked = { item ->
                                    when (item.method) {
                                        QuickChatItem.SendMethod.SEND_IMMEDIATELY -> {
                                            component.sendText(item.text, resetText = false)
                                        }
                                        QuickChatItem.SendMethod.REPLACE -> {
                                            component.updateText(item.text)
                                        }
                                        QuickChatItem.SendMethod.INSERT -> {
                                            // TODO: append after cursor. there is no good way to do it currently
                                            component.updateText(uiState.text + item.text)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                BottomBar(
                    text = uiState.text,
                    onTextUpdated = component::updateText,
                    onSent = component::sendText,
                    onOpenSettingsDialog = component::openSettingsDialog,
                )
            }
        }
    }
}

@ActualImpl(ChatScreenProvider::class)
object ChatScreenProviderFactoryImpl : ChatScreenProvider {
    @JvmStatic
    @ActualConstructor
    fun of(): ChatScreenProvider = this

    override fun openChatScreen() {
        val lifecycleRegistry = LifecycleRegistry()
        val backDispatcher = BackDispatcher()

        ScreenFactory.openScreen(
            renderBackground = false,
            title = Text.translatable(Texts.SCREEN_CHAT_TITLE),
        ) {
            val closeHandler = LocalCloseHandler.current
            val viewModel = remember(closeHandler) {
                ChatComponent(
                    componentContext = DefaultComponentContext(
                        lifecycle = lifecycleRegistry,
                        backHandler = backDispatcher,
                    ),
                    onBack = {
                        closeHandler.close()
                    },
                )
            }

            BackController(backDispatcher)
            LifecycleController(lifecycleRegistry)

            ChatScreen(viewModel)
        }
    }
}

