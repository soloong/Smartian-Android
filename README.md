# Smartian-Android

**English** · [简体中文](README.zh-CN.md)

Practical Android UI and graphics articles by [时光少年 (soloong)](https://juejin.cn/user/923245500710296). This collection brings **23 original articles** into one place, from measuring text and laying out sticky headers to rendering glyphs, manipulating bitmaps and animating particle trails.

The articles are available in their original Chinese. This English index explains what each article covers. Open a title for the full text, original code samples and source link.

[Download AAR](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-v0.1.0.aar) · [Download Demo APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk) · [Release notes and checksums](https://github.com/soloong/Smartian-Android/releases/tag/v0.1.0)

## Animated previews

Click an original article preview to read how the effect was built.

| [Sticky headers while scrolling](articles/views/sticky-headers.md) | [Code rain with fading trails](articles/animation/buffered-code-rain.md) |
| :---: | :---: |
| <a href="articles/views/sticky-headers.md"><img src="docs/previews/sticky-header.gif" width="200" alt="Sticky headers while scrolling"></a> | <a href="articles/animation/buffered-code-rain.md"><img src="docs/previews/code-rain.gif" width="200" alt="Code rain with fading trails"></a> |
| [Animated glyph outlines](articles/geometry/text-outline-animation.md) | [Fireworks with persistent trails](articles/animation/buffered-fireworks.md) |
| <a href="articles/geometry/text-outline-animation.md"><img src="docs/previews/glyph-outline.gif" width="200" alt="Animated glyph outlines"></a> | <a href="articles/animation/buffered-fireworks.md"><img src="docs/previews/fireworks.gif" width="200" alt="Fireworks with persistent trails"></a> |

## Start with a problem

- **Build a text component.** Start with [baselines and superscripts](articles/views/formula-text.md), then read [a single-buffer verification input](articles/views/verification-code-input.md) and [TextView layout and performance](articles/views/textview-performance.md).
- **Draw custom graphics.** Read [custom stroke caps](articles/geometry/custom-line-caps.md), then compare the roles of `Region` and `PathMeasure` in [collision detection](articles/geometry/region-collision.md) and [glyph contours](articles/geometry/text-outline-animation.md).
- **Process and render images.** Start with [mosaic sampling](articles/bitmaps/mosaic.md), then explore [mesh distortion](articles/bitmaps/convex-lens.md) or [bitmap filters and perceptual similarity](articles/bitmaps/bitmap-image-processing.md).
- **Build richer animations.** Read [staggered timelines](articles/animation/sequential-animation.md) before [loading indicators](articles/animation/loading-effects.md). Compare [fireworks](articles/animation/buffered-fireworks.md) and [code rain](articles/animation/buffered-code-rain.md) for two uses of a persistent frame buffer.

## Use the library

`:smartian` is a Java Android library with **Android 5.0 / API 21** as its minimum version. Its public packages are `io.github.soloog.smartian.views`, `.geometry`, `.bitmaps` and `.animation`. The [source index](docs/library.md) maps all 23 articles to runnable implementations.

If both modules are in the same Gradle build, add `implementation project(':smartian')` to the app module's dependencies. To consume the standalone AAR, [download it](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-v0.1.0.aar) or build it locally:

```sh
./gradlew :smartian:assembleRelease
```

Copy the AAR to the app module's `libs/` and declare its dependencies. The sample below uses the Release filename. If you build locally, use `smartian-release.aar` in the file dependency. Enable AndroidX in the consumer project.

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

Inputs passed to bitmap views remain caller-owned. Keep them valid while displayed and call input setters on the UI thread. Bitmap conversion and perceptual fingerprinting can run on a worker. Sticky headers support vertical forward layouts. Paragraph justification uses Android's text layout on API 26+ and its normal alignment on older versions.

## Run the Android demo

Open the repo in Android Studio and run `demo`. Its application ID is `io.github.soloog.smartian`. The gallery hosts 30 examples backed by the library, including both magnifiers, custom text, sticky headers, image filters, and particle effects. Select an example from the dropdown. A separate action button appears for effects that can be replayed or triggered.

Screenshots from the [v0.1.0 Demo APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk) running on an Android 5.0 (API 21) emulator.

| Glyph outlines | Bitmap filters | Sticky headers while scrolling |
| :---: | :---: | :---: |
| <img src="docs/screenshots/glyph-outlines.png" width="210" alt="Glyph outlines"> | <img src="docs/screenshots/bitmap-filters.png" width="210" alt="Bitmap filters"> | <img src="docs/screenshots/sticky-headers.png" width="210" alt="Sticky headers while scrolling"> |

With JDK 11 and Android SDK 32 installed:

```sh
./gradlew :smartian:lintDebug :demo:assembleDebug
```

You can also [download the debug APK](https://github.com/soloong/Smartian-Android/releases/download/v0.1.0/smartian-demo-v0.1.0.apk) directly. Local builds write the debug APK to `demo/build/outputs/apk/debug/demo-debug.apk`. To exercise the gallery and bitmap checks on a connected test device, run `./gradlew :demo:connectedDebugAndroidTest`.

## Article index

### Text and custom views

| Article | What you’ll learn |
| --- | --- |
| [Sticky headers with RecyclerView LayoutManager](articles/views/sticky-headers.md) | Follow child fill, scroll and relayout before pinning headers within the layout manager. Check recycling, adapter updates and scroll restoration when adapting the example. |
| [TextView performance and text layout](articles/views/textview-performance.md) | Compare marquee and manual drawing, then study line layout and mixed Unicode text. Treat the original timing results as measurements of the author’s setup. |
| [Verification code input with one TextView](articles/views/verification-code-input.md) | Keep editing in a single text buffer and draw individual slots, selection and cursor yourself. Validate IME, paste, focus and accessibility before shipping. |
| [Drawing superscripts and subscripts](articles/views/formula-text.md) | Use text measurement and baselines to place superscripts and subscripts in compact math and chemistry expressions. |
| [Drawing segmented LCD digits](articles/views/lcd-digits.md) | Map digits to segment bit masks, then draw reusable vector Paths for watch and instrument displays. |

### Paths, geometry and transforms

| Article | What you’ll learn |
| --- | --- |
| [Custom line caps on Android Canvas](articles/geometry/custom-line-caps.md) | Compare the three built-in stroke caps, then layer strokes to draw a segmented progress indicator with custom ends. |
| [Collision detection with Region and PathMeasure](articles/geometry/region-collision.md) | Use Region for broad rejection and sample a moving path for a finer check. Sampling accuracy depends on step size and integer coordinates. |
| [Mapping images onto a sphere in Canvas](articles/geometry/sphere-texture.md) | Derive local tangent angles and compose Camera and Canvas transforms to orient images along a sphere. |
| [Animated glyph outlines with PathMeasure](articles/geometry/text-outline-animation.md) | Extract glyph paths, traverse every contour with nextContour, and animate sampled points. Use a consistent typeface if the same outline is required across devices. |

### Bitmaps, shaders and image processing

| Article | What you’ll learn |
| --- | --- |
| [Mosaic rendering on Android](articles/bitmaps/mosaic.md) | Compare grid color sampling with downscaling and upscaling without bitmap filtering to produce hard pixel edges. |
| [A touch-driven magnifier with BitmapShader](articles/bitmaps/magnifier.md) | Move a clipped lens over an image and translate the shader so the magnified content tracks the touch point. |
| [Flashing outlines from bitmap alpha](articles/bitmaps/flashing-outline.md) | Extract the alpha mask, expand the silhouette and vary the outline intensity over time. |
| [Convex lens distortion with drawBitmapMesh](articles/bitmaps/convex-lens.md) | Displace mesh vertices around a lens center and inspect how mesh density and clipping affect the distortion. |
| [Rendering video frames as text](articles/bitmaps/video-to-text.md) | Use a shader to color a glyph grid, precompute glyph metrics and reuse frame buffers through queues. |
| [Bitmap brightness, grayscale, thresholding and perceptual similarity](articles/bitmaps/bitmap-image-processing.md) | Compare ColorMatrix transforms, fixed and adaptive-to-image thresholds, and a DCT-based perceptual hash with Hamming distance. Similarity scores depend on the image set and threshold. |

### Animation, particles and frame buffers

| Article | What you’ll learn |
| --- | --- |
| [Sequencing and staggering Canvas animations](articles/animation/sequential-animation.md) | Build a staggered timeline with duration and phase offsets, then compare abrupt and continuous transitions. |
| [Listening and processing animations for voice input](articles/animation/listening-animation.md) | Use amplitude to drive the listening animation and synchronize state changes with the transition to processing. |
| [Four loading effects on Android](articles/animation/loading-effects.md) | Explore buffer-style, fluid and particle loaders in the context of the sequencing article and its timing rules. |
| [A particle heartbeat with Canvas](articles/animation/heartbeat.md) | Draw a heart from a mathematical curve, transform and clip the path, then animate scale and particle compositing. |
| [Flame effects with particle emitters](articles/animation/flame-particles.md) | Combine particle lifetimes, color changes and blend modes. The second example moves two emitters around a ring. |
| [Fireworks with a persistent drawing buffer](articles/animation/buffered-fireworks.md) | Reuse earlier pixels for trails, decay them over time, then profile draw size and rendering cost. |
| [Animating text as a dot matrix](articles/animation/dot-matrix-text.md) | Turn glyph outlines into a sampled grid and animate its points. The article also explores coloring text and emoji. |
| [Code rain with a persistent drawing buffer](articles/animation/buffered-code-rain.md) | Fade a persistent bitmap while adding new glyphs by column. Compare buffer resolution with output quality and drawing cost. |

## About this archive

The collection spans November 2023 to May 2024. Each article keeps the original byline, publication date and Juejin link. Headings and code fences were normalized for GitHub, and references between included articles now point to the local copies. Images embedded in the archived articles use their original URLs. The README previews are stored in this repository.

The article snippets reflect their original Android and AndroidX environments. When adapting them, check the API levels, view and surface lifecycle, and performance on your target devices.

If you spot a broken link, formatting issue or technical correction, please open an issue with the article and section name. The articles are attributed to the original author. Third-party material retains its respective rights.

## License

This project is licensed under the [MIT License](LICENSE).

Copyright (c) 2026 soloong

The archived articles retain the original author's attribution, and third-party material retains its respective rights.
