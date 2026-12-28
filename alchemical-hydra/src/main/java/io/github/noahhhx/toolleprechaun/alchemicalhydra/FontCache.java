package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import java.awt.Font;

/** Keeps the last font made, as the settings rarely change but the overlay draws every frame. */
final class FontCache
{
	private static final String FAMILY = "Arial";

	private Font font;

	Font get(int style, int size)
	{
		if (font == null || font.getStyle() != style || font.getSize() != size)
		{
			font = new Font(FAMILY, style, size);
		}
		return font;
	}
}
