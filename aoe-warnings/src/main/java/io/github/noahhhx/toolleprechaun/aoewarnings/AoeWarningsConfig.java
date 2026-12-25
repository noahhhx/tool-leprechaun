package io.github.noahhhx.toolleprechaun.aoewarnings;

import java.awt.Color;
import java.awt.Font;
import java.util.Set;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

@ConfigGroup("tlaoewarnings")
public interface AoeWarningsConfig extends Config
{
	enum FontStyle
	{
		BOLD("Bold", Font.BOLD),
		ITALIC("Italic", Font.ITALIC),
		PLAIN("Plain", Font.PLAIN);

		private final String name;
		private final int style;

		FontStyle(String name, int style)
		{
			this.name = name;
			this.style = style;
		}

		public int getStyle()
		{
			return style;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	enum VorkathMode
	{
		BOMBS,
		POOLS,
		SPAWN,
		FIRES
	}

	@ConfigSection(name = "Overlay", description = "How warnings are drawn", position = 0)
	String overlaySection = "overlay";

	@ConfigSection(name = "Timer text", description = "The tick timer on warnings", position = 1)
	String textSection = "text";

	@ConfigSection(name = "Warnings", description = "What to warn for", position = 2)
	String warningsSection = "warnings";

	@ConfigSection(name = "Olm", description = "Great Olm warnings", position = 3)
	String olmSection = "olm";

	@ConfigSection(name = "Notifications", description = "When to notify", position = 4, closedByDefault = true)
	String notificationsSection = "notifications";

	@ConfigSection(name = "Developer", description = "Tools for finding IDs", position = 5, closedByDefault = true)
	String developerSection = "developer";

	@ConfigItem(
		keyName = "overlayColor",
		name = "Overlay colour",
		description = "Colour of projectile warnings",
		section = overlaySection,
		position = 1
	)
	default Color overlayColor()
	{
		return new Color(0, 150, 200);
	}

	@ConfigItem(
		keyName = "outline",
		name = "Display outline",
		description = "Draw an outline on projectile warnings",
		section = overlaySection,
		position = 2
	)
	default boolean outline()
	{
		return true;
	}

	@ConfigItem(
		keyName = "delay",
		name = "Fade delay",
		description = "Milliseconds a warning lingers after the projectile lands",
		section = overlaySection,
		position = 3
	)
	default int delay()
	{
		return 300;
	}

	@ConfigItem(
		keyName = "fade",
		name = "Fade warnings",
		description = "Fade warnings out over time",
		section = overlaySection,
		position = 4
	)
	default boolean fade()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tickTimers",
		name = "Tick timers",
		description = "Show the ticks left on warnings",
		section = overlaySection,
		position = 5
	)
	default boolean tickTimers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fontStyle",
		name = "Font style",
		description = "Font style of the timer",
		section = textSection,
		position = 6
	)
	default FontStyle fontStyle()
	{
		return FontStyle.BOLD;
	}

	@Range(min = 10, max = 40)
	@ConfigItem(
		keyName = "textSize",
		name = "Text size",
		description = "Font size of the timer",
		section = textSection,
		position = 7
	)
	default int textSize()
	{
		return 32;
	}

	@ConfigItem(
		keyName = "shadows",
		name = "Shadows",
		description = "Draw a shadow behind the timer",
		section = textSection,
		position = 8
	)
	default boolean shadows()
	{
		return true;
	}

	@ConfigItem(
		keyName = "lizardmanaoe",
		name = "Lizardman shamans",
		description = "Warn for Lizardman shaman AoE",
		section = warningsSection,
		position = 9
	)
	default boolean shamans()
	{
		return true;
	}

	@ConfigItem(
		keyName = "archaeologistaoe",
		name = "Crazy Archaeologist",
		description = "Warn for Crazy Archaeologist AoE",
		section = warningsSection,
		position = 10
	)
	default boolean archaeologist()
	{
		return true;
	}

	@ConfigItem(
		keyName = "icedemon",
		name = "Ice Demon",
		description = "Warn for Ice Demon AoE",
		section = warningsSection,
		position = 11
	)
	default boolean iceDemon()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vasa",
		name = "Vasa",
		description = "Warn for Vasa AoE",
		section = warningsSection,
		position = 12
	)
	default boolean vasa()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tekton",
		name = "Tekton",
		description = "Warn for Tekton meteors",
		section = warningsSection,
		position = 13
	)
	default boolean tekton()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vorkathModes",
		name = "Vorkath",
		description = "Which Vorkath attacks to warn for",
		section = warningsSection,
		position = 14
	)
	default Set<VorkathMode> vorkathModes()
	{
		return Set.of(VorkathMode.BOMBS, VorkathMode.FIRES, VorkathMode.POOLS, VorkathMode.SPAWN);
	}

	@ConfigItem(
		keyName = "galvek",
		name = "Galvek",
		description = "Warn for Galvek AoE",
		section = warningsSection,
		position = 15
	)
	default boolean galvek()
	{
		return true;
	}

	@ConfigItem(
		keyName = "gargboss",
		name = "Gargoyle bosses",
		description = "Warn for Dawn and Dusk AoE",
		section = warningsSection,
		position = 16
	)
	default boolean gargoyleBoss()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vetion",
		name = "Vet'ion",
		description = "Warn for Vet'ion lightning",
		section = warningsSection,
		position = 17
	)
	default boolean vetion()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chaosfanatic",
		name = "Chaos Fanatic",
		description = "Warn for Chaos Fanatic AoE",
		section = warningsSection,
		position = 18
	)
	default boolean chaosFanatic()
	{
		return true;
	}

	@ConfigItem(
		keyName = "corp",
		name = "Corporeal Beast",
		description = "Warn for Corporeal Beast AoE",
		section = warningsSection,
		position = 19
	)
	default boolean corp()
	{
		return true;
	}

	@ConfigItem(
		keyName = "wintertodt",
		name = "Wintertodt snow fall",
		description = "Warn for Wintertodt snow fall",
		section = warningsSection,
		position = 20
	)
	default boolean wintertodt()
	{
		return true;
	}

	@ConfigItem(
		keyName = "isXarpusEnabled",
		name = "Xarpus",
		description = "Warn for Xarpus poison",
		section = warningsSection,
		position = 21
	)
	default boolean xarpus()
	{
		return true;
	}

	@ConfigItem(
		keyName = "addyDrags",
		name = "Addy drags",
		description = "Warn for Adamant dragon poison",
		section = warningsSection,
		position = 22
	)
	default boolean addyDrags()
	{
		return true;
	}

	@ConfigItem(
		keyName = "drake",
		name = "Drakes breath",
		description = "Warn for Drake breath",
		section = warningsSection,
		position = 23
	)
	default boolean drakes()
	{
		return true;
	}

	@ConfigItem(
		keyName = "cerbFire",
		name = "Cerberus fire",
		description = "Warn for Cerberus fire",
		section = warningsSection,
		position = 24
	)
	default boolean cerberus()
	{
		return true;
	}

	@ConfigItem(
		keyName = "demonicGorilla",
		name = "Demonic Gorilla",
		description = "Warn for Demonic Gorilla boulders",
		section = warningsSection,
		position = 25
	)
	default boolean demonicGorilla()
	{
		return true;
	}

	@ConfigItem(
		keyName = "verzik",
		name = "Verzik",
		description = "Warn for Verzik purple nylos and falling rocks",
		section = warningsSection,
		position = 26
	)
	default boolean verzik()
	{
		return true;
	}

	@ConfigItem(
		keyName = "alchemicalhydra",
		name = "Alchemical Hydra",
		description = "Warn for Alchemical Hydra attacks",
		section = warningsSection,
		position = 54
	)
	default boolean alchemicalHydra()
	{
		return true;
	}

	@ConfigItem(
		keyName = "araxxor",
		name = "Araxxor",
		description = "Warn for Araxxor acid",
		section = warningsSection,
		position = 55
	)
	default boolean araxxor()
	{
		return true;
	}

	@ConfigItem(
		keyName = "amoxliatl",
		name = "Amoxliatl",
		description = "Warn for Amoxliatl ice",
		section = warningsSection,
		position = 56
	)
	default boolean amoxliatl()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hueycoatl",
		name = "Hueycoatl",
		description = "Warn for Hueycoatl tail shockwaves",
		section = warningsSection,
		position = 57
	)
	default boolean hueycoatl()
	{
		return true;
	}

	@ConfigItem(
		keyName = "yama",
		name = "Yama",
		description = "Warn for Yama meteors",
		section = warningsSection,
		position = 58
	)
	default boolean yama()
	{
		return true;
	}

	@ConfigItem(
		keyName = "maggotking",
		name = "Maggot King",
		description = "Warn for Maggot King attacks",
		section = warningsSection,
		position = 59
	)
	default boolean maggotKing()
	{
		return true;
	}

	@ConfigItem(
		keyName = "madangel",
		name = "Mad Angel",
		description = "Mark Mad Angel balls of light",
		section = warningsSection,
		position = 60
	)
	default boolean madAngel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "scurrius",
		name = "Scurrius",
		description = "Warn for Scurrius falling debris",
		section = warningsSection,
		position = 61
	)
	default boolean scurrius()
	{
		return true;
	}

	@ConfigItem(
		keyName = "zalcano",
		name = "Zalcano",
		description = "Warn for Zalcano rocks and fire",
		section = warningsSection,
		position = 62
	)
	default boolean zalcano()
	{
		return true;
	}

	@ConfigItem(
		keyName = "vardorvis",
		name = "Vardorvis",
		description = "Warn for Vardorvis spikes",
		section = warningsSection,
		position = 63
	)
	default boolean vardorvis()
	{
		return true;
	}

	@ConfigItem(
		keyName = "phantommuspah",
		name = "Phantom Muspah",
		description = "Warn for Phantom Muspah spikes",
		section = warningsSection,
		position = 64
	)
	default boolean phantomMuspah()
	{
		return true;
	}

	@ConfigItem(
		keyName = "zebak",
		name = "Zebak",
		description = "Warn for Zebak acid and jugs, and mark the cover rocks",
		section = warningsSection,
		position = 65
	)
	default boolean zebak()
	{
		return true;
	}

	@ConfigItem(
		keyName = "baba",
		name = "Ba-Ba",
		description = "Warn for Ba-Ba rocks, boulders and coffin blasts",
		section = warningsSection,
		position = 66
	)
	default boolean baba()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fracturedarchive",
		name = "Fractured Archive",
		description = "Warn for Fractured Archive bosses",
		section = warningsSection,
		position = 67
	)
	default boolean fracturedArchive()
	{
		return true;
	}

	@ConfigItem(
		keyName = "olm",
		name = "Olm",
		description = "Warn for Great Olm AoE, acid pools and crystal spikes",
		section = olmSection,
		position = 27
	)
	default boolean olm()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bombDisplay",
		name = "Olm bombs",
		description = "Show a timer and coloured area for Olm's crystal bombs",
		section = olmSection,
		position = 28
	)
	default boolean bombDisplay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bombHeatmap",
		name = "Bomb heatmap",
		description = "Colour tiles by how many bombs reach them",
		section = olmSection,
		position = 29
	)
	default boolean bombHeatmap()
	{
		return false;
	}

	@Range(max = 100)
	@ConfigItem(
		keyName = "bombHeatmapOpacity",
		name = "Bomb opacity",
		description = "Opacity of the bomb heatmap",
		section = olmSection,
		position = 30
	)
	default int bombHeatmapOpacity()
	{
		return 50;
	}

	@ConfigItem(
		keyName = "lightning",
		name = "Olm lightning",
		description = "Show the tiles of Olm's lightning trails",
		section = olmSection,
		position = 31
	)
	default boolean olmLightning()
	{
		return true;
	}

	@ConfigItem(
		keyName = "aoeNotifyAll",
		name = "Notify for all warnings",
		description = "Notify for every warning",
		section = notificationsSection,
		position = 32
	)
	default Notification aoeNotifyAll()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "lizardmanaoenotify",
		name = "Lizardman shamans notify",
		description = "Notify for Lizardman shamans",
		section = notificationsSection,
		position = 33
	)
	default Notification shamansNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "archaeologistaoenotify",
		name = "Crazy Archaeologist notify",
		description = "Notify for Crazy Archaeologist",
		section = notificationsSection,
		position = 34
	)
	default Notification archaeologistNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "icedemonnotify",
		name = "Ice Demon notify",
		description = "Notify for Ice Demon",
		section = notificationsSection,
		position = 35
	)
	default Notification iceDemonNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "vasanotify",
		name = "Vasa notify",
		description = "Notify for Vasa",
		section = notificationsSection,
		position = 36
	)
	default Notification vasaNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "tektonnotify",
		name = "Tekton notify",
		description = "Notify for Tekton",
		section = notificationsSection,
		position = 37
	)
	default Notification tektonNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "vorkathnotify",
		name = "Vorkath notify",
		description = "Notify for Vorkath",
		section = notificationsSection,
		position = 38
	)
	default Notification vorkathNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "galveknotify",
		name = "Galvek notify",
		description = "Notify for Galvek",
		section = notificationsSection,
		position = 39
	)
	default Notification galvekNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "gargbossnotify",
		name = "Gargoyle bosses notify",
		description = "Notify for Gargoyle bosses",
		section = notificationsSection,
		position = 40
	)
	default Notification gargoyleBossNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "vetionnotify",
		name = "Vet'ion notify",
		description = "Notify for Vet'ion",
		section = notificationsSection,
		position = 41
	)
	default Notification vetionNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "chaosfanaticnotify",
		name = "Chaos Fanatic notify",
		description = "Notify for Chaos Fanatic",
		section = notificationsSection,
		position = 42
	)
	default Notification chaosFanaticNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "olmnotify",
		name = "Olm notify",
		description = "Notify for Olm",
		section = notificationsSection,
		position = 43
	)
	default Notification olmNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "bombDisplaynotify",
		name = "Olm bombs notify",
		description = "Notify for Olm bombs",
		section = notificationsSection,
		position = 44
	)
	default Notification olmBombsNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "lightningnotify",
		name = "Olm lightning notify",
		description = "Notify for Olm lightning",
		section = notificationsSection,
		position = 45
	)
	default Notification olmLightningNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "corpnotify",
		name = "Corporeal Beast notify",
		description = "Notify for Corporeal Beast",
		section = notificationsSection,
		position = 46
	)
	default Notification corpNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "wintertodtnotify",
		name = "Wintertodt snow fall notify",
		description = "Notify for Wintertodt snow fall",
		section = notificationsSection,
		position = 47
	)
	default Notification wintertodtNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "isXarpusEnablednotify",
		name = "Xarpus notify",
		description = "Notify for Xarpus",
		section = notificationsSection,
		position = 48
	)
	default Notification xarpusNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "addyDragsnotify",
		name = "Addy drags notify",
		description = "Notify for Addy drags",
		section = notificationsSection,
		position = 49
	)
	default Notification addyDragsNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "drakenotify",
		name = "Drakes breath notify",
		description = "Notify for Drakes breath",
		section = notificationsSection,
		position = 50
	)
	default Notification drakesNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "cerbFirenotify",
		name = "Cerberus fire notify",
		description = "Notify for Cerberus fire",
		section = notificationsSection,
		position = 51
	)
	default Notification cerberusNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "demonicGorillaNotify",
		name = "Demonic Gorilla notify",
		description = "Notify for Demonic Gorilla",
		section = notificationsSection,
		position = 52
	)
	default Notification demonicGorillaNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "verzikNotify",
		name = "Verzik notify",
		description = "Notify for Verzik",
		section = notificationsSection,
		position = 53
	)
	default Notification verzikNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "alchemicalhydranotify",
		name = "Alchemical Hydra notify",
		description = "Notify for Alchemical Hydra",
		section = notificationsSection,
		position = 68
	)
	default Notification alchemicalHydraNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "araxxornotify",
		name = "Araxxor notify",
		description = "Notify for Araxxor",
		section = notificationsSection,
		position = 69
	)
	default Notification araxxorNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "amoxliatlnotify",
		name = "Amoxliatl notify",
		description = "Notify for Amoxliatl",
		section = notificationsSection,
		position = 70
	)
	default Notification amoxliatlNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "hueycoatlnotify",
		name = "Hueycoatl notify",
		description = "Notify for Hueycoatl",
		section = notificationsSection,
		position = 71
	)
	default Notification hueycoatlNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "yamanotify",
		name = "Yama notify",
		description = "Notify for Yama",
		section = notificationsSection,
		position = 72
	)
	default Notification yamaNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "maggotkingnotify",
		name = "Maggot King notify",
		description = "Notify for Maggot King",
		section = notificationsSection,
		position = 73
	)
	default Notification maggotKingNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "madangelnotify",
		name = "Mad Angel notify",
		description = "Notify for Mad Angel",
		section = notificationsSection,
		position = 74
	)
	default Notification madAngelNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "scurriusnotify",
		name = "Scurrius notify",
		description = "Notify for Scurrius",
		section = notificationsSection,
		position = 75
	)
	default Notification scurriusNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "zalcanonotify",
		name = "Zalcano notify",
		description = "Notify for Zalcano",
		section = notificationsSection,
		position = 76
	)
	default Notification zalcanoNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "vardorvisnotify",
		name = "Vardorvis notify",
		description = "Notify for Vardorvis",
		section = notificationsSection,
		position = 77
	)
	default Notification vardorvisNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "phantommuspahnotify",
		name = "Phantom Muspah notify",
		description = "Notify for Phantom Muspah",
		section = notificationsSection,
		position = 78
	)
	default Notification phantomMuspahNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "zebaknotify",
		name = "Zebak notify",
		description = "Notify for Zebak",
		section = notificationsSection,
		position = 79
	)
	default Notification zebakNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "babanotify",
		name = "Ba-Ba notify",
		description = "Notify for Ba-Ba",
		section = notificationsSection,
		position = 80
	)
	default Notification babaNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "fracturedarchivenotify",
		name = "Fractured Archive notify",
		description = "Notify for Fractured Archive",
		section = notificationsSection,
		position = 81
	)
	default Notification fracturedArchiveNotify()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "helpfulColor",
		name = "Helpful colour",
		description = "Colour of tiles to go to or use, such as Zebak's cover rocks",
		section = overlaySection,
		position = 82
	)
	default Color helpfulColor()
	{
		return Color.GREEN;
	}

	@ConfigItem(
		keyName = "logIds",
		name = "Log IDs",
		description = "Log projectile, graphic, NPC and object IDs to the RuneLite log",
		section = developerSection,
		position = 83
	)
	default boolean logIds()
	{
		return false;
	}
}
