package io.github.noahhhx.toolleprechaun.characterinfo;

import lombok.Value;

/** A stack of items. {@code slot} is only set for equipment; {@code gePrice} is per item. */
@Value
public class ItemInfo
{
	String slot;
	int id;
	String name;
	int quantity;
	long gePrice;
}
