package com.plugin1;

import com.google.inject.Provides;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;
import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ProjectileMoved;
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

	/** Active protection style for the overlay; null when nothing to show. */
	@Getter
	@Nullable
	private PrayerStyle activePrayerStyle;

	/** Game tick when {@link #activePrayerStyle} should clear. */
	private int styleExpireTick;

	/** Deduplicate {@link ProjectileMoved} (fires every move). */
	private final Set<Projectile> seenProjectiles =
		Collections.newSetFromMap(new IdentityHashMap<>());

	@Override
	protected void startUp() throws Exception
	{
		clearActiveStyle();
		overlayManager.add(prayerOverlay);
		log.debug("Plugin1 started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(prayerOverlay);
		clearActiveStyle();
		seenProjectiles.clear();
		log.debug("Plugin1 stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Plugin1 says " + config.greeting(), null);
		}
		if (gameStateChanged.getGameState() == GameState.LOGIN_SCREEN
			|| gameStateChanged.getGameState() == GameState.HOPPING)
		{
			clearActiveStyle();
			seenProjectiles.clear();
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		Actor actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}

		int animationId = actor.getAnimation();
		PrayerStyle style = BossAttackMappings.styleForAnimation(animationId);
		if (style == null)
		{
			return;
		}

		int ticks = BossAttackMappings.displayTicksForAnimation(animationId);
		activateStyle(style, ticks);
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile projectile = event.getProjectile();
		if (!seenProjectiles.add(projectile))
		{
			return;
		}

		PrayerStyle style = BossAttackMappings.styleForProjectile(projectile.getId());
		if (style == null)
		{
			return;
		}

		if (!targetsLocalPlayer(projectile))
		{
			return;
		}

		int ticks = cyclesToTicks(projectile.getRemainingCycles());
		activateStyle(style, ticks);
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		int tick = client.getTickCount();
		if (activePrayerStyle != null && tick >= styleExpireTick)
		{
			activePrayerStyle = null;
		}

		Iterator<Projectile> it = seenProjectiles.iterator();
		while (it.hasNext())
		{
			if (it.next().getRemainingCycles() <= 0)
			{
				it.remove();
			}
		}
	}

	@Provides
	Plugin1Config provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(Plugin1Config.class);
	}

	private void activateStyle(PrayerStyle style, int ticksUntilImpact)
	{
		// Keep icon visible at least 2 ticks so it remains through hit timing.
		// Latest detected attack wins (single top-left icon; multi-hit queue is future work).
		int holdTicks = Math.max(ticksUntilImpact, 2);
		activePrayerStyle = style;
		styleExpireTick = client.getTickCount() + holdTicks;
	}

	private void clearActiveStyle()
	{
		activePrayerStyle = null;
		styleExpireTick = 0;
	}

	private boolean targetsLocalPlayer(Projectile projectile)
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return false;
		}

		Actor interacting = projectile.getInteracting();
		if (interacting == local)
		{
			return true;
		}

		Actor target = projectile.getTargetActor();
		return target == local;
	}

	static int cyclesToTicks(int remainingCycles)
	{
		if (remainingCycles <= 0)
		{
			return 1;
		}
		return (remainingCycles + 29) / 30;
	}
}
