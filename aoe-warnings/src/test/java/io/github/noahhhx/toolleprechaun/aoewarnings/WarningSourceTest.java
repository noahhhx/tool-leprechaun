package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import net.runelite.client.config.Notification;
import org.junit.jupiter.api.Test;

class WarningSourceTest
{
	private static AoeWarningsConfig config(Notification own, Notification all)
	{
		AoeWarningsConfig config = mock(AoeWarningsConfig.class);
		when(config.shamansNotify()).thenReturn(own);
		when(config.aoeNotifyAll()).thenReturn(all);
		return config;
	}

	@Test
	void ownNotificationWins()
	{
		Notification all = new Notification();
		assertSame(Notification.ON, WarningSource.SHAMANS.notification(config(Notification.ON, all)));
	}

	@Test
	void fallsBackToNotifyAll()
	{
		Notification all = new Notification();
		assertSame(all, WarningSource.SHAMANS.notification(config(Notification.OFF, all)));
	}

	@Test
	void neitherMeansOff()
	{
		assertFalse(WarningSource.SHAMANS.notification(config(Notification.OFF, Notification.OFF)).isEnabled());
	}
}
