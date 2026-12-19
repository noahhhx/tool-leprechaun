package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.util.Locale;

public enum SessionStatus
{
	WORKING,
	IDLE,
	DONE,
	BLOCKED,
	ERROR,
	STARTING,
	UNKNOWN;

	public static SessionStatus parse(String hcStatus)
	{
		if (hcStatus == null)
		{
			return UNKNOWN;
		}
		try
		{
			return valueOf(hcStatus.trim().toUpperCase(Locale.ROOT));
		}
		catch (IllegalArgumentException e)
		{
			return UNKNOWN;
		}
	}

	public boolean needsAttention()
	{
		return this == DONE || this == BLOCKED || this == ERROR;
	}
}
