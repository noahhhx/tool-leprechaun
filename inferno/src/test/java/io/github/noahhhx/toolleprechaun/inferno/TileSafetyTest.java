package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import org.junit.jupiter.api.Test;

class TileSafetyTest
{
	@Test
	void eachPrayerGivesItsOwnColour()
	{
		assertEquals(Color.WHITE, TileSafety.NONE.getFill());
		assertEquals(Color.RED, TileSafety.NONE.with(Attack.MELEE).getFill());
		assertEquals(Color.GREEN, TileSafety.NONE.with(Attack.RANGED).getFill());
		assertEquals(Color.BLUE, TileSafety.NONE.with(Attack.MAGIC).getFill());
	}

	@Test
	void twoPrayersDrawTwoEdgesAndABlendedFill()
	{
		final TileSafety meleeRanged = TileSafety.NONE.with(Attack.MELEE).with(Attack.RANGED);
		assertEquals(Color.RED, meleeRanged.getEdge());
		assertEquals(Color.GREEN, meleeRanged.getDashedEdge());
		assertEquals(Color.YELLOW, meleeRanged.getFill());

		final TileSafety meleeMagic = TileSafety.NONE.with(Attack.MELEE).with(Attack.MAGIC);
		assertEquals(Color.RED, meleeMagic.getEdge());
		assertEquals(Color.BLUE, meleeMagic.getDashedEdge());
		assertEquals(Color.MAGENTA, meleeMagic.getFill());

		final TileSafety rangedMagic = TileSafety.NONE.with(Attack.RANGED).with(Attack.MAGIC);
		assertEquals(Color.GREEN, rangedMagic.getEdge());
		assertEquals(Color.BLUE, rangedMagic.getDashedEdge());
		assertEquals(Color.CYAN, rangedMagic.getFill());
	}

	@Test
	void orderDoesNotMatter()
	{
		assertEquals(TileSafety.NONE.with(Attack.MELEE).with(Attack.MAGIC),
			TileSafety.NONE.with(Attack.MAGIC).with(Attack.MELEE));
	}

	@Test
	void addingAPrayerAlreadyNeededChangesNothing()
	{
		assertEquals(TileSafety.RANGED, TileSafety.RANGED.with(Attack.RANGED));
		assertEquals(TileSafety.MELEE_MAGIC, TileSafety.MELEE_MAGIC.with(Attack.MAGIC));
	}

	@Test
	void unknownAttackNeedsNoPrayer()
	{
		assertEquals(TileSafety.NONE, TileSafety.NONE.with(Attack.UNKNOWN));
		assertEquals(TileSafety.MELEE, TileSafety.MELEE.with(Attack.UNKNOWN));
	}

	@Test
	void magicOnMeleeAndRangedMeansNoPrayerCoversIt()
	{
		final TileSafety safety = TileSafety.NONE.with(MonsterType.MELEE).with(MonsterType.RANGER).with(MonsterType.MAGE);
		assertEquals(TileSafety.ALL, safety);
		assertFalse(safety.isDrawn());
	}

	@Test
	void rangedOnMeleeAndMagicMeansNoPrayerCoversIt()
	{
		final TileSafety safety = TileSafety.NONE.with(MonsterType.MELEE).with(MonsterType.MAGE).with(MonsterType.RANGER);
		assertEquals(TileSafety.ALL, safety);
	}

	@Test
	void meleeOnRangedAndMagicMeansNoPrayerCoversIt()
	{
		final TileSafety safety = TileSafety.NONE.with(MonsterType.RANGER).with(MonsterType.MAGE).with(MonsterType.MELEE);
		assertEquals(TileSafety.ALL, safety);
	}

	@Test
	void blobAddsMagicOnlyWhenNeitherRangedNorMagicIsNeeded()
	{
		assertEquals(TileSafety.MAGIC, TileSafety.NONE.with(MonsterType.BLOB));
		assertEquals(TileSafety.MELEE_MAGIC, TileSafety.MELEE.with(MonsterType.BLOB));
		assertEquals(TileSafety.RANGED, TileSafety.RANGED.with(MonsterType.BLOB));
		assertEquals(TileSafety.MAGIC, TileSafety.MAGIC.with(MonsterType.BLOB));
		assertEquals(TileSafety.MELEE_RANGED, TileSafety.MELEE_RANGED.with(MonsterType.BLOB));
		assertEquals(TileSafety.RANGED_MAGIC, TileSafety.RANGED_MAGIC.with(MonsterType.BLOB));
	}

	@Test
	void jadAndZukAddNothingOnTheirOwn()
	{
		assertEquals(TileSafety.NONE, TileSafety.NONE.with(MonsterType.JAD));
		assertEquals(TileSafety.NONE, TileSafety.NONE.with(MonsterType.ZUK));
	}

	@Test
	void predictedShieldIsDrawnGreenAndKeepsItsValue()
	{
		assertTrue(TileSafety.ZUK_SHIELD_PREDICTION.isDrawn());
		assertEquals(Color.GREEN, TileSafety.ZUK_SHIELD_PREDICTION.getFill());
		assertNull(TileSafety.ZUK_SHIELD_PREDICTION.getDashedEdge());
		assertEquals(TileSafety.ZUK_SHIELD_PREDICTION, TileSafety.ZUK_SHIELD_PREDICTION.with(Attack.MAGIC));
		assertFalse(TileSafety.ZUK_SHIELD_PREDICTION == TileSafety.RANGED);
	}
}
