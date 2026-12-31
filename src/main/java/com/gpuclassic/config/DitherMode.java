/*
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
package com.gpuclassic.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Ordered (Bayer) dithering pattern. Dithering hides the steps between shades by
 * mixing neighbouring pixels, the way old software renderers did. The pattern is
 * applied per scene pixel, so it gets chunkier along with {@link PixelationMode}.
 */
@Getter
@RequiredArgsConstructor
public enum DitherMode
{
	OFF("Off", 0),
	BAYER_2("Bayer 2x2", 2),
	BAYER_4("Bayer 4x4", 4),
	BAYER_8("Bayer 8x8", 8);

	private final String name;

	/** Side length of the Bayer matrix, or 0 for none. Passed straight to the shader. */
	private final int size;

	@Override
	public String toString()
	{
		return name;
	}
}
