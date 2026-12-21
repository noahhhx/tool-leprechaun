package io.github.noahhhx.toolleprechaun.zulrah;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("tlzulrah")
public interface ZulrahConfig extends Config
{
	@Alpha
	@ConfigItem(keyName = "rangeColor", name = "Range colour", description = "Colour for the range form", position = 1)
	default Color rangeColor()
	{
		return Color.GREEN;
	}

	@Alpha
	@ConfigItem(keyName = "meleeColor", name = "Melee colour", description = "Colour for the melee form", position = 2)
	default Color meleeColor()
	{
		return Color.RED;
	}

	@Alpha
	@ConfigItem(keyName = "magicColor", name = "Magic colour", description = "Colour for the magic form", position = 3)
	default Color magicColor()
	{
		return Color.CYAN;
	}

	@Alpha
	@ConfigItem(keyName = "jadColor", name = "Jad colour", description = "Colour for the jad phase", position = 4)
	default Color jadColor()
	{
		return Color.ORANGE;
	}

	@ConfigItem(keyName = "showNext", name = "Show next spawn", description = "Highlight where Zulrah will spawn next", position = 5)
	default boolean showNext()
	{
		return true;
	}

	@Range(max = 255)
	@ConfigItem(keyName = "fillOpacity", name = "Fill opacity", description = "Opacity of the tile fill, 0-255", position = 6)
	default int fillOpacity()
	{
		return 50;
	}
}
