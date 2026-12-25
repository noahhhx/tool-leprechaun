package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import net.runelite.api.gameval.SpotanimID;
import org.junit.jupiter.api.Test;

class GroundGraphicTest
{
	@Test
	void eachIdIsInOneRow()
	{
		for (GroundGraphic graphic : GroundGraphic.values())
		{
			for (int id : graphic.getIds())
			{
				assertSame(graphic, GroundGraphic.find(id).get());
			}
		}
	}

	@Test
	void lookupHitsEveryIdOfARow()
	{
		assertEquals(WarningSource.OLM_LIGHTNING, GroundGraphic.find(SpotanimID.OLM_SHOCKWAVE).get().getSource());
		assertSame(GroundGraphic.HUEYCOATL_TAIL_SHOCKWAVE, GroundGraphic.find(SpotanimID.VFX_HUEY_TAIL_SLAM_SHOCKWAVE_NORTHEAST).get());
		assertSame(GroundGraphic.HUEYCOATL_TAIL_SHOCKWAVE,
			GroundGraphic.find(SpotanimID.VFX_HUEY_TAIL_SLAM_SHOCKWAVE_SECOND_LAYER_SOUTH).get());
		assertTrue(GroundGraphic.isKnown(SpotanimID.ZALCANO_ROCK_FALL));
	}

	@Test
	void lookupMisses()
	{
		assertFalse(GroundGraphic.find(-1).isPresent());
		assertFalse(GroundGraphic.isKnown(SpotanimID.KALPHITE_GLOW_TRAVEL));
	}
}
