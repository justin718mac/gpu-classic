/*
 * Copyright (c) 2018, Adam <Adam@sigterm.info>
 * Copyright (c) 2026, GPU Classic contributors
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
#version 330

//#define FRAG_UVS
//#define ZBUF_DEBUG

#include colorblind_mode

uniform sampler2DArray textures;
uniform float brightness;
uniform float colorBanding;  // Classic: 1 = original banded shading, 0 = smooth
uniform vec4 fogColor;
uniform float textureLightMode;

// Classic: fog shaping. Values match the FogCurve and FogStyle enums (ordinal order).
uniform int fogCurve;  // 0 linear, 1 smooth, 2 exponential
uniform int fogStyle;  // 0 smooth, 1 banded, 2 dithered
uniform int fogBands;  // number of bands for the banded style

// Classic: colour depth reduction. Shades per channel minus one, e.g. 31 for 5 bits.
// 255 in every channel means full colour, so no reduction happens.
uniform vec3 colorLevels;
uniform int ditherSize;  // Bayer matrix size: 0 (off), 2, 4 or 8

in vec4 fColor;
noperspective centroid in float fHsl;
flat in int fTextureId;
in vec2 fUv;
in float fFogAmount;
#ifdef ZBUF_DEBUG
in float fDepth;
#endif

out vec4 FragColor;

#include "hsl_to_rgb.glsl"

#if COLORBLIND_MODE > 0
#include "colorblind.glsl"
#endif

// Classic: ordered-dither threshold in [0, 1) for this pixel.
//
// Builds the classic Bayer matrix of size n (2, 4 or 8) on the fly by interleaving
// the bits of x and y. gl_FragCoord is in scene-FBO pixels, so when the scene is
// pixelated the pattern is pixelated with it, just like a low-resolution screen.
float bayerThreshold(int n) {
  int x = int(gl_FragCoord.x) % n;
  int y = int(gl_FragCoord.y) % n;
  int bits = n == 8 ? 3 : (n == 4 ? 2 : 1);
  int v = 0;
  for (int b = 0; b < 3; b++) {
    if (b >= bits) break;
    int xb = (x >> b) & 1;
    int yb = (y >> b) & 1;
    int shift = 2 * (bits - 1 - b);
    v |= ((xb ^ yb) << (shift + 1)) | (yb << shift);
  }
  return (float(v) + 0.5) / float(n * n);
}

// Classic: reshapes the linear 0..1 fog amount from the vertex shader.
float shapeFog(float f) {
  if (fogCurve == 1) {
    f = smoothstep(0.0, 1.0, f);
  } else if (fogCurve == 2) {
    // (e^(kf) - 1) / (e^k - 1): thin at first, then closes in near the edge
    const float k = 4.0;
    f = (exp(k * f) - 1.0) / (exp(k) - 1.0);
  }

  if (fogStyle == 1) {
    // Banded: round down to one of fogBands hard steps
    f = floor(f * float(fogBands)) / float(fogBands);
  } else if (fogStyle == 2) {
    // Dithered: each pixel is either fully fogged or not, and the share of fogged
    // pixels follows the fog amount. Uses the chosen dither size, or 4x4 if off.
    f = f > bayerThreshold(ditherSize > 0 ? ditherSize : 4) ? 1.0 : 0.0;
  }
  return f;
}

// Classic: reduces the colour to the configured number of shades per channel,
// optionally dithering between neighbouring shades instead of rounding.
vec3 reduceColorDepth(vec3 rgb) {
  if (all(greaterThanEqual(colorLevels, vec3(255.0)))) {
    return rgb;  // full colour: nothing to do
  }
  float t = ditherSize > 0 ? bayerThreshold(ditherSize) : 0.5;
  return floor(clamp(rgb, 0.0, 1.0) * colorLevels + t) / colorLevels;
}

#ifdef ZBUF_DEBUG
float linear_depth(float depth) {
  // depth is computed as 100/z, solve for z
  float z = 100 / depth;
  return 1 - z / 10000;  // we don't have a far plane, but the client uses 10000
}
#endif

void main() {
  vec4 c;

  if (fTextureId > 0) {
    int textureIdx = fTextureId - 1;

    vec4 textureColor = texture(textures, vec3(fUv, float(textureIdx)));
    vec4 textureColor0 = textureLod(textures, vec3(fUv, float(textureIdx)), 0.f);

    if (textureColor0.a < 1.f)
      discard;

    textureColor = vec4(textureColor.rgb, 1.f);

    textureColor = pow(textureColor, vec4(brightness, brightness, brightness, 1.f));

    // textured triangles hsl is a 7 bit lightness 2-126
    float light = fHsl / 127.f;
    vec3 mul = (1.f - textureLightMode) * vec3(light) + textureLightMode * fColor.rgb;
    c = textureColor * vec4(mul, fColor.a);
  } else {
    // pick interpolated hsl or rgb depending on smooth banding setting
    vec3 hsl = vec3(int(fHsl) >> 10 & 63, int(fHsl) >> 7 & 7, int(fHsl) & 127);
    // Classic: colorBanding = 1 is the original renderer's stepped shading
    vec3 rgb = mix(fColor.rgb, hslToRgb(hsl), colorBanding);
    c = vec4(rgb, fColor.a);
  }

#if COLORBLIND_MODE > 0
  c.rgb = colorblind(c.rgb);
#endif

  vec3 mixedColor = mix(c.rgb, fogColor.rgb, shapeFog(fFogAmount));
  FragColor = vec4(reduceColorDepth(mixedColor), c.a);

#ifdef FRAG_UVS
  if (fTextureId > 0) {
    FragColor = vec4(fUv.x, 0, fUv.y, 1);
  }
#endif

#ifdef ZBUF_DEBUG
  float dc = linear_depth(fDepth);
  if (dc > 1.0) {
    FragColor = vec4(1, 0, 0, 1);
  } else if (dc < -1.0) {
    FragColor = vec4(0, 0, 1, 1);
  } else if (dc < 0.0) {
    FragColor = vec4(0, 1, 0, 1);
  } else {
    FragColor = vec4(dc, dc, dc, 1);
  }
#endif
}
