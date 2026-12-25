package io.github.noahhhx.toolleprechaun.aoewarnings;

import io.github.noahhhx.toolleprechaun.aoewarnings.AoeWarningsConfig.VorkathMode;
import java.util.function.Function;
import java.util.function.Predicate;
import net.runelite.client.config.Notification;

public enum WarningSource
{
	SHAMANS(AoeWarningsConfig::shamans, AoeWarningsConfig::shamansNotify),
	ARCHAEOLOGIST(AoeWarningsConfig::archaeologist, AoeWarningsConfig::archaeologistNotify),
	ICE_DEMON(AoeWarningsConfig::iceDemon, AoeWarningsConfig::iceDemonNotify),
	VASA(AoeWarningsConfig::vasa, AoeWarningsConfig::vasaNotify),
	TEKTON(AoeWarningsConfig::tekton, AoeWarningsConfig::tektonNotify),
	VORKATH_BOMBS(c -> c.vorkathModes().contains(VorkathMode.BOMBS), AoeWarningsConfig::vorkathNotify),
	VORKATH_POOLS(c -> c.vorkathModes().contains(VorkathMode.POOLS), AoeWarningsConfig::vorkathNotify),
	VORKATH_SPAWN(c -> c.vorkathModes().contains(VorkathMode.SPAWN), AoeWarningsConfig::vorkathNotify),
	VORKATH_FIRES(c -> c.vorkathModes().contains(VorkathMode.FIRES), AoeWarningsConfig::vorkathNotify),
	GALVEK(AoeWarningsConfig::galvek, AoeWarningsConfig::galvekNotify),
	GARGOYLE_BOSS(AoeWarningsConfig::gargoyleBoss, AoeWarningsConfig::gargoyleBossNotify),
	VETION(AoeWarningsConfig::vetion, AoeWarningsConfig::vetionNotify),
	CHAOS_FANATIC(AoeWarningsConfig::chaosFanatic, AoeWarningsConfig::chaosFanaticNotify),
	OLM(AoeWarningsConfig::olm, AoeWarningsConfig::olmNotify),
	OLM_BOMBS(AoeWarningsConfig::bombDisplay, AoeWarningsConfig::olmBombsNotify),
	OLM_LIGHTNING(AoeWarningsConfig::olmLightning, AoeWarningsConfig::olmLightningNotify),
	CORP(AoeWarningsConfig::corp, AoeWarningsConfig::corpNotify),
	WINTERTODT(AoeWarningsConfig::wintertodt, AoeWarningsConfig::wintertodtNotify),
	XARPUS(AoeWarningsConfig::xarpus, AoeWarningsConfig::xarpusNotify),
	ADDY_DRAGS(AoeWarningsConfig::addyDrags, AoeWarningsConfig::addyDragsNotify),
	DRAKES(AoeWarningsConfig::drakes, AoeWarningsConfig::drakesNotify),
	CERBERUS(AoeWarningsConfig::cerberus, AoeWarningsConfig::cerberusNotify),
	DEMONIC_GORILLA(AoeWarningsConfig::demonicGorilla, AoeWarningsConfig::demonicGorillaNotify),
	VERZIK(AoeWarningsConfig::verzik, AoeWarningsConfig::verzikNotify),
	HYDRA(AoeWarningsConfig::alchemicalHydra, AoeWarningsConfig::alchemicalHydraNotify),
	ARAXXOR(AoeWarningsConfig::araxxor, AoeWarningsConfig::araxxorNotify),
	AMOXLIATL(AoeWarningsConfig::amoxliatl, AoeWarningsConfig::amoxliatlNotify),
	HUEYCOATL(AoeWarningsConfig::hueycoatl, AoeWarningsConfig::hueycoatlNotify),
	YAMA(AoeWarningsConfig::yama, AoeWarningsConfig::yamaNotify),
	MAGGOT_KING(AoeWarningsConfig::maggotKing, AoeWarningsConfig::maggotKingNotify),
	MAD_ANGEL(AoeWarningsConfig::madAngel, AoeWarningsConfig::madAngelNotify),
	SCURRIUS(AoeWarningsConfig::scurrius, AoeWarningsConfig::scurriusNotify),
	ZALCANO(AoeWarningsConfig::zalcano, AoeWarningsConfig::zalcanoNotify),
	VARDORVIS(AoeWarningsConfig::vardorvis, AoeWarningsConfig::vardorvisNotify),
	MUSPAH(AoeWarningsConfig::phantomMuspah, AoeWarningsConfig::phantomMuspahNotify),
	ZEBAK(AoeWarningsConfig::zebak, AoeWarningsConfig::zebakNotify),
	BABA(AoeWarningsConfig::baba, AoeWarningsConfig::babaNotify),
	FRACTURED_ARCHIVE(AoeWarningsConfig::fracturedArchive, AoeWarningsConfig::fracturedArchiveNotify);

	private final Predicate<AoeWarningsConfig> enabled;
	private final Function<AoeWarningsConfig, Notification> notification;

	WarningSource(Predicate<AoeWarningsConfig> enabled, Function<AoeWarningsConfig, Notification> notification)
	{
		this.enabled = enabled;
		this.notification = notification;
	}

	public boolean enabled(AoeWarningsConfig config)
	{
		return enabled.test(config);
	}

	/** The source's own notification if on, else the notify-all one (which may be off). */
	public Notification notification(AoeWarningsConfig config)
	{
		Notification own = notification.apply(config);
		return own.isEnabled() ? own : config.aoeNotifyAll();
	}
}
