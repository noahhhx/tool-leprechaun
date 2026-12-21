package io.github.noahhhx.toolleprechaun.characterinfo;

import java.util.List;
import lombok.Value;

/** The bank as it was the last time the player opened it. */
@Value
public class BankInfo
{
	String seenAt;
	List<ItemInfo> items;
	long totalGeValue;
}
