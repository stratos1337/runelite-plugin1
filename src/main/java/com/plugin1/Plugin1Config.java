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
		keyName = "greeting",
		name = "Welcome Greeting",
		description = "The message to show to the user when they login",
		position = 0
	)
	default String greeting()
	{
		return "Hello";
	}

	@ConfigItem(
		keyName = "tileIndicators",
		name = "Tile movement indicators",
		description = "Highlight dangerous / safe tiles for boss and slayer movement mechanics (acid, poison, tornadoes, etc.)",
		section = overlaysSection,
		position = 1
	)
	default boolean tileIndicators()
	{
		return true;
	}
}
