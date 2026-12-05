package com.plugin1;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Plugin1"
)
public class Plugin1Plugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private Plugin1Config config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private Plugin1PrayerOverlay prayerOverlay;

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(prayerOverlay);
		log.debug("Plugin1 started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(prayerOverlay);
		log.debug("Plugin1 stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Plugin1 says " + config.greeting(), null);
		}
	}

	@Provides
	Plugin1Config provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(Plugin1Config.class);
	}
}
