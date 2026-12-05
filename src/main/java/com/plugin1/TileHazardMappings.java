package com.plugin1;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;

/**
 * Data-driven maps for tile / movement hazard overlays.
 * <p>
 * IDs from {@code docs/boss-tile-movement-mechanics.md} + gameval constants.
 * Entries marked TODO need a live ID dump before relying on them.
 */
final class TileHazardMappings
{
	/** Extra ticks to keep a landing highlight after the projectile arrives. */
	static final int DEFAULT_LINGER_TICKS = 4;
	static final int ACID_LINGER_TICKS = 30;
	static final int POOL_LINGER_TICKS = 20;

	/** Muspah darkness safespot — region 11330, local (28, 29). */
	static final int MUSPAH_SAFE_REGION = 11330;
	static final int MUSPAH_SAFE_REGION_X = 28;
	static final int MUSPAH_SAFE_REGION_Y = 29;

	/** Hydra lair region for optional vent markers (static pack). */
	static final int HYDRA_LAIR_REGION = 5536;

	/*
	 * ObjectID1 is package-private in runelite-api, so mirror the gameval ints here.
	 * Names match net.runelite.api.gameval.ObjectID1.
	 */
	static final int OBJ_VORKATH_ACID = 32000;
	static final int OBJ_NIGHTMARE_SPORES_INITIAL = 37738;
	static final int OBJ_NIGHTMARE_SPORES = 37739;
	static final int OBJ_NIGHTMARE_SEGMENT_UNSAFE_INITIAL = 37740;
	static final int OBJ_NIGHTMARE_SEGMENT_UNSAFE_READY = 37741;
	static final int OBJ_NIGHTMARE_SEGMENT_UNSAFE = 37742;
	static final int OBJ_NIGHTMARE_SEGMENT_SAFE_INITIAL = 37743;
	static final int OBJ_NIGHTMARE_SEGMENT_SAFE_READY = 37744;
	static final int OBJ_NIGHTMARE_SEGMENT_SAFE = 37745;

	private TileHazardMappings()
	{
	}

	/**
	 * Projectile ID → AoE diameter (tiles). Landing tile is the projectile target.
	 */
	private static final Map<Integer, Integer> PROJECTILE_AOE;

	/**
	 * Projectile ID → linger ticks after impact (pools that stay on the ground).
	 */
	private static final Map<Integer, Integer> PROJECTILE_LINGER;

	/** Ground / game object IDs that are dangerous while present. */
	private static final Map<Integer, Integer> DANGER_OBJECT_AOE;

	/** Ground / game object IDs that are safe stand tiles while present. */
	private static final Map<Integer, Integer> SAFE_OBJECT_AOE;

	/** Graphics / spotanim IDs that mark dangerous tiles while the GFX exists. */
	private static final Set<Integer> DANGER_GRAPHICS;

	/** NPC IDs whose true tile should be outlined as danger while alive. */
	private static final Set<Integer> DANGER_NPC_TRUE_TILE;

	/** Animations that arm a short “mechanic active” window (player true-tile helper). */
	private static final Set<Integer> MECHANIC_ACTIVE_ANIMS;

	static
	{
		Map<Integer, Integer> aoe = new HashMap<>();
		Map<Integer, Integer> linger = new HashMap<>();

		// --- Vorkath (P0) ---
		aoe.put(SpotanimID.VORKATH_ACID_TRAVEL, 1);          // 1483 acid pool
		linger.put(SpotanimID.VORKATH_ACID_TRAVEL, ACID_LINGER_TICKS);
		aoe.put(SpotanimID.VORKATH_AREA_SMALL_TRAVEL, 1);    // 1482 tick fire
		aoe.put(SpotanimID.VORKATH_AREA_TRAVEL, 3);          // 1481 bomb
		aoe.put(SpotanimID.VORKATH_SPAWN_TRAVEL, 1);         // 1484 zombified spawn

		// --- Alchemical Hydra (P0) ---
		aoe.put(SpotanimID.HYDRABOSS_POOLS_PROJ, 1);         // 1644 poison
		linger.put(SpotanimID.HYDRABOSS_POOLS_PROJ, POOL_LINGER_TICKS);
		aoe.put(SpotanimID.HYDRABOSS_LIGHTNING_CASTER, 1);   // 1664
		aoe.put(SpotanimID.HYDRABOSS_LIGHTNING_TRAVEL, 1);   // 1665

		// --- Cerberus (P0) — wiki 1×1; OpenOSRS historically used 2 ---
		aoe.put(SpotanimID.CERBERUS_SPECIAL_ATTACK_FLAME, 1); // 1247

		// --- Olm (P0) ---
		aoe.put(SpotanimID.OLM_ACID_SPIT, 1);                // 1354
		aoe.put(SpotanimID.OLM_FIREWALL_TRAVEL, 1);          // 1347
		aoe.put(SpotanimID.OLM_FIREWALL_TRAVEL_2, 1);        // 1348
		// Falling crystal: OpenOSRS AoE 3; wiki often 1×1 — verify in-client
		aoe.put(SpotanimID.OLM_CRYSTALROCK_FALLING, 3);      // 1357
		aoe.put(SpotanimID.OLM_BURNWITHME_TRAVEL, 1);        // 1349
		aoe.put(SpotanimID.OLM_CRYSTAL_BOMB_TRAVEL, 1);      // 1352 trail/bomb travel

		// --- Demonic Gorilla (P1) — OpenOSRS ProjectileID.DEMONIC_GORILLA_BOULDER = 856 ---
		aoe.put(856, 1);

		// --- Mad Angel bomb impact (tile land) ---
		aoe.put(SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE, 1);

		// TODO: Araxxor acid, DT2 shadows/axes/tentacles, Sol molten sand — live dump
		// Jad (Fight Caves / Inferno) intentionally omitted: prayer-only fight, no tile AoE overlays.

		PROJECTILE_AOE = Collections.unmodifiableMap(aoe);
		PROJECTILE_LINGER = Collections.unmodifiableMap(linger);

		Map<Integer, Integer> dangerObj = new HashMap<>();
		dangerObj.put(OBJ_VORKATH_ACID, 1);
		dangerObj.put(ObjectID.SNAKEBOSS_POISONCLOUD, 3); // Zulrah venom clouds — 3×3 footprint
		dangerObj.put(OBJ_NIGHTMARE_SPORES, 3);           // stay >1 tile away
		dangerObj.put(OBJ_NIGHTMARE_SPORES_INITIAL, 3);
		dangerObj.put(OBJ_NIGHTMARE_SEGMENT_UNSAFE, 1);
		dangerObj.put(OBJ_NIGHTMARE_SEGMENT_UNSAFE_READY, 1);
		dangerObj.put(OBJ_NIGHTMARE_SEGMENT_UNSAFE_INITIAL, 1);
		// TODO: Zebak poison ground object IDs — dump in-raid
		DANGER_OBJECT_AOE = Collections.unmodifiableMap(dangerObj);

		Map<Integer, Integer> safeObj = new HashMap<>();
		safeObj.put(OBJ_NIGHTMARE_SEGMENT_SAFE, 1);
		safeObj.put(OBJ_NIGHTMARE_SEGMENT_SAFE_READY, 1);
		safeObj.put(OBJ_NIGHTMARE_SEGMENT_SAFE_INITIAL, 1); // blossom quadrant
		SAFE_OBJECT_AOE = Collections.unmodifiableMap(safeObj);

		Set<Integer> gfx = new HashSet<>();
		// Hydra landed poison pools (facing variants)
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_0);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_45);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_90);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_135);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_180);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_225);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_270);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDED_315);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_0);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_45);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_90);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_135);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_180);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_225);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_270);
		gfx.add(SpotanimID.HYDRABOSS_POOLS_LANDING_315);
		gfx.add(SpotanimID.HYDRABOSS_LIGHTNING_CASTER);
		gfx.add(SpotanimID.HYDRABOSS_LIGHTNING_TRAVEL);
		// Ba-Ba rockfall shadows
		gfx.add(SpotanimID.TOA_BABA_ROCK_FALL);
		gfx.add(SpotanimID.TOA_BABA_ROCK_FALL_FASTER);
		gfx.add(SpotanimID.TOA_BABA_ROCK_FALL_FASTEST);
		// Cerberus flame variants (if presented as GFX)
		gfx.add(SpotanimID.VFX_FLAMES_OF_CERBERUS_1X1);
		// TODO: Nightmare claw shadow GFX — dump; Inferno blob orb landing — verify
		DANGER_GRAPHICS = Collections.unmodifiableSet(gfx);

		Set<Integer> npcs = new HashSet<>();
		// Hunllef tornado crystals (normal + corrupted)
		npcs.add(NpcID.CRYSTAL_HUNLLEF_CRYSTALS);
		npcs.add(NpcID.CRYSTAL_HUNLLEF_CRYSTALS_HM);
		// Nightmare / Phosani husks
		npcs.add(NpcID.NIGHTMARE_HUSK_MAGIC);
		npcs.add(NpcID.NIGHTMARE_HUSK_RANGED);
		npcs.add(NpcID.NIGHTMARE_CHALLENGE_HUSK_MAGIC);
		npcs.add(NpcID.NIGHTMARE_CHALLENGE_HUSK_RANGED);
		// Zebak tidal waves
		npcs.add(NpcID.TOA_ZEBAK_WAVE);
		npcs.add(NpcID.TOA_ZEBAK_WAVE_BLOODY);
		// Ba-Ba cracked boulder + rubble
		npcs.add(NpcID.TOA_BABA_BOULDER_WEAK);
		npcs.add(NpcID.TOA_BABA_BOULDER);
		npcs.add(NpcID.TOA_BABA_RUBBLE);
		npcs.add(NpcID.TOA_BABA_RUBBLE_2);
		npcs.add(NpcID.TOA_BABA_RUBBLE_3);
		npcs.add(NpcID.TOA_BABA_RUBBLE_4);
		// TODO: Muspah spike NPC IDs — dump; Inferno blob NPC true tile if useful
		DANGER_NPC_TRUE_TILE = Collections.unmodifiableSet(npcs);

		Set<Integer> anims = new HashSet<>();
		anims.add(AnimationID.DS2_VORKATH_ACID);           // 7957
		anims.add(AnimationID.DS2_VORKATH_RANGED_UP);      // 7960 fireball/spawn
		anims.add(AnimationID.HYDRA_STAGE_1_ATTACK_SPECIAL); // 8234 poison
		anims.add(AnimationID.HYDRA_STAGE_2_ATTACK_SPECIAL); // 8241 lightning
		anims.add(AnimationID.HYDRA_STAGE_3_ATTACK_SPECIAL); // 8248 fire
		anims.add(AnimationID.HUNLLEF_ATTACK_SPECIAL);     // 8418 tornadoes
		MECHANIC_ACTIVE_ANIMS = Collections.unmodifiableSet(anims);
	}

	@Nullable
	static Integer aoeSizeForProjectile(int projectileId)
	{
		return PROJECTILE_AOE.get(projectileId);
	}

	static int lingerTicksForProjectile(int projectileId)
	{
		return PROJECTILE_LINGER.getOrDefault(projectileId, DEFAULT_LINGER_TICKS);
	}

	@Nullable
	static Integer aoeSizeForDangerObject(int objectId)
	{
		return DANGER_OBJECT_AOE.get(objectId);
	}

	@Nullable
	static Integer aoeSizeForSafeObject(int objectId)
	{
		return SAFE_OBJECT_AOE.get(objectId);
	}

	static boolean isDangerGraphics(int spotanimId)
	{
		return DANGER_GRAPHICS.contains(spotanimId);
	}

	static boolean isDangerNpc(int npcId)
	{
		return DANGER_NPC_TRUE_TILE.contains(npcId);
	}

	static boolean isMechanicActiveAnimation(int animationId)
	{
		return MECHANIC_ACTIVE_ANIMS.contains(animationId);
	}

	/** Exposed for unit tests. */
	static Map<Integer, Integer> projectileAoeView()
	{
		return PROJECTILE_AOE;
	}

	static Set<Integer> dangerNpcView()
	{
		return DANGER_NPC_TRUE_TILE;
	}

	static Set<Integer> dangerGraphicsView()
	{
		return DANGER_GRAPHICS;
	}
}
