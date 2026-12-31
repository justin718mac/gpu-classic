# GPU Classic

A RuneLite plugin that renders Old School RuneScape on the GPU while keeping the
look of the original software renderer: chunky pixels, banded shading, vertex
snapping and sharp textures. It also adds the long draw distance and fog that only
GPU rendering makes possible.

It started as a copy of RuneLite's built-in GPU plugin. Every change from the
original is marked with a `Classic:` comment in the code.

## Features

**Classic look**
- Pixelation: draws the 3D scene at a lower resolution with crisp square pixels,
  from 2x to 8x (3x by default). The interface is never pixelated.
- Zoom-out detail: pixel blocks shrink as you zoom out, so the world keeps its
  detail instead of turning blocky.
- Colour banding strength, from the original stepped shading (100) to smooth (0)
- Classic vertex snapping
- Texture filtering (0 = classic sharp textures)
- Bright textures

**View distance**
- Draw distance up to 184 tiles (the original renderer stops at 25)
- Extended map loading
- Hide unrelated maps

**Fog**
- Fog depth
- Fog colour: match the sky, classic black, or a custom colour
- Fog curve: linear, smooth or exponential
- Fog style: smooth, banded (hard steps) or dithered (stippled retro fade)

**Retro colour**
- Colour depth: 16-, 15-, 12- or 9-bit colour
- Ordered (Bayer) dithering, 2x2, 4x4 or 8x8

**Display and performance**
- Anti-aliasing (off by default, and ignored while pixelation is on)
- UI scaling mode (Bicubic (Mitchell) by default)
- Colourblindness correction
- Unlock FPS, vsync, FPS target and render threads

## Requirements

- Windows, Linux or macOS. On macOS, draw distance above 25 tiles may not work,
  the same as the stock GPU plugin.
- A graphics card with OpenGL 3.3 or newer.
- Java 11 or newer to build (the plugin itself targets Java 11).

## Build and run (developer client)

See [SETUP.md](SETUP.md) for a step-by-step guide from a fresh Windows PC.

Short version:

```
gradlew run
```

This starts a RuneLite developer client with GPU Classic loaded. Only one renderer
can run at a time, so GPU Classic turns the stock "GPU" plugin off when it starts.

## Project layout

```
src/main/java/com/gpuclassic/
  GpuClassicPlugin.java      the renderer (based on the stock GPU plugin)
  GpuClassicConfig.java      all settings shown in the panel
  config/                    setting option lists (pixelation, fog, colour depth...)
  ...                        scene and model upload code, unchanged from upstream
src/main/resources/com/gpuclassic/
  vert.glsl, frag.glsl       scene shaders; frag.glsl holds the classic-look effects
  vertui.glsl, fragui.glsl   interface shaders
src/test/java/com/gpuclassic/
  GpuClassicPluginTest.java  launches the developer client
```

## License

BSD 2-Clause. See [LICENSE](LICENSE).
