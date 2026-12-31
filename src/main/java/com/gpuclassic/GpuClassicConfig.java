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
package com.gpuclassic;

import com.gpuclassic.config.AntiAliasingMode;
import com.gpuclassic.config.ColorBlindMode;
import com.gpuclassic.config.ColorDepth;
import com.gpuclassic.config.DitherMode;
import com.gpuclassic.config.FogColorMode;
import com.gpuclassic.config.FogCurve;
import com.gpuclassic.config.FogStyle;
import com.gpuclassic.config.PixelationMode;
import com.gpuclassic.config.UIScalingMode;
import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import static com.gpuclassic.GpuClassicPlugin.MAX_DISTANCE;
import static com.gpuclassic.GpuClassicPlugin.MAX_FOG_DEPTH;

/**
 * Settings shown in the GPU Classic config panel.
 *
 * The defaults aim for the original look of the game (the CPU renderer) with a much
 * longer view distance. Every "classic" effect can be turned down or off.
 *
 * Do not rename a keyName once the plugin is published: that silently resets the
 * setting for every user. Add a migration instead.
 */
@ConfigGroup(GpuClassicConfig.GROUP)
public interface GpuClassicConfig extends Config
{
	String GROUP = "gpuclassic";

	// ------------------------------------------------------------------ sections

	@ConfigSection(
		name = "View distance",
		description = "How far you can see and how much of the map is loaded.",
		position = 1
	)
	String viewSection = "viewSection";

	@ConfigSection(
		name = "Fog",
		description = "Fog at the edge of the view.",
		position = 2
	)
	String fogSection = "fogSection";

	@ConfigSection(
		name = "Classic look",
		description = "Effects that recreate the original software-rendered graphics.",
		position = 0
	)
	String classicSection = "classicSection";

	@ConfigSection(
		name = "Retro colour",
		description = "Optional colour reduction and dithering, like older display hardware.",
		position = 3
	)
	String colorSection = "colorSection";

	@ConfigSection(
		name = "Display",
		description = "Anti-aliasing, interface scaling and accessibility.",
		position = 4
	)
	String displaySection = "displaySection";

	@ConfigSection(
		name = "Performance",
		description = "Frame rate and render threads.",
		position = 5
	)
	String performanceSection = "performanceSection";

	// ------------------------------------------------------------ view distance

	@Range(max = MAX_DISTANCE)
	@ConfigItem(
		keyName = "drawDistance",
		name = "Draw distance",
		description = "How many tiles away the scene is drawn. The original renderer stops at 25.",
		position = 0,
		section = viewSection
	)
	default int drawDistance()
	{
		return 50;
	}

	@Range(max = 5)
	@ConfigItem(
		keyName = "expandedMapLoadingChunks",
		name = "Extended map loading",
		description = "Extra map area to load, in 8-tile chunks. Needed for large draw distances.",
		position = 1,
		section = viewSection
	)
	default int expandedMapLoadingZones()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "hideUnrelatedMaps",
		name = "Hide unrelated maps",
		description = "Hide map areas you shouldn't be able to see from where you are.",
		position = 2,
		section = viewSection
	)
	default boolean hideUnrelatedMaps()
	{
		return true;
	}

	// ---------------------------------------------------------------------- fog

	@Range(max = MAX_FOG_DEPTH)
	@ConfigItem(
		keyName = "fogDepth",
		name = "Fog depth",
		description = "How many tiles before the edge of the view the fog starts. 0 turns fog off.",
		position = 0,
		section = fogSection
	)
	default int fogDepth()
	{
		return 20;
	}

	@ConfigItem(
		keyName = "fogColorMode",
		name = "Fog colour",
		description = "Where the fog takes its colour from.",
		position = 1,
		section = fogSection
	)
	default FogColorMode fogColorMode()
	{
		return FogColorMode.SKY;
	}

	@ConfigItem(
		keyName = "customFogColor",
		name = "Custom fog colour",
		description = "Fog colour used when 'Fog colour' is set to Custom.",
		position = 2,
		section = fogSection
	)
	default Color customFogColor()
	{
		return new Color(0x6F7F8F);
	}

	@ConfigItem(
		keyName = "fogCurve",
		name = "Fog curve",
		description = "How quickly the fog thickens towards the edge of the view.",
		position = 3,
		section = fogSection
	)
	default FogCurve fogCurve()
	{
		return FogCurve.LINEAR;
	}

	@ConfigItem(
		keyName = "fogStyle",
		name = "Fog style",
		description = "Smooth blend, hard bands, or a stippled retro fade.",
		position = 4,
		section = fogSection
	)
	default FogStyle fogStyle()
	{
		return FogStyle.SMOOTH;
	}

	@Range(min = 2, max = 16)
	@ConfigItem(
		keyName = "fogBands",
		name = "Fog bands",
		description = "Number of bands when 'Fog style' is Banded.",
		position = 5,
		section = fogSection
	)
	default int fogBands()
	{
		return 6;
	}

	// ------------------------------------------------------------- classic look

	@ConfigItem(
		keyName = "pixelation",
		name = "Pixelation",
		description = "Draw the 3D scene at a lower resolution with crisp square pixels."
			+ " Higher values give bigger blocks. The interface is never pixelated."
			+ " Anti-aliasing is turned off while this is on.",
		position = 0,
		section = classicSection
	)
	default PixelationMode pixelation()
	{
		return PixelationMode.X3;
	}

	@Range(max = 100)
	@ConfigItem(
		keyName = "zoomOutDetail",
		name = "Zoom-out detail",
		description = "Shrinks the pixel blocks as you zoom out, so the world keeps its detail instead of"
			+ " getting blockier. 0% keeps blocks a fixed size on screen; 100% keeps them a fixed size"
			+ " relative to the world. Blocks are full size at the default zoom and never get"
			+ " bigger than the Pixelation setting.",
		position = 1,
		section = classicSection
	)
	default int zoomOutDetail()
	{
		return 100;
	}

	@Range(max = 100)
	@ConfigItem(
		keyName = "colorBanding",
		name = "Colour banding",
		description = "Strength of the original renderer's stepped shading. 100 is the original look, 0 is fully smooth.",
		position = 2,
		section = classicSection
	)
	default int colorBanding()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "classicVertexSnapping",
		name = "Classic vertex snapping",
		description = "Keep the slight jitter of animated models from the original renderer.",
		position = 3,
		section = classicSection
	)
	default boolean classicVertexSnapping()
	{
		return true;
	}

	@Range(max = 16)
	@ConfigItem(
		keyName = "anisotropicFilteringLevel",
		name = "Texture filtering",
		description = "0 is classic sharp textures, like the original renderer."
			+ " 1 adds mipmaps to reduce shimmering far away. Higher values add anisotropic filtering.",
		position = 4,
		section = classicSection
	)
	default int anisotropicFilteringLevel()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "brightTextures",
		name = "Bright textures",
		description = "Use the older, brighter texture lighting.",
		position = 5,
		section = classicSection
	)
	default boolean brightTextures()
	{
		return false;
	}

	// ------------------------------------------------------------- retro colour

	@ConfigItem(
		keyName = "colorDepth",
		name = "Colour depth",
		description = "Limit the number of shades per colour channel, like old graphics cards.",
		position = 0,
		section = colorSection
	)
	default ColorDepth colorDepth()
	{
		return ColorDepth.FULL;
	}

	@ConfigItem(
		keyName = "ditherMode",
		name = "Dithering",
		description = "Pattern used to blend between the remaining shades. Only has an effect when colour depth is reduced.",
		position = 1,
		section = colorSection
	)
	default DitherMode ditherMode()
	{
		return DitherMode.BAYER_4;
	}

	// ------------------------------------------------------------------ display

	@ConfigItem(
		keyName = "antiAliasingMode",
		name = "Anti-aliasing",
		description = "Smooths jagged edges. Off is the classic look. Ignored while pixelation is on.",
		position = 0,
		section = displaySection
	)
	default AntiAliasingMode antiAliasingMode()
	{
		return AntiAliasingMode.DISABLED;
	}

	@ConfigItem(
		keyName = "uiScalingMode",
		name = "UI scaling mode",
		description = "Sampling used for the interface in stretched mode. Nearest Neighbor keeps it crisp;"
			+ " Bicubic (Mitchell) is smoother.",
		position = 1,
		section = displaySection
	)
	default UIScalingMode uiScalingMode()
	{
		return UIScalingMode.MITCHELL;
	}

	@ConfigItem(
		keyName = "colorBlindMode",
		name = "Colourblindness correction",
		description = "Adjusts colours to account for colourblindness.",
		position = 2,
		section = displaySection
	)
	default ColorBlindMode colorBlindMode()
	{
		return ColorBlindMode.NONE;
	}

	@Range(max = 100)
	@ConfigItem(
		keyName = "colorBlindIntensity",
		name = "Colourblindness intensity",
		description = "Strength of the colourblindness correction.",
		position = 3,
		section = displaySection
	)
	default int colorBlindIntensity()
	{
		return 100;
	}

	// -------------------------------------------------------------- performance

	@ConfigItem(
		keyName = "unlockFps",
		name = "Unlock FPS",
		description = "Remove the 50 FPS cap for camera movement. Turn off for the original 50 FPS feel.",
		position = 0,
		section = performanceSection
	)
	default boolean unlockFps()
	{
		return true;
	}

	enum SyncMode
	{
		OFF,
		ON,
		ADAPTIVE
	}

	@ConfigItem(
		keyName = "vsyncMode",
		name = "Vsync mode",
		description = "Method to synchronise frame rate with the monitor's refresh rate.",
		position = 1,
		section = performanceSection
	)
	default SyncMode syncMode()
	{
		return SyncMode.OFF;
	}

	@Range(min = 1, max = 999)
	@ConfigItem(
		keyName = "fpsTarget",
		name = "FPS target",
		description = "Target FPS when 'Unlock FPS' is on and 'Vsync mode' is off.",
		position = 2,
		section = performanceSection
	)
	default int fpsTarget()
	{
		return 60;
	}

	@Range(max = 15)
	@ConfigItem(
		keyName = "numThreads",
		name = "Threads",
		description = "Number of render threads to use.",
		position = 3,
		section = performanceSection
	)
	default int numThreads()
	{
		return 3;
	}
}
