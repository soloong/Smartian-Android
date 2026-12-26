# Smartian Library · 文章与源码对照

[English README](../README.md) · [中文 README](../README.zh-CN.md)

The library keeps one implementation per distinct effect. Related fragments, XML examples and the original explanations remain in the articles.

库内按效果整理可调用的实现。同一效果的步骤片段、XML 示例和实现解析可在原文章中查看。

| Article / 文章 | Library entry points / 库入口 |
| --- | --- |
| [Android LayoutManager打造最好用的吸顶效果](../articles/views/sticky-headers.md) | [`StickyGridLayoutManager`](../smartian/src/main/java/io/github/soloog/smartian/views/StickyGridLayoutManager.java) |
| [Android TextView性能与文本展示优化](../articles/views/textview-performance.md) | [`BoringTextView`](../smartian/src/main/java/io/github/soloog/smartian/views/BoringTextView.java), [`TextAlignTextView`](../smartian/src/main/java/io/github/soloog/smartian/views/TextAlignTextView.java) |
| [Android 使用TextView实现验证码输入框](../articles/views/verification-code-input.md) | [`EditableTextView`](../smartian/src/main/java/io/github/soloog/smartian/views/EditableTextView.java) |
| [Android 自定义理化表达式效果](../articles/views/formula-text.md) | [`MathExpressTextView`](../smartian/src/main/java/io/github/soloog/smartian/views/MathExpressTextView.java) |
| [Android 自定义液晶体数字](../articles/views/lcd-digits.md) | [`ClockNumberView`](../smartian/src/main/java/io/github/soloog/smartian/views/ClockNumberView.java) |
| [Android 实现自定义线头](../articles/geometry/custom-line-caps.md) | [`SectionPointerMeterView`](../smartian/src/main/java/io/github/soloog/smartian/geometry/SectionPointerMeterView.java) |
| [Android Region碰撞检测问题优化](../articles/geometry/region-collision.md) | [`RegionView`](../smartian/src/main/java/io/github/soloog/smartian/geometry/RegionView.java) |
| [Android 3D球面贴图](../articles/geometry/sphere-texture.md) | [`Smartian3D3View`](../smartian/src/main/java/io/github/soloog/smartian/geometry/Smartian3D3View.java) |
| [Android 文字描边动效，祝福母亲节](../articles/geometry/text-outline-animation.md) | [`FontPathToPointsView`](../smartian/src/main/java/io/github/soloog/smartian/geometry/FontPathToPointsView.java) |
| [Android 马赛克绘制方法](../articles/bitmaps/mosaic.md) | [`MosaicView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/MosaicView.java), [`BitmapMosaicView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/BitmapMosaicView.java) |
| [Android 放大镜窥视效果](../articles/bitmaps/magnifier.md) | [`ScaleBigView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/ScaleBigView.java), [`PeekMagnifierView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/PeekMagnifierView.java) |
| [Android 闪烁描边效果](../articles/bitmaps/flashing-outline.md) | [`ViewHighLight`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/ViewHighLight.java) |
| [Android 裸眼凸面镜效果实现](../articles/bitmaps/convex-lens.md) | [`ConvexLensView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/ConvexLensView.java) |
| [Android 视频图像实时文字化](../articles/bitmaps/video-to-text.md) | [`WordBitmapView`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/WordBitmapView.java) |
| [Android Bitmap亮度调节、灰度化、二值化、相似距离实现](../articles/bitmaps/bitmap-image-processing.md) | [`BitmapUtil`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/BitmapUtil.java), [`PerceptualHash`](../smartian/src/main/java/io/github/soloog/smartian/bitmaps/PerceptualHash.java) |
| [Android 自定义队列式动画](../articles/animation/sequential-animation.md) | [`MatrixLearningView`](../smartian/src/main/java/io/github/soloog/smartian/animation/MatrixLearningView.java), [`MatrixCircleLearningView`](../smartian/src/main/java/io/github/soloog/smartian/animation/MatrixCircleLearningView.java) |
| [Android 录音监听动画效果](../articles/animation/listening-animation.md) | [`SpeechRadarView`](../smartian/src/main/java/io/github/soloog/smartian/animation/SpeechRadarView.java) |
| [Android 四种常见的loading效果](../articles/animation/loading-effects.md) | [`LoadingView`](../smartian/src/main/java/io/github/soloog/smartian/animation/LoadingView.java), [`FluidLoadingView`](../smartian/src/main/java/io/github/soloog/smartian/animation/FluidLoadingView.java), [`ParticleShaderView`](../smartian/src/main/java/io/github/soloog/smartian/animation/ParticleShaderView.java) |
| [Android 心跳效果](../articles/animation/heartbeat.md) | [`HeartBeatView`](../smartian/src/main/java/io/github/soloog/smartian/animation/HeartBeatView.java) |
| [Android 红红火火的龙年，燃烧起来吧](../articles/animation/flame-particles.md) | [`FireView`](../smartian/src/main/java/io/github/soloog/smartian/animation/FireView.java), [`CircleFireView`](../smartian/src/main/java/io/github/soloog/smartian/animation/CircleFireView.java) |
| [Android 基于绘制缓冲的烟花效果实现](../articles/animation/buffered-fireworks.md) | [`FireExploreView`](../smartian/src/main/java/io/github/soloog/smartian/animation/FireExploreView.java) |
| [Android 点阵体文字动效，祝福永远的女神](../articles/animation/dot-matrix-text.md) | [`WordParticleView`](../smartian/src/main/java/io/github/soloog/smartian/animation/WordParticleView.java) |
| [Android 基于绘制缓冲的代码雨效果](../articles/animation/buffered-code-rain.md) | [`CodeRainView`](../smartian/src/main/java/io/github/soloog/smartian/animation/CodeRainView.java) |
