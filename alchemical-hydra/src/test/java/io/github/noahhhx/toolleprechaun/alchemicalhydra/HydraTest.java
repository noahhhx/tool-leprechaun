package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.runelite.api.gameval.AnimationID;
import org.junit.jupiter.api.Test;

class HydraTest
{
	private final Hydra hydra = new Hydra();
	private int tick;

	private void attack(AttackStyle style)
	{
		hydra.onAttack(style, ++tick);
	}

	@Test
	void startsExpectingMagicAfterThreeAttacks()
	{
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		assertEquals(3, hydra.getNextSwitch());
		assertEquals(3, hydra.getNextSpecialRelative());
	}

	@Test
	void aFirstMagicAttackCountsDownTheSwitch()
	{
		attack(AttackStyle.MAGIC);

		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		assertEquals(2, hydra.getNextSwitch());
		assertEquals(1, hydra.getAttackCount());
	}

	@Test
	void aFirstRangedAttackIsCountedAndTheSwitchFollowsAfterThree()
	{
		attack(AttackStyle.RANGED);

		assertEquals(AttackStyle.RANGED, hydra.getNextAttack());
		assertEquals(2, hydra.getNextSwitch());
		assertEquals(1, hydra.getAttackCount());

		attack(AttackStyle.RANGED);
		attack(AttackStyle.RANGED);
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		assertEquals(3, hydra.getNextSwitch());
	}

	@Test
	void switchesStyleAfterThreeAttacks()
	{
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		attack(AttackStyle.MAGIC);

		assertEquals(AttackStyle.RANGED, hydra.getNextAttack());
		assertEquals(3, hydra.getNextSwitch());
	}

	@Test
	void anUnexpectedStyleResyncsTheSwitch()
	{
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		// Ranged was expected for three attacks, but the Hydra switched back after two.
		attack(AttackStyle.RANGED);
		attack(AttackStyle.RANGED);
		attack(AttackStyle.MAGIC);

		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		assertEquals(2, hydra.getNextSwitch());
	}

	@Test
	void aSwitchEarlierThanExpectedResyncsToTwoLeft()
	{
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.RANGED);

		assertEquals(AttackStyle.RANGED, hydra.getNextAttack());
		assertEquals(2, hydra.getNextSwitch());
		assertEquals(2, hydra.getAttackCount());
	}

	@Test
	void aRepeatOfTheLastStyleRightAfterASwitchIsNotCounted()
	{
		attack(AttackStyle.RANGED);
		attack(AttackStyle.RANGED);
		attack(AttackStyle.RANGED);
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());

		attack(AttackStyle.RANGED);

		assertEquals(3, hydra.getAttackCount());
		assertEquals(3, hydra.getNextSwitch());
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
	}

	@Test
	void bothProjectilesOnOneTickCountOnce()
	{
		hydra.onAttack(AttackStyle.MAGIC, 10);
		hydra.onAttack(AttackStyle.RANGED, 10);
		hydra.onAttack(AttackStyle.MAGIC, 10);

		assertEquals(1, hydra.getAttackCount());
		assertEquals(2, hydra.getNextSwitch());
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
	}

	@Test
	void theSpecialComesAtThreeThenTwelve()
	{
		hydra.onAnimation(HydraPhase.POISON.getPhaseEndAnimation());
		hydra.onAnimation(HydraPhase.LIGHTNING.getPhaseEndAnimation());
		assertEquals(HydraPhase.FLAME, hydra.getPhase());
		assertEquals(3, hydra.getNextSpecialRelative());

		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		assertEquals(0, hydra.getNextSpecialRelative());

		hydra.onAnimation(AnimationID.HYDRA_STAGE_3_ATTACK_SPECIAL);
		assertEquals(9, hydra.getNextSpecialRelative());
	}

	@Test
	void thePoisonSpecialMovesOnOnlyOnceItsAttacksAreCounted()
	{
		hydra.onSpecialProjectile();
		assertEquals(3, hydra.getNextSpecialRelative());

		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		attack(AttackStyle.MAGIC);
		hydra.onSpecialProjectile();
		assertEquals(9, hydra.getNextSpecialRelative());
	}

	@Test
	void aSpecialAnimationFromAnotherPhaseIsIgnored()
	{
		hydra.onAnimation(AnimationID.HYDRA_STAGE_3_ATTACK_SPECIAL);
		assertEquals(3, hydra.getNextSpecialRelative());
	}

	@Test
	void eachPhaseEndsOnItsOwnAnimationAndKeepsTheSwitchCount()
	{
		attack(AttackStyle.MAGIC);
		assertEquals(Hydra.Outcome.NONE, hydra.onAnimation(AnimationID.HYDRA_STAGE_3_SPAWN));
		assertEquals(HydraPhase.POISON, hydra.getPhase());

		assertEquals(Hydra.Outcome.PHASE_CHANGED, hydra.onAnimation(AnimationID.HYDRA_STAGE_2_SPAWN));
		assertEquals(HydraPhase.LIGHTNING, hydra.getPhase());
		assertEquals(0, hydra.getAttackCount());
		assertEquals(2, hydra.getNextSwitch());
		assertTrue(hydra.isImmunity());

		assertEquals(Hydra.Outcome.PHASE_CHANGED, hydra.onAnimation(AnimationID.HYDRA_STAGE_3_SPAWN));
		assertEquals(HydraPhase.FLAME, hydra.getPhase());

		assertEquals(Hydra.Outcome.PHASE_CHANGED, hydra.onAnimation(AnimationID.HYDRA_STAGE_3_DEATH));
		assertEquals(HydraPhase.ENRAGED, hydra.getPhase());
		assertFalse(hydra.isImmunity());

		assertEquals(Hydra.Outcome.DIED, hydra.onAnimation(AnimationID.HYDRA_DEATH));
	}

	@Test
	void enragedSwitchesEveryAttack()
	{
		attack(AttackStyle.MAGIC);
		hydra.onAnimation(AnimationID.HYDRA_STAGE_2_SPAWN);
		hydra.onAnimation(AnimationID.HYDRA_STAGE_3_SPAWN);
		hydra.onAnimation(AnimationID.HYDRA_STAGE_3_DEATH);

		assertEquals(1, hydra.getNextSwitch());
		assertEquals(AttackStyle.RANGED, hydra.getNextAttack());

		attack(AttackStyle.RANGED);
		assertEquals(AttackStyle.MAGIC, hydra.getNextAttack());
		attack(AttackStyle.MAGIC);
		assertEquals(AttackStyle.RANGED, hydra.getNextAttack());
		assertEquals(1, hydra.getNextSwitch());
	}

	@Test
	void hpUntilThePhaseChangeCountsDownToTheThreshold()
	{
		assertEquals(275, hydra.hpUntilPhaseChange(1100));
		assertEquals(0, hydra.hpUntilPhaseChange(800));
		assertEquals(0, hydra.hpUntilPhaseChange(-1));
	}

	@Test
	void theFlameSpecialAlsoShowsWhenTheHydraIsNotAttackingAnyone()
	{
		hydra.onAnimation(AnimationID.HYDRA_STAGE_2_SPAWN);
		assertFalse(hydra.isSpecialAttack(true));
		hydra.onAnimation(AnimationID.HYDRA_STAGE_3_SPAWN);
		assertTrue(hydra.isSpecialAttack(true));
		assertFalse(hydra.isSpecialAttack(false));
	}
}
