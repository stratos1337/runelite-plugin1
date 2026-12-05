package com.plugin1;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("plugin1")
public interface Plugin1Config extends Config
{
	@ConfigSection(
		name = "Overlays",
		description = "Prayer and tile movement indicators",
		position = 0
	)
	String overlaysSection = "overlays";

	@ConfigItem(
		keyName = "prayerIndicators",
		name = "Prayer overlay",
		description = "Show Protect from Melee / Magic / Missiles icon for known boss attack tells (Jad, Inferno, raids, etc.)",
		section = overlaysSection,
		position = 0
	)
	default boolean prayerIndicators()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tileIndicators",
		name = "Tile / movement indicators",
		description = "Highlight dangerous / safe tiles for boss and slayer movement mechanics (acid, poison, tornadoes, etc.). Jad is prayer-only — no tile hazards are wired for Fight Caves / Inferno Jad.",
		section = overlaysSection,
		position = 1
	)
	default boolean tileIndicators()
	{
		return true;
	}
}
