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
		keyName = "prayerOverlayPlacement",
		name = "Prayer overlay placement",
		description = "Default snap corner for the prayer icon. Hold Alt and drag the overlay to fine-tune; RuneLite saves the position automatically. Right-click the overlay → Reset to restore this corner.",
		section = overlaysSection,
		position = 1
	)
	default PrayerOverlayPlacement prayerOverlayPlacement()
	{
		return PrayerOverlayPlacement.TOP_LEFT;
	}

	@ConfigItem(
		keyName = "prayerOverlayPreview",
		name = "Prayer overlay preview",
		description = "Keep a prayer icon visible even between attacks so you can Alt-drag it without waiting for a boss tell.",
		section = overlaysSection,
		position = 2
	)
	default boolean prayerOverlayPreview()
	{
		return false;
	}

	@ConfigItem(
		keyName = "tileIndicators",
		name = "Tile / movement indicators",
		description = "Highlight dangerous / safe tiles for boss and slayer movement mechanics (acid, poison, tornadoes, etc.). Jad is prayer-only — no tile hazards are wired for Fight Caves / Inferno Jad. Tile highlights are world-fixed (not a movable panel).",
		section = overlaysSection,
		position = 3
	)
	default boolean tileIndicators()
	{
		return true;
	}
}
