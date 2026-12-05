package com.plugin1;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.GraphicsObject;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Projectile;
import net.runelite.api.TileObject;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Plugin1"
)
public class Plugin1Plugin extends Plugin
{
	/** How long mechanic-active anim keeps the player true-tile helper. */
	private static final int MECHANIC_ACTIVE_TICKS = 25;

	/** Hard-coded login greeting (not exposed as a config option). */
	private static final String GREETING = "Hello";

	@Inject
	private Client client;

	@Inject
	private Plugin1Config config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private Plugin1PrayerOverlay prayerOverlay;

	@Inject
	private Plugin1TileOverlay tileOverlay;

	/** Active protection style for the overlay; null when nothing to show. */
	@Getter
	@Nullable
	private PrayerStyle activePrayerStyle;

	/** Game tick when {@link #activePrayerStyle} should clear. */
	private int styleExpireTick;

	/** Deduplicate {@link ProjectileMoved} (fires every move) — prayer path. */
	private final Set<Projectile> seenPrayerProjectiles =
		Collections.newSetFromMap(new IdentityHashMap<>());

	/** Deduplicate tile-hazard projectiles. */
	private final Set<Projectile> seenTileProjectiles =
		Collections.newSetFromMap(new IdentityHashMap<>());

	/** Timed ground hazards from projectiles / GFX / mechanic helpers. */
	private final List<TileHazard> timedHazards = new ArrayList<>();

	/** Persistent object hazards keyed by the tile object instance. */
	private final Map<TileObject, TileHazard> objectHazards = new ConcurrentHashMap<>();

	/** NPCs whose true tile is outlined. */
	private final Set<NPC> dangerNpcs = Collections.newSetFromMap(new IdentityHashMap<>());

	/** Graphics objects that mark dangerous tiles while unfinished. */
	private final Set<GraphicsObject> dangerGraphics =
		Collections.newSetFromMap(new IdentityHashMap<>());

	/** Tick until which player true-tile helper stays on (Woox / nados / etc.). */
	private int mechanicActiveUntilTick;

	/** Last Olm phase-power chat cue (informational; hazards still from projectiles). */
	@Nullable
	private String olmPowerHint;

	/**
	 * Per-NPC last Jad attack animation handled on the GameTick scan.
	 * Belt-and-suspenders with {@link AnimationChanged} for Fight Caves / Inferno Jad.
	 */
	private final Map<Integer, Integer> jadLastHandledAnim = new HashMap<>();

	/**
	 * Latest Jad attack style taken from an animation tell (authoritative).
	 * Used to accept matching projectile/GFX confirms and reject stale mismatched secondaries.
	 */
	@Nullable
	private PrayerStyle lastJadAnimStyle;

	/** Game tick when {@link #lastJadAnimStyle} was set. */
	private int lastJadAnimTick;

	@Override
	protected void startUp() throws Exception
	{
		clearActiveStyle();
		clearTileState();
		prayerOverlay.preloadSprites();
		applyPrayerOverlayPlacement(/* resetDragOverrides */ false);
		overlayManager.add(prayerOverlay);
		overlayManager.add(tileOverlay);
		log.debug("Plugin1 started!");
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(prayerOverlay);
		overlayManager.remove(tileOverlay);
		clearActiveStyle();
		clearTileState();
		log.debug("Plugin1 stopped!");
	}

	/**
	 * Snapshot of all tile highlights for the ground overlay (danger, safe, NPC, player).
	 */
	List<TileHazard> getTileHazards()
	{
		if (!config.tileIndicators())
		{
			return Collections.emptyList();
		}

		List<TileHazard> out = new ArrayList<>();
		out.addAll(timedHazards);
		out.addAll(objectHazards.values());

		for (NPC npc : dangerNpcs)
		{
			WorldPoint wp = npcWorldPoint(npc);
			if (wp != null)
			{
				out.add(new TileHazard(wp, 1, TileHazardKind.NPC_TRUE, Integer.MAX_VALUE));
			}
		}

		for (GraphicsObject go : dangerGraphics)
		{
			if (go.finished())
			{
				continue;
			}
			LocalPoint lp = go.getLocation();
			if (lp == null)
			{
				continue;
			}
			WorldPoint wp = WorldPoint.fromLocal(client, lp);
			out.add(new TileHazard(wp, 1, TileHazardKind.DANGER, Integer.MAX_VALUE));
		}

		if (shouldShowPlayerTrueTile())
		{
			Player local = client.getLocalPlayer();
			if (local != null)
			{
				WorldPoint wp = local.getWorldLocation();
				if (wp != null)
				{
					out.add(new TileHazard(wp, 1, TileHazardKind.PLAYER_TRUE, Integer.MAX_VALUE));
				}
			}
		}

		addMuspahSafespot(out);
		return out;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN)
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Plugin1 says " + GREETING, null);
		}
		if (gameStateChanged.getGameState() == GameState.LOGIN_SCREEN
			|| gameStateChanged.getGameState() == GameState.HOPPING)
		{
			clearActiveStyle();
			clearTileState();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"plugin1".equals(event.getGroup()))
		{
			return;
		}
		if ("prayerOverlayPlacement".equals(event.getKey()))
		{
			// New snap corner should win over a previous Alt-drag offset.
			applyPrayerOverlayPlacement(/* resetDragOverrides */ true);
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

		NPC npc = (NPC) actor;
		int animationId = npc.getAnimation();

		if (config.tileIndicators() && TileHazardMappings.isMechanicActiveAnimation(animationId))
		{
			mechanicActiveUntilTick = client.getTickCount() + MECHANIC_ACTIVE_TICKS;
		}

		if (!config.prayerIndicators())
		{
			return;
		}

		PrayerStyle style = BossAttackMappings.styleForAnimation(animationId);
		if (style == null)
		{
			return;
		}

		if (BossAttackMappings.isJadNpc(npc.getId()))
		{
			jadLastHandledAnim.put(npc.getIndex(), animationId);
			recordJadAnimStyle(style);
		}

		int ticks = BossAttackMappings.displayTicksForAnimation(animationId);
		activateStyle(style, ticks);
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile projectile = event.getProjectile();

		// Prayer path (deduped separately from tile path).
		if (config.prayerIndicators() && seenPrayerProjectiles.add(projectile))
		{
			int projectileId = projectile.getId();
			PrayerStyle style = BossAttackMappings.styleForProjectile(projectileId);
			int remainingCycles = projectile.getRemainingCycles();
			// Jad spit (448/449) is often tile-aimed with no TargetActor — still pray it.
			if (style != null && (BossAttackMappings.isJadProjectile(projectileId) || targetsLocalPlayer(projectile)))
			{
				if (BossAttackMappings.isJadProjectile(projectileId))
				{
					// Use real travel time only — do not pad dying projectiles back up to a full
					// Jad TTL (that re-arms stale spit-follow / range cues after prune).
					if (acceptJadSecondaryCue(style, remainingCycles, client.getTickCount()))
					{
						activateStyle(style, cyclesToTicks(remainingCycles));
					}
				}
				else
				{
					activateStyle(style, cyclesToTicks(remainingCycles));
				}
			}
		}

		if (!config.tileIndicators())
		{
			return;
		}

		if (!seenTileProjectiles.add(projectile))
		{
			return;
		}

		Integer aoe = TileHazardMappings.aoeSizeForProjectile(projectile.getId());
		if (aoe == null)
		{
			return;
		}

		WorldPoint target = projectile.getTargetPoint();
		if (target == null)
		{
			return;
		}

		int landTick = client.getTickCount() + cyclesToTicks(projectile.getRemainingCycles());
		int expire = landTick + TileHazardMappings.lingerTicksForProjectile(projectile.getId());
		timedHazards.add(new TileHazard(target, aoe, TileHazardKind.DANGER, expire));
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		if (!config.tileIndicators())
		{
			return;
		}
		trackObject(event.getGameObject());
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		objectHazards.remove(event.getGameObject());
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (!config.tileIndicators())
		{
			return;
		}
		NPC npc = event.getNpc();
		if (TileHazardMappings.isDangerNpc(npc.getId()))
		{
			dangerNpcs.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		dangerNpcs.remove(event.getNpc());
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		GraphicsObject go = event.getGraphicsObject();
		int gfxId = go.getId();

		// Fight Caves Jad ranged boulder is GFX 451 (TZHAAR_ROCK_SMASH), not a projectile.
		// Only confirm/extend when it matches a recent range anim (or the active style) —
		// late/stale rock-smash must not flip Magic → Missiles after a mage attack ends.
		if (config.prayerIndicators())
		{
			PrayerStyle gfxStyle = BossAttackMappings.styleForGraphics(gfxId);
			if (gfxStyle != null && acceptJadSecondaryCue(gfxStyle, Integer.MAX_VALUE, client.getTickCount()))
			{
				activateStyle(gfxStyle, BossAttackMappings.JAD_ANIM_DISPLAY_TICKS);
			}
		}

		if (!config.tileIndicators())
		{
			return;
		}
		if (TileHazardMappings.isDangerGraphics(gfxId))
		{
			dangerGraphics.add(go);
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String msg = event.getMessage();
		if (msg == null)
		{
			return;
		}
		// Olm phase power — informational; tile hazards still come from projectiles.
		String lower = msg.toLowerCase();
		if (lower.contains("power of acid"))
		{
			olmPowerHint = "Acid";
		}
		else if (lower.contains("power of flame"))
		{
			olmPowerHint = "Flame";
		}
		else if (lower.contains("power of crystal"))
		{
			olmPowerHint = "Crystal";
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		int tick = client.getTickCount();
		if (activePrayerStyle != null && tick >= styleExpireTick)
		{
			activePrayerStyle = null;
		}

		if (config.prayerIndicators())
		{
			scanJadAnimations();
		}

		pruneProjectiles(seenPrayerProjectiles);
		pruneProjectiles(seenTileProjectiles);

		timedHazards.removeIf(h -> h.isExpired(tick));

		dangerGraphics.removeIf(GraphicsObject::finished);

		if (tick >= mechanicActiveUntilTick)
		{
			mechanicActiveUntilTick = 0;
		}

		if (olmPowerHint != null)
		{
			log.debug("Olm phase power: {}", olmPowerHint);
		}
	}

	@Provides
	Plugin1Config provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(Plugin1Config.class);
	}

	/**
	 * Apply the configured snap corner. When {@code resetDragOverrides} is true (user changed the
	 * placement setting), clear OverlayManager-persisted preferred location/position so the new
	 * corner takes effect. On startup, leave any saved Alt-drag position intact.
	 */
	private void applyPrayerOverlayPlacement(boolean resetDragOverrides)
	{
		prayerOverlay.applyPlacement(config.prayerOverlayPlacement());
		if (resetDragOverrides)
		{
			overlayManager.resetOverlay(prayerOverlay);
			prayerOverlay.applyPlacement(config.prayerOverlayPlacement());
		}
	}

	private void trackObject(GameObject object)
	{
		int id = object.getId();
		Integer dangerAoe = TileHazardMappings.aoeSizeForDangerObject(id);
		if (dangerAoe != null)
		{
			WorldPoint wp = WorldPoint.fromLocalInstance(client, object.getLocalLocation());
			objectHazards.put(object, new TileHazard(wp, dangerAoe, TileHazardKind.DANGER, Integer.MAX_VALUE));
			return;
		}
		Integer safeAoe = TileHazardMappings.aoeSizeForSafeObject(id);
		if (safeAoe != null)
		{
			WorldPoint wp = WorldPoint.fromLocalInstance(client, object.getLocalLocation());
			objectHazards.put(object, new TileHazard(wp, safeAoe, TileHazardKind.SAFE, Integer.MAX_VALUE));
		}
	}

	private boolean shouldShowPlayerTrueTile()
	{
		if (mechanicActiveUntilTick > client.getTickCount())
		{
			return true;
		}
		// Keep Woox helper while Vorkath acid pools are on the ground.
		for (TileHazard h : objectHazards.values())
		{
			if (h.getKind() == TileHazardKind.DANGER)
			{
				return true;
			}
		}
		for (TileHazard h : timedHazards)
		{
			if (h.getKind() == TileHazardKind.DANGER)
			{
				return true;
			}
		}
		return !dangerNpcs.isEmpty() || !dangerGraphics.isEmpty();
	}

	private void addMuspahSafespot(List<TileHazard> out)
	{
		int[] regions = client.getMapRegions();
		if (regions == null)
		{
			return;
		}
		boolean inMuspah = false;
		for (int region : regions)
		{
			if (region == TileHazardMappings.MUSPAH_SAFE_REGION)
			{
				inMuspah = true;
				break;
			}
		}
		if (!inMuspah)
		{
			return;
		}

		Player local = client.getLocalPlayer();
		int plane = local != null ? local.getWorldLocation().getPlane() : 0;
		WorldPoint safespot = WorldPoint.fromRegion(
			TileHazardMappings.MUSPAH_SAFE_REGION,
			TileHazardMappings.MUSPAH_SAFE_REGION_X,
			TileHazardMappings.MUSPAH_SAFE_REGION_Y,
			plane);
		out.add(new TileHazard(safespot, 1, TileHazardKind.SAFE, Integer.MAX_VALUE, "Muspah dark"));
	}

	@Nullable
	private WorldPoint npcWorldPoint(NPC npc)
	{
		LocalPoint lp = npc.getLocalLocation();
		if (lp == null)
		{
			return null;
		}
		return WorldPoint.fromLocalInstance(client, lp);
	}

	/**
	 * Poll Jad NPCs each tick in case {@link AnimationChanged} was missed (instances /
	 * multi-Jad Inferno waves). Dedupes per NPC index + animation id.
	 */
	private void scanJadAnimations()
	{
		List<NPC> npcs = client.getNpcs();
		if (npcs == null || npcs.isEmpty())
		{
			return;
		}

		Set<Integer> alive = new HashSet<>();
		for (NPC npc : npcs)
		{
			if (!BossAttackMappings.isJadNpc(npc.getId()))
			{
				continue;
			}

			int index = npc.getIndex();
			alive.add(index);
			int animationId = npc.getAnimation();
			Integer last = jadLastHandledAnim.get(index);
			if (last != null && last == animationId)
			{
				continue;
			}
			jadLastHandledAnim.put(index, animationId);

			PrayerStyle style = BossAttackMappings.styleForAnimation(animationId);
			if (style == null)
			{
				continue;
			}

			recordJadAnimStyle(style);
			activateStyle(style, BossAttackMappings.displayTicksForAnimation(animationId));
		}

		jadLastHandledAnim.keySet().retainAll(alive);
	}

	private void recordJadAnimStyle(PrayerStyle style)
	{
		lastJadAnimStyle = style;
		lastJadAnimTick = client.getTickCount();
	}

	/**
	 * Jad projectile/GFX cues may confirm or extend a style, but must not prematurely switch to a
	 * different style after an attack ends (e.g. spit-follow 449 / late GFX 451 → Missiles while
	 * Magic was the last real attack). Animations remain authoritative and always apply ASAP.
	 *
	 * @param incoming style implied by the secondary cue
	 * @param remainingCycles projectile remaining cycles, or {@link Integer#MAX_VALUE} for GFX
	 * @param tick current game tick
	 */
	boolean acceptJadSecondaryCue(PrayerStyle incoming, int remainingCycles, int tick)
	{
		return shouldAcceptJadSecondary(
			activePrayerStyle,
			lastJadAnimStyle,
			lastJadAnimTick,
			incoming,
			remainingCycles,
			tick);
	}

	/**
	 * Pure Jad secondary-cue gate (package-visible for unit tests).
	 */
	static boolean shouldAcceptJadSecondary(
		@Nullable PrayerStyle activeStyle,
		@Nullable PrayerStyle lastAnimStyle,
		int lastAnimTick,
		PrayerStyle incoming,
		int remainingCycles,
		int tick)
	{
		if (incoming == null)
		{
			return false;
		}

		// Dying / already-landed projectiles are stale — never re-arm a style from them.
		if (remainingCycles <= 0)
		{
			return false;
		}

		int animAge = tick - lastAnimTick;
		boolean recentMatchingAnim = lastAnimStyle == incoming
			&& animAge >= 0
			&& animAge <= BossAttackMappings.JAD_ANIM_DISPLAY_TICKS + BossAttackMappings.JAD_SECONDARY_GRACE_TICKS;
		boolean recentDifferentAnim = lastAnimStyle != null
			&& lastAnimStyle != incoming
			&& animAge >= 0
			&& animAge <= BossAttackMappings.JAD_ANIM_DISPLAY_TICKS + BossAttackMappings.JAD_SECONDARY_GRACE_TICKS;

		// Confirm / extend the anim tell, or the same style already shown.
		if (recentMatchingAnim || activeStyle == incoming)
		{
			return true;
		}

		// Mismatched secondary right after another Jad style's anim = premature flicker — hide gap.
		if (recentDifferentAnim)
		{
			return false;
		}

		// Cold-start / anim-missed fallback: only fresh travel (or GFX sentinel) with a blank overlay.
		if (activeStyle == null)
		{
			return remainingCycles > 30 || remainingCycles == Integer.MAX_VALUE;
		}

		// Do not let a secondary cue override a different active style (anim handles real switches).
		return false;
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
		seenPrayerProjectiles.clear();
		jadLastHandledAnim.clear();
		lastJadAnimStyle = null;
		lastJadAnimTick = 0;
	}

	private void clearTileState()
	{
		seenTileProjectiles.clear();
		timedHazards.clear();
		objectHazards.clear();
		dangerNpcs.clear();
		dangerGraphics.clear();
		mechanicActiveUntilTick = 0;
		olmPowerHint = null;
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

	private static void pruneProjectiles(Set<Projectile> set)
	{
		Iterator<Projectile> it = set.iterator();
		while (it.hasNext())
		{
			if (it.next().getRemainingCycles() <= 0)
			{
				it.remove();
			}
		}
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
