# TouchController 的静默转头机制

## 起源

这个机制起源于 [#148](https://github.com/TouchController/TouchController/discussions/148) 和 [#153](https://github.com/TouchController/TouchController/discussions/153)，其主要内容是 TouchController 无法在正确的位置进行某些交互，其典型例子便是使用水桶放水。这是因为在某些情况下，Minecraft 的服务端（对于单人游戏，会使用内置服务端）没有使用 TouchController 提供的目标位置。

为了让水桶等物品的交互方向正确，TouchController 加入了静默转头的机制（具体机制见下一节），并且可以在“[需要修正使用方向的物品](../gui/config-screen/tab/item.md)”中配置。通过适当配置，您甚至可以完成一些基岩版中做不到的操作。在基岩版中，使用末影珍珠会直接向准星方向扔出，即使未启用分离控制。但如果您在 TouchController 中将末影珍珠加入静默转头物品表，您就可以实现“指哪打哪”的投掷效果。

## 机制

未开启分离控制时，手持“[需要修正使用方向的物品](../gui/config-screen/tab/item.md)”中的物品，点击屏幕进行交互后 TouchController 会进行转头，使准星对准点击的方向 -> 交互 -> 然后再恢复原位。这一切都在一帧之内完成，这样您的客户端或服务器内其他玩家的客户端都不会渲染您的转头动作。
