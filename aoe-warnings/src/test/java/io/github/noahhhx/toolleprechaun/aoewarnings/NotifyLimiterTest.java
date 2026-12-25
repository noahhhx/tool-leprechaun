package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class NotifyLimiterTest
{
	@Test
	void oneNotificationPerSourcePerTick()
	{
		NotifyLimiter limiter = new NotifyLimiter();
		assertTrue(limiter.allow(WarningSource.OLM, 10));
		assertFalse(limiter.allow(WarningSource.OLM, 10));
		assertFalse(limiter.allow(WarningSource.OLM, 10));
		assertTrue(limiter.allow(WarningSource.VERZIK, 10));
		assertTrue(limiter.allow(WarningSource.OLM, 11));
	}

	@Test
	void clearAllowsTheSameTickAgain()
	{
		NotifyLimiter limiter = new NotifyLimiter();
		limiter.allow(WarningSource.OLM, 10);
		limiter.clear();
		assertTrue(limiter.allow(WarningSource.OLM, 10));
	}
}
