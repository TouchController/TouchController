# TouchController 常见问题

## 进入自定义布局之后“控件重叠”

如果您切换到自定义布局，并添加了一些控件后遇到这样的问题：

<img src="assets/2026-10-15_04.14.51.png" alt="添加的控件与布局自带的控件重叠" width="600">

但您在自定义布局中看到的控件是这样的：

<img src="assets/2026-10-15_04.25.27.png" alt="自定义布局中显示的控件" width="600">

实际上，上图展示的仅仅是一个名为“Control”的图层中的控件，除此之外，TouchController 还会渲染另外一个图层：

<img src="assets/2026-10-15_04.34.30.png" alt="另一个图层中显示的控件" width="600">

这个图层名为“Normal”，在游戏内通常会与“Control”同时显示。

您需要做的，就是打开边栏中的图层标签页：

<img src="assets/2026-10-15_04.37.21.png" alt="边栏为图层标签页" width="600">

然后参考[图层系统](../mechanism/custom-layout/layer-system.md) TODO

## 提示“代理未连接”

- 请检查使用的启动器、平台是否支持 TouchController。（您可以在本 Wiki 的[《游玩须知》](./quickstart.md)中查看支持平台、启动器）
- 如果启动器支持 TouchController，请确保启动器为最新版本。
- 您可以[点击这里](https://github.com/TouchController/TouchController/issues/new?template=feature_request.yml)请求支持一个平台或者启动器，iOS 平台将在未来添加支持。
- 如果您使用的启动器、平台都支持 TouchController，但仍提示“代理未连接”，您可以尝试[点击这里](https://github.com/TouchController/TouchController/issues/new?template=bug_report.yml)反馈一个 bug。
