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
 * Limits how many shades each colour channel can show, imitating older display
 * hardware. Combine with {@link DitherMode} to blend between the remaining shades.
 */
@Getter
@RequiredArgsConstructor
public enum ColorDepth
{
	FULL("Full (24-bit)", 8, 8, 8),
	HIGH_COLOR_16("High colour (16-bit)", 5, 6, 5),
	HIGH_COLOR_15("High colour (15-bit)", 5, 5, 5),
	COLOR_12("12-bit", 4, 4, 4),
	COLOR_9("9-bit", 3, 3, 3);

	private final String name;
	private final int redBits;
	private final int greenBits;
	private final int blueBits;

	/** True when no colour reduction happens at all. */
	public boolean isFull()
	{
		return this == FULL;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
