package io.github.noahhhx.toolleprechaun.zulrah;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import lombok.Value;

/** Follows which rotation(s) Zulrah could be in from the phases observed so far. */
public class PhaseTracker
{
	@Value
	private static class Cursor
	{
		Rotation rotation;
		int index;

		Phase phase()
		{
			return rotation.getPhases().get(index);
		}

		/** The rotation after this one is random, so finishing one could lead into any of them. */
		Set<Cursor> advance()
		{
			Set<Cursor> next = new LinkedHashSet<>();
			if (index + 1 < rotation.getPhases().size())
			{
				next.add(new Cursor(rotation, index + 1));
			}
			else
			{
				for (Rotation any : Rotation.values())
				{
					next.add(new Cursor(any, 0));
				}
			}
			return next;
		}
	}

	private Set<Cursor> cursors = new LinkedHashSet<>();

	public void start(ZulrahForm form, SpawnLocation location)
	{
		cursors = new LinkedHashSet<>();
		for (Rotation rotation : Rotation.values())
		{
			Cursor cursor = new Cursor(rotation, 0);
			if (cursor.phase().matches(form, location))
			{
				cursors.add(cursor);
			}
		}
		if (cursors.isEmpty())
		{
			reseed(form, location);
		}
	}

	public void observe(ZulrahForm form, SpawnLocation location)
	{
		Set<Cursor> survivors = new LinkedHashSet<>();
		for (Cursor cursor : cursors)
		{
			for (Cursor next : cursor.advance())
			{
				if (next.phase().matches(form, location))
				{
					survivors.add(next);
				}
			}
		}
		if (survivors.isEmpty())
		{
			reseed(form, location);
		}
		else
		{
			cursors = survivors;
		}
	}

	public void reset()
	{
		cursors = new LinkedHashSet<>();
	}

	public Optional<Phase> current()
	{
		Set<Phase> phases = new LinkedHashSet<>();
		for (Cursor cursor : cursors)
		{
			phases.add(cursor.phase());
		}
		return phases.size() == 1 ? Optional.of(phases.iterator().next()) : Optional.empty();
	}

	public Set<Phase> next()
	{
		Set<Phase> phases = new LinkedHashSet<>();
		for (Cursor cursor : cursors)
		{
			for (Cursor next : cursor.advance())
			{
				phases.add(next.phase());
			}
		}
		return phases;
	}

	private void reseed(ZulrahForm form, SpawnLocation location)
	{
		cursors = new LinkedHashSet<>();
		for (Rotation rotation : Rotation.values())
		{
			for (int i = 0; i < rotation.getPhases().size(); i++)
			{
				Cursor cursor = new Cursor(rotation, i);
				if (cursor.phase().matches(form, location))
				{
					cursors.add(cursor);
				}
			}
		}
	}
}
