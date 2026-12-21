package io.github.noahhhx.toolleprechaun.familiar;

import io.github.noahhhx.toolleprechaun.familiar.backend.BackendKind;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("familiar")
public interface FamiliarConfig extends Config
{
	@ConfigSection(name = "Herdr + pi", description = "Settings for the Herdr + pi backend", position = 10)
	String herdrSection = "herdr";

	@ConfigItem(keyName = "backend", name = "Backend", description = "Which agent backend runs the sessions", position = 0)
	default BackendKind backend()
	{
		return BackendKind.HERDR_PI;
	}

	@ConfigItem(keyName = "workingDirectory", name = "Working directory", description = "Default directory sessions start in", position = 1)
	default String workingDirectory()
	{
		return System.getProperty("user.home");
	}

	@ConfigItem(keyName = "notifyOnFinish", name = "Notify in chat", description = "Post a game message when a session finishes its turn", position = 2)
	default boolean notifyOnFinish()
	{
		return true;
	}

	@ConfigItem(keyName = "characterInfo", name = "Share character info", description = "Tell new sessions where to read your character's data (needs the Character Info plugin)", position = 3)
	default boolean characterInfo()
	{
		return false;
	}

	@ConfigItem(keyName = "hcPath", name = "pi: hc path", description = "Herdr Core executable", section = herdrSection, position = 0)
	default String hcPath()
	{
		return "hc";
	}

	@ConfigItem(keyName = "herdrAppPath", name = "pi: herdr-app path", description = "Herdr desktop app executable", section = herdrSection, position = 1)
	default String herdrAppPath()
	{
		return "herdr-app";
	}

	@ConfigItem(keyName = "herdrSpace", name = "pi: Herdr space", description = "Space that shows the sessions", section = herdrSection, position = 2)
	default String herdrSpace()
	{
		return "familiar";
	}

	@ConfigItem(keyName = "agentCommand", name = "pi command", description = "pi executable to run", section = herdrSection, position = 3)
	default String agentCommand()
	{
		return "pi";
	}

	@ConfigItem(keyName = "agentArgs", name = "pi arguments", description = "Extra arguments for pi, split on whitespace", section = herdrSection, position = 4)
	default String agentArgs()
	{
		return "";
	}

	@ConfigItem(keyName = "piSessionsDir", name = "pi sessions folder", description = "Where pi saves session transcripts", section = herdrSection, position = 5)
	default String piSessionsDir()
	{
		return "~/.pi/agent/sessions";
	}
}
