package io.github.noahhhx.toolleprechaun.zulrah;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class PhaseTrackerTest
{
	private static Phase phase(ZulrahForm form, SpawnLocation location)
	{
		for (Rotation rotation : Rotation.values())
		{
			for (Phase p : rotation.getPhases())
			{
				if (p.matches(form, location))
				{
					return p;
				}
			}
		}
		throw new IllegalArgumentException();
	}

	private static Set<Phase> set(Phase... phases)
	{
		return new HashSet<>(Arrays.asList(phases));
	}

	private static void feed(PhaseTracker tracker, Phase p)
	{
		tracker.observe(p.getForm(), p.getLocation());
	}

	@Test
	void eachRotationIsIdentifiedAndPredicted()
	{
		for (Rotation rotation : Rotation.values())
		{
			List<Phase> phases = rotation.getPhases();
			PhaseTracker tracker = new PhaseTracker();
			tracker.start(phases.get(0).getForm(), phases.get(0).getLocation());
			feed(tracker, phases.get(1));
			feed(tracker, phases.get(2));
			// Rotations one and two only differ from the fourth phase on.
			feed(tracker, phases.get(3));
			for (int i = 4; i < phases.size(); i++)
			{
				assertEquals(set(phases.get(i)), tracker.next(), rotation + " before phase " + i);
				feed(tracker, phases.get(i));
			}
			assertEquals(set(new Phase(ZulrahForm.RANGE, SpawnLocation.MIDDLE, false)), tracker.next(),
				rotation + " after last");
		}
	}

	@Test
	void nextRotationIsPredictedAfterAWrap()
	{
		PhaseTracker tracker = new PhaseTracker();
		List<Phase> one = Rotation.ONE.getPhases();
		tracker.start(ZulrahForm.RANGE, SpawnLocation.MIDDLE);
		for (int i = 1; i < one.size(); i++)
		{
			feed(tracker, one.get(i));
		}
		List<Phase> three = Rotation.THREE.getPhases();
		feed(tracker, three.get(0));
		feed(tracker, three.get(1));
		assertEquals(set(three.get(2)), tracker.next());
	}

	@Test
	void jadFlagComesFromTheMatchedRotation()
	{
		Rotation rotation = Rotation.ONE;
		PhaseTracker tracker = new PhaseTracker();
		tracker.start(ZulrahForm.RANGE, SpawnLocation.MIDDLE);
		for (int i = 1; i <= 8; i++)
		{
			feed(tracker, rotation.getPhases().get(i));
		}
		assertTrue(tracker.current().get().isJad());
	}

	@Test
	void candidatesBeforeTheDistinguishingPhase()
	{
		PhaseTracker tracker = new PhaseTracker();
		tracker.start(ZulrahForm.RANGE, SpawnLocation.MIDDLE);
		assertEquals(
			set(
				new Phase(ZulrahForm.MELEE, SpawnLocation.MIDDLE, false),
				new Phase(ZulrahForm.RANGE, SpawnLocation.EAST, false),
				new Phase(ZulrahForm.MAGIC, SpawnLocation.EAST, false)),
			tracker.next());
		assertTrue(tracker.current().isPresent());
	}

	@Test
	void offScriptObservationReseeds()
	{
		PhaseTracker tracker = new PhaseTracker();
		tracker.start(ZulrahForm.RANGE, SpawnLocation.MIDDLE);
		tracker.observe(ZulrahForm.MAGIC, SpawnLocation.SOUTH);
		assertFalse(tracker.next().isEmpty());
		tracker.observe(ZulrahForm.MELEE, SpawnLocation.MIDDLE);
		assertFalse(tracker.next().isEmpty());
	}

	@Test
	void emptyAfterReset()
	{
		PhaseTracker tracker = new PhaseTracker();
		tracker.start(ZulrahForm.RANGE, SpawnLocation.MIDDLE);
		tracker.reset();
		assertTrue(tracker.next().isEmpty());
		assertFalse(tracker.current().isPresent());
	}
}
