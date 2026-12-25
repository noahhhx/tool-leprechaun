package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import net.runelite.api.gameval.SpotanimID;
import org.junit.jupiter.api.Test;

class AoeProjectileTest
{
	private static final int GROTESQUE_GUARDIANS = 6727;
	private static final int VERZIK = 12611;
	private static final int[] NOWHERE = {12345};

	@Test
	void sharedIdResolvesByRegion()
	{
		AoeProjectile dusk = AoeProjectile.find(SpotanimID.GG_FALLING_PROJECTILE, new int[]{GROTESQUE_GUARDIANS}, false).get();
		assertEquals(3, dusk.getSize());
		AoeProjectile verzik = AoeProjectile.find(SpotanimID.GG_FALLING_PROJECTILE, new int[]{VERZIK}, false).get();
		assertEquals(1, verzik.getSize());
		assertFalse(AoeProjectile.find(SpotanimID.GG_FALLING_PROJECTILE, NOWHERE, false).isPresent());
	}

	@Test
	void raidOnlyProjectilesNeedARaid()
	{
		assertTrue(AoeProjectile.find(SpotanimID.ICE_BURST_TRAVEL, NOWHERE, true).isPresent());
		assertFalse(AoeProjectile.find(SpotanimID.ICE_BURST_TRAVEL, NOWHERE, false).isPresent());
		assertTrue(AoeProjectile.find(SpotanimID.WILD_FALLOFF_METEOR_FLYING, NOWHERE, true).isPresent());
		assertFalse(AoeProjectile.find(SpotanimID.WILD_FALLOFF_METEOR_FLYING, NOWHERE, false).isPresent());
	}

	@Test
	void unknownIdFindsNothing()
	{
		assertFalse(AoeProjectile.find(-1, new int[]{GROTESQUE_GUARDIANS, VERZIK}, true).isPresent());
	}

	@Test
	void trailsHaveNoTimer()
	{
		assertFalse(AoeProjectile.OLM_FIRE_LINE.hasTimer());
		assertTrue(AoeProjectile.OLM_FALLING_CRYSTAL.hasTimer());
	}

	@Test
	void helpfulProjectilesAreMarkedHelpful()
	{
		assertEquals(Mark.HELPFUL, AoeProjectile.find(SpotanimID.ZEBAK_SAFESPOT_TRAVEL, NOWHERE, false).get().getMark());
		assertEquals(Mark.HELPFUL, AoeProjectile.find(SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE, NOWHERE, false).get().getMark());
		assertEquals(Mark.DANGER, AoeProjectile.find(SpotanimID.ZEBAK_VOMIT_PROJECTILE0, NOWHERE, false).get().getMark());
	}

	@Test
	void oldVetionLightningIsGone()
	{
		assertFalse(AoeProjectile.isKnown(SpotanimID.KALPHITE_GLOW_TRAVEL));
		assertFalse(AoeProjectile.find(SpotanimID.KALPHITE_GLOW_TRAVEL, NOWHERE, true).isPresent());
	}

	@Test
	void noIdResolvesToTwoRowsInOneZone()
	{
		for (AoeProjectile first : AoeProjectile.values())
		{
			for (AoeProjectile second : AoeProjectile.values())
			{
				if (first != second && first.getId() == second.getId())
				{
					boolean overlap = false;
					for (boolean inRaid : new boolean[]{false, true})
					{
						int[][] regions = {NOWHERE, {GROTESQUE_GUARDIANS}, {VERZIK}};
						for (int[] region : regions)
						{
							overlap |= first.getZone().accepts(region, inRaid) && second.getZone().accepts(region, inRaid);
						}
					}
					assertFalse(overlap, first + " and " + second);
				}
			}
		}
	}
}
