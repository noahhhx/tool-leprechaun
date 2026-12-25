package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class AttackForecastTest
{
	private static AttackForecast.Incoming incoming(MonsterType type, Attack attack, int ticks)
	{
		return new AttackForecast.Incoming(type, attack, ticks);
	}

	private static AttackForecast forecast(boolean blobDetection, AttackForecast.Incoming... incoming)
	{
		return AttackForecast.of(Arrays.asList(incoming), blobDetection);
	}

	@Test
	void noAttacksMeansNoClosest()
	{
		final AttackForecast forecast = AttackForecast.of(Collections.emptyList(), true);
		assertNull(forecast.closestAttack());
		assertTrue(forecast.getByTick().isEmpty());
	}

	@Test
	void closestIsTheSoonestAttack()
	{
		final AttackForecast forecast = forecast(false,
			incoming(MonsterType.MAGE, Attack.MAGIC, 4),
			incoming(MonsterType.RANGER, Attack.RANGED, 2));
		assertEquals(Attack.RANGED, forecast.closestAttack());
	}

	@Test
	void sameTickGoesToTheMostUrgentMonster()
	{
		// Mage (1) before ranger (2) before meleer (3), whatever the order they were given in.
		assertEquals(Attack.MAGIC, forecast(false,
			incoming(MonsterType.MELEE, Attack.MELEE, 3),
			incoming(MonsterType.RANGER, Attack.RANGED, 3),
			incoming(MonsterType.MAGE, Attack.MAGIC, 3)).closestAttack());
		assertEquals(Attack.RANGED, forecast(false,
			incoming(MonsterType.MELEE, Attack.MELEE, 3),
			incoming(MonsterType.RANGER, Attack.RANGED, 3)).closestAttack());
	}

	@Test
	void sameAttackKeepsTheLowestPriority()
	{
		final AttackForecast forecast = forecast(false,
			incoming(MonsterType.BAT, Attack.RANGED, 2),
			incoming(MonsterType.RANGER, Attack.RANGED, 2));
		assertEquals(MonsterType.RANGER.getPriority(), forecast.getByTick().get(2).get(Attack.RANGED));
	}

	@Test
	void attacksThatAreNotComingAreLeftOut()
	{
		final AttackForecast forecast = forecast(false,
			incoming(MonsterType.MAGE, Attack.MAGIC, 0),
			incoming(MonsterType.MELEE, Attack.MELEE, -1),
			incoming(MonsterType.MAGE, Attack.UNKNOWN, 3));
		assertTrue(forecast.getByTick().isEmpty());
	}

	@Test
	void blobIsMarkedOnItsDetectionTickAsMagicWhenNothingElseIsGoingOn()
	{
		final AttackForecast forecast = forecast(true, incoming(MonsterType.BLOB, Attack.UNKNOWN, 6));
		assertEquals(1, forecast.getByTick().size());
		assertEquals(MonsterType.BLOB.getPriority(), forecast.getByTick().get(3).get(Attack.MAGIC));
	}

	@Test
	void blobWithoutDetectionTickEnabledIsNotShownUntilItHasAnAttack()
	{
		assertTrue(forecast(false, incoming(MonsterType.BLOB, Attack.UNKNOWN, 6)).getByTick().isEmpty());
		assertEquals(Attack.MAGIC, forecast(false, incoming(MonsterType.BLOB, Attack.MAGIC, 3)).closestAttack());
	}

	@Test
	void blobTooCloseToItsAttackHasNoDetectionTick()
	{
		assertTrue(forecast(true, incoming(MonsterType.BLOB, Attack.UNKNOWN, 3)).getByTick().isEmpty());
	}

	@Test
	void blobJoinsTheMagicAlreadyNeededOnItsDetectionTick()
	{
		final AttackForecast forecast = forecast(true,
			incoming(MonsterType.BLOB, Attack.UNKNOWN, 6),
			incoming(MonsterType.BAT, Attack.MAGIC, 3));
		assertEquals(1, forecast.getByTick().get(3).size());
		assertEquals(MonsterType.BLOB.getPriority(), forecast.getByTick().get(3).get(Attack.MAGIC));
	}

	@Test
	void blobJoinsTheRangedAlreadyNeededOnItsDetectionTick()
	{
		final AttackForecast forecast = forecast(true,
			incoming(MonsterType.BLOB, Attack.UNKNOWN, 6),
			incoming(MonsterType.RANGER, Attack.RANGED, 3));
		assertEquals(1, forecast.getByTick().get(3).size());
		// The ranger is more urgent than the blob, so it keeps its priority.
		assertEquals(MonsterType.RANGER.getPriority(), forecast.getByTick().get(3).get(Attack.RANGED));
	}

	@Test
	void blobPraysRangedOnDetectionWhenMagicLandsOnItsAttackTick()
	{
		final AttackForecast forecast = forecast(true,
			incoming(MonsterType.BLOB, Attack.UNKNOWN, 6),
			incoming(MonsterType.MAGE, Attack.MAGIC, 6));
		assertEquals(MonsterType.BLOB.getPriority(), forecast.getByTick().get(3).get(Attack.RANGED));
	}

	@Test
	void blobPraysMagicOnDetectionWhenRangedLandsOnItsAttackTick()
	{
		final AttackForecast forecast = forecast(true,
			incoming(MonsterType.BLOB, Attack.UNKNOWN, 6),
			incoming(MonsterType.RANGER, Attack.RANGED, 6));
		assertEquals(MonsterType.BLOB.getPriority(), forecast.getByTick().get(3).get(Attack.MAGIC));
	}

	@Test
	void blobLooksAtTheTickBeforeDetectionToo()
	{
		final AttackForecast forecast = forecast(true,
			incoming(MonsterType.BLOB, Attack.UNKNOWN, 6),
			incoming(MonsterType.MAGE, Attack.MAGIC, 2));
		assertEquals(MonsterType.BLOB.getPriority(), forecast.getByTick().get(3).get(Attack.RANGED));
	}

	@Test
	void blobResultDoesNotDependOnWhereItIsInTheList()
	{
		final AttackForecast.Incoming blob = incoming(MonsterType.BLOB, Attack.UNKNOWN, 6);
		final List<AttackForecast.Incoming> others = Arrays.asList(
			incoming(MonsterType.MAGE, Attack.MAGIC, 6),
			incoming(MonsterType.RANGER, Attack.RANGED, 3),
			incoming(MonsterType.MELEE, Attack.MELEE, 1));

		final List<AttackForecast.Incoming> blobFirst = new ArrayList<>();
		blobFirst.add(blob);
		blobFirst.addAll(others);
		final List<AttackForecast.Incoming> blobLast = new ArrayList<>(others);
		blobLast.add(blob);

		assertEquals(AttackForecast.of(blobLast, true).getByTick(), AttackForecast.of(blobFirst, true).getByTick());
	}
}
