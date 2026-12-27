# Smartian-Android

[English](README.md) · **简体中文**

这是[时光少年](https://juejin.cn/user/923245500710296)的 Android UI 与图形技术文章集，共 **23 篇**。从一个验证码输入框如何处理光标，到烟花拖尾为什么需要保留上一帧，每篇文章都从具体效果出发，记录实现过程、取舍与踩坑经验。

点标题可读仓库内的中文全文、原始代码片段和配图，并可回到掘金原文。

[下载 AAR](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-v0.1.0.aar) · [下载 Demo APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk) · [版本说明与校验文件](https://github.com/soloong/Smartian-Android/releases/tag/v0.1.0)

## 动效预览

点击原文动图即可查看实现。

| [列表滚动中的吸顶效果](articles/views/sticky-headers.md) | [带淡出拖尾的代码雨](articles/animation/buffered-code-rain.md) |
| :---: | :---: |
| <a href="articles/views/sticky-headers.md"><img src="docs/previews/sticky-header.gif" width="200" alt="列表滚动中的吸顶效果"></a> | <a href="articles/animation/buffered-code-rain.md"><img src="docs/previews/code-rain.gif" width="200" alt="带淡出拖尾的代码雨"></a> |
| [文字轮廓描边动效](articles/geometry/text-outline-animation.md) | [带持续拖尾的烟花](articles/animation/buffered-fireworks.md) |
| <a href="articles/geometry/text-outline-animation.md"><img src="docs/previews/glyph-outline.gif" width="200" alt="文字轮廓描边动效"></a> | <a href="articles/animation/buffered-fireworks.md"><img src="docs/previews/fireworks.gif" width="200" alt="带持续拖尾的烟花"></a> |

## 从想解决的问题读起

- **自定义文本组件**：先从[文字基线与上下标](articles/views/formula-text.md)入手，再读[单一文本缓冲区的验证码输入](articles/views/verification-code-input.md)和[TextView 布局与性能](articles/views/textview-performance.md)。
- **画复杂轮廓**：先读[自定义线头](articles/geometry/custom-line-caps.md)，再对照[Region 碰撞检测](articles/geometry/region-collision.md)与[字形描边](articles/geometry/text-outline-animation.md)，看看同一个 `PathMeasure` 怎样解决不同问题。
- **处理和绘制图片**：从[马赛克的网格采样](articles/bitmaps/mosaic.md)继续到[网格变形](articles/bitmaps/convex-lens.md)，或看[亮度、灰度、二值化与相似度](articles/bitmaps/bitmap-image-processing.md)。
- **组织连续动画**：先读[顺序与错峰时序](articles/animation/sequential-animation.md)和[加载效果](articles/animation/loading-effects.md)，再对照[烟花拖尾](articles/animation/buffered-fireworks.md)和[代码雨](articles/animation/buffered-code-rain.md)如何复用绘制缓冲。

## 接入 Library

`:smartian` 是 Java Android Library，最低支持 **Android 5.0 / API 21**。控件、几何绘制、位图处理和动画分别在 `io.github.soloog.smartian.views`、`.geometry`、`.bitmaps` 和 `.animation` 下。[源码对照表](docs/library.md) 可以按文章查找对应实现。

在同一个 Gradle 工程中使用时，在应用模块的依赖里添加 `implementation project(':smartian')`。如果通过 AAR 接入，可[直接下载](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-v0.1.0.aar)，也可以本地构建：

```sh
./gradlew :smartian:assembleRelease
```

将 AAR 放到应用模块的 `libs/`，声明依赖，并在应用工程中开启 AndroidX。下面使用 Release 下载的文件名。本地构建时，请将文件依赖中的名称改为 `smartian-release.aar`。

```groovy
dependencies {
    implementation files('libs/smartian-v0.1.0.aar')
    implementation 'androidx.recyclerview:recyclerview:1.2.1'
    implementation 'androidx.core:core:1.6.0'
}
```

```java
import io.github.soloog.smartian.bitmaps.BitmapUtil;
import io.github.soloog.smartian.bitmaps.ConvexLensView;

Bitmap grayscale = BitmapUtil.bitmap2GrayBitmap(original);
ConvexLensView lens = new ConvexLensView(context);
lens.setBitmap(grayscale);
```

传给控件的位图由调用方持有，显示期间需要保持有效。在主线程设置控件输入，位图转换和相似指纹计算可以在工作线程执行。吸顶组件支持纵向正序布局。文字两端对齐在 API 26 起采用系统排版，旧版本使用系统默认对齐。

## 运行 Android 示例

在 Android Studio 中打开仓库并运行 `demo`，应用 ID 是 `io.github.soloog.smartian`。顶部菜单包含 30 个直接调用 Library 的示例，可以体验两种放大镜、自定义文字、吸顶列表、图片处理和粒子效果。可重播或触发的示例会显示操作按钮。

以下截图来自 [v0.1.0 Demo APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk) 在 Android 5.0（API 21）模拟器上的实际运行。

| 字形描边 | 位图滤镜 | 滚动时的列表吸顶 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/glyph-outlines.png" width="210" alt="字形描边"> | <img src="docs/screenshots/bitmap-filters.png" width="210" alt="位图滤镜"> | <img src="docs/screenshots/sticky-headers.png" width="210" alt="滚动时的列表吸顶"> |

已安装 JDK 11 和 Android SDK 32 时，可在终端执行：

```sh
./gradlew :smartian:lintDebug :demo:assembleDebug
```

也可以[直接下载 Debug APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk)。本地构建的 APK 输出到 `demo/build/outputs/apk/debug/demo-debug.apk`。连接测试设备后可执行 `./gradlew :demo:connectedDebugAndroidTest`，检查示例切换和位图处理。

## 全部文章

### 文本与自定义控件

| 文章 | 阅读重点 |
| --- | --- |
| [Android LayoutManager打造最好用的吸顶效果](articles/views/sticky-headers.md) | 从子项填充、滚动和重新布局理解吸顶。接入时重点检查回收、数据刷新与滚动位置恢复。 |
| [Android TextView性能与文本展示优化](articles/views/textview-performance.md) | 从跑马灯和按行绘制入手看文本开销，再读 Unicode 混排。原文性能数据对应当时的测试条件。 |
| [Android 使用TextView实现验证码输入框](articles/views/verification-code-input.md) | 保留单一文本缓冲区，自绘格子、选区和光标。接入时验证输入法、粘贴、焦点和无障碍。 |
| [Android 自定义理化表达式效果](articles/views/formula-text.md) | 从文字测量和基线推导上下标位置，适合简单的数学和化学表达式。 |
| [Android 自定义液晶体数字](articles/views/lcd-digits.md) | 用位掩码表示数字需要点亮的笔画，通过可复用的矢量 Path 绘制表盘数字。 |

### 路径、几何与变换

| 文章 | 阅读重点 |
| --- | --- |
| [Android 实现自定义线头](articles/geometry/custom-line-caps.md) | 对比三种系统线帽，再用叠画线条做分段进度和端点造型。 |
| [Android Region碰撞检测问题优化](articles/geometry/region-collision.md) | 用 Region 做快速排除，再沿路径采样细查。精度受采样步长和整数坐标影响。 |
| [Android 3D球面贴图](articles/geometry/sphere-texture.md) | 由球面点的坐标求局部朝向，用 Camera 与 Canvas 矩阵把图片旋转到球面切向。 |
| [Android 文字描边动效，祝福母亲节](articles/geometry/text-outline-animation.md) | 提取字形 Path，用 nextContour 遍历轮廓，再采样做描边动效。跨设备造型一致时需固定字体。 |

### 位图、Shader 与图像处理

| 文章 | 阅读重点 |
| --- | --- |
| [Android 马赛克绘制方法](articles/bitmaps/mosaic.md) | 对比网格采样着色和关闭滤波后的先缩后放，观察两种方式生成的硬边色块。 |
| [Android 放大镜窥视效果](articles/bitmaps/magnifier.md) | 同时移动裁剪区域和 Shader 坐标，让放大镜内容跟随触点。 |
| [Android 闪烁描边效果](articles/bitmaps/flashing-outline.md) | 提取位图 alpha 蒙版，以扩张的轮廓绘制描边，再通过动画改变强度。 |
| [Android 裸眼凸面镜效果实现](articles/bitmaps/convex-lens.md) | 用 drawBitmapMesh 移动镜心周围网格顶点，理解网格密度和裁剪对变形的影响。 |
| [Android 视频图像实时文字化](articles/bitmaps/video-to-text.md) | 用 Shader 给字符网格着色，预计算字形尺寸，并通过双队列复用缓冲。 |
| [Android Bitmap亮度调节、灰度化、二值化、相似距离实现](articles/bitmaps/bitmap-image-processing.md) | 从 ColorMatrix 调亮和去色读到固定阈值、均值和 Otsu 二值化，再看基于 DCT 的感知哈希及汉明距离。 |

### 动画、粒子与绘制缓冲

| 文章 | 阅读重点 |
| --- | --- |
| [Android 自定义队列式动画](articles/animation/sequential-animation.md) | 用时长与相位差安排顺序，并比较间歇触发与首尾衔接的效果。 |
| [Android 录音监听动画效果](articles/animation/listening-animation.md) | 将录音幅度映射到监听动画，在一轮过渡结束后有序切换到处理中状态。 |
| [Android 四种常见的loading效果](articles/animation/loading-effects.md) | 结合队列式动画理解缓冲、流体和粒子扩散，重点关注周期结束时如何接下一轮。 |
| [Android 心跳效果](articles/animation/heartbeat.md) | 用数学曲线构建心形，做矩阵变换和裁剪，再叠加缩放与粒子绘制。 |
| [Android 红红火火的龙年，燃烧起来吧](articles/animation/flame-particles.md) | 把粒子生命周期、颜色渐变和混合方式组合成火焰，另附双发射器绕环的实现。 |
| [Android 基于绘制缓冲的烟花效果实现](articles/animation/buffered-fireworks.md) | 把上帧像素保存在缓冲里，通过逐帧衰减保留拖尾，结合绘制面积和线程策略控制开销。 |
| [Android 点阵体文字动效，祝福永远的女神](articles/animation/dot-matrix-text.md) | 把字形轮廓映射为可着色的点阵，再让点位动起来，并比较文字与表情符的着色思路。 |
| [Android 基于绘制缓冲的代码雨效果](articles/animation/buffered-code-rain.md) | 按列推进字符，在保留的位图上逐帧压暗旧内容，观察缓冲分辨率对画质和开销的影响。 |

## 关于这份归档

文章发表于 2023 年 11 月至 2024 年 5 月。归档保留作者署名、发布日期、掘金原文入口与代码片段，统一 GitHub 上的标题层级和代码块格式。收录文章之间的引用改为仓库内链接。归档文章中的配图沿用原图链接，README 的动图保存在仓库内。

文章代码基于各自发表时的 Android 与 AndroidX 环境。接入项目前请结合目标设备核对 API、View 与 Surface 生命周期，并按实际负载测量性能。

如果发现链接失效、排版错乱或技术问题，欢迎在 Issue 中标明文章和小节。文章保留作者署名，第三方材料的权利归各权利方。

## 许可证

本项目采用 [MIT 许可证](LICENSE)，Copyright (c) 2026 soloong。

归档文章保留原作者署名，第三方材料的权利归各权利方所有。
