package io.github.noahhhx.toolleprechaun.characterinfo;

import lombok.Value;

/**
 * One skill. Level 99 targets 200M xp; there is no target past that, so then both
 * {@code nextLevelXp} and {@code xpToNextLevel} are absent.
 */
@Value
public class SkillInfo
{
	String name;
	int level;
	int boostedLevel;
	int xp;
	Integer nextLevelXp;
	Integer xpToNextLevel;
}
