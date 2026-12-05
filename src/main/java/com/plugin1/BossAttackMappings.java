package com.plugin1;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;

/**
 * Data-driven boss attack → {@link PrayerStyle} maps.
 * <p>
 * IDs sourced from docs/boss-attack-animation-ids.md (Confirmed / Plugin-sourced).
 * Prefer projectiles when the research doc marks them as the style signal.
 * Uncertain / DT2 / wildy gaps are listed as TODOs below — do not invent IDs.
 */
final class BossAttackMappings
{
	/**
	 * Default display window for animation-only tells (melee swings, Jad delayed pray).
	 * Long enough to cover typical hit timing; projectiles use remainingCycles instead.
	 */
	static final int DEFAULT_ANIM_DISPLAY_TICKS = 6;

	/**
	 * Jad-family delayed attack: keep icon up through fireball/boulder travel after the anim tell.
	 * Fight Caves hit is ~2t after anim; Inferno ~3t. Kept short enough that the icon clears in the
	 * gap before the next attack (Jad attack speed 8t) instead of lingering into stale secondary cues.
	 */
	static final int JAD_ANIM_DISPLAY_TICKS = 6;

	/**
	 * Extra ticks after a Jad anim during which matching projectile/GFX may confirm that style,
	 * and mismatched secondaries are treated as stale (e.g. spit-follow / late rock-smash).
	 */
	static final int JAD_SECONDARY_GRACE_TICKS = 2;

	/** Sotetseg melee queue (~6t in Microbot helpers). */
	static final int SOTETSEG_MELEE_DISPLAY_TICKS = 6;

	/** Mad Angel smite: charge then same-tick Magic pray (wiki ~4t to first strike). */
	static final int MAD_ANGEL_SMITE_DISPLAY_TICKS = 10;

	/** Mad Angel enraged smite: three strikes (≈4t then +2t after first). */
	static final int MAD_ANGEL_SMITE_ENRAGED_DISPLAY_TICKS = 14;

	/** Mad Angel sweep cleave delay (6t normal / 4t enrage). */
	static final int MAD_ANGEL_SWEEP_DISPLAY_TICKS = 8;

	private static final Map<Integer, PrayerStyle> ANIMATION_STYLES;
	private static final Map<Integer, Integer> ANIMATION_DISPLAY_TICKS;
	private static final Map<Integer, PrayerStyle> PROJECTILE_STYLES;
	private static final Map<Integer, PrayerStyle> GRAPHICS_STYLES;
	private static final Set<Integer> JAD_NPC_IDS;
	private static final Set<Integer> JAD_PROJECTILE_IDS;
	private static final Set<Integer> JAD_ATTACK_ANIMATIONS;

	static
	{
		Map<Integer, PrayerStyle> anim = new HashMap<>();
		Map<Integer, Integer> animTicks = new HashMap<>();
		Map<Integer, PrayerStyle> proj = new HashMap<>();
		Map<Integer, PrayerStyle> gfx = new HashMap<>();
		Set<Integer> jadNpcs = new HashSet<>();
		Set<Integer> jadProjs = new HashSet<>();
		Set<Integer> jadAnims = new HashSet<>();

		// --- Fight Caves / Inferno / Colosseum (Confirmed) ---
		// TzTok-Jad attack tells. Cache gamevals name these LORDMAGMUS_*; deprecated
		// AnimationID still labels them TZTOK_JAD_* (2652 range / 2655 melee / 2656 mage).
		putJadAnim(anim, animTicks, jadAnims, AnimationID.LORDMAGMUS_SMASH, PrayerStyle.MISSILES); // 2652
		putJadAnim(anim, animTicks, jadAnims, AnimationID.LORDMAGMUS_ATTACK, PrayerStyle.MELEE); // 2655
		putJadAnim(anim, animTicks, jadAnims, AnimationID.LORDMAGMUS_FIRE, PrayerStyle.MAGIC); // 2656
		putJadAnim(anim, animTicks, jadAnims, net.runelite.api.AnimationID.TZTOK_JAD_RANGE_ATTACK, PrayerStyle.MISSILES);
		putJadAnim(anim, animTicks, jadAnims, net.runelite.api.AnimationID.TZTOK_JAD_MAGIC_ATTACK, PrayerStyle.MAGIC);

		// JalTok-Jad (Inferno) — same delayed pray-on-animation pattern
		putJadAnim(anim, animTicks, jadAnims, AnimationID.JALTOKJAD_ATTACK_MELEE, PrayerStyle.MELEE); // 7590
		putJadAnim(anim, animTicks, jadAnims, AnimationID.JALTOKJAD_ATTACK_MAGIC, PrayerStyle.MAGIC); // 7592
		putJadAnim(anim, animTicks, jadAnims, AnimationID.JALTOKJAD_ATTACK_RANGED, PrayerStyle.MISSILES); // 7593

		// Jad mage/range spit projectiles. These are often location-targeted (no TargetActor),
		// so Plugin1Plugin must not require local-player interacting for these IDs.
		proj.put(SpotanimID.TZHAAR_FIRE_SPIT_TRAVEL, PrayerStyle.MAGIC); // 448
		proj.put(SpotanimID.TZHAAR_FIRE_SPIT_FOLLOW_TRAVEL, PrayerStyle.MISSILES); // 449 Inferno range
		jadProjs.add(SpotanimID.TZHAAR_FIRE_SPIT_TRAVEL);
		jadProjs.add(SpotanimID.TZHAAR_FIRE_SPIT_FOLLOW_TRAVEL);

		// Fight Caves ranged boulder is a spotanim/GFX (451), not projectile 449.
		gfx.put(SpotanimID.TZHAAR_ROCK_SMASH, PrayerStyle.MISSILES); // 451

		// Known Jad NPC IDs (Fight Caves, Inferno, Ket-Rak challenge, Deadman breach).
		jadNpcs.add(NpcID.TZHAAR_FIGHTCAVE_SWARM_BOSS); // 3127 TzTok-Jad
		jadNpcs.add(NpcID.CLANCUP_TZHAAR_FIGHTCAVE_SWARM_BOSS); // 6506
		jadNpcs.add(NpcID.INFERNO_JAD); // 7700
		jadNpcs.add(NpcID.INFERNO_JAD_FINALWAVE); // 7704
		jadNpcs.add(NpcID.JAD_CHALLENGE_JAD); // 10623
		jadNpcs.add(NpcID.DEADMAN_BREACH_JAD); // 13661
		jadNpcs.add(NpcID.DEADMAN_ALL_STARS_MISSION_JAD); // 15699

		// Jal-Ak / Jal-AkRek
		putAnim(anim, animTicks, 7582, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7581, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7583, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1380, PrayerStyle.MAGIC);
		proj.put(1378, PrayerStyle.MISSILES);
		proj.put(1381, PrayerStyle.MAGIC);
		proj.put(1379, PrayerStyle.MISSILES);

		// Jal-MejRah, Jal-Xil, Jal-Zek, Jal-ImKot
		putAnim(anim, animTicks, 7578, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1382, PrayerStyle.MISSILES);
		putAnim(anim, animTicks, 7604, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7605, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1376, PrayerStyle.MISSILES);
		putAnim(anim, animTicks, 7610, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7612, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1374, PrayerStyle.MAGIC);
		putAnim(anim, animTicks, 7597, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);

		// Colosseum (Plugin-sourced)
		putAnim(anim, animTicks, 10875, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Sol Heredit
		putAnim(anim, animTicks, 10871, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Jaguar
		putAnim(anim, animTicks, 10872, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Minotaur
		putAnim(anim, animTicks, 10874, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Shockwave
		putAnim(anim, animTicks, 10873, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Fremennik melee
		proj.put(2687, PrayerStyle.MAGIC);   // Manticore
		proj.put(2688, PrayerStyle.MISSILES);
		proj.put(2685, PrayerStyle.MAGIC);   // Serpent Shaman
		proj.put(2686, PrayerStyle.MISSILES); // Javelinic Colossus
		// TODO: Fremennik archer/seer projs 15/160 need region-gating (generic world IDs).

		// --- Theatre of Blood: Sotetseg / Verzik (Confirmed / Plugin-sourced) ---
		putAnim(anim, animTicks, 8138, PrayerStyle.MELEE, SOTETSEG_MELEE_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8139, PrayerStyle.MELEE, SOTETSEG_MELEE_DISPLAY_TICKS);
		proj.put(1606, PrayerStyle.MAGIC);
		proj.put(1607, PrayerStyle.MISSILES);
		// Verzik P3 autos — prefer projectiles targeting local player
		putAnim(anim, animTicks, 8124, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8125, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1594, PrayerStyle.MAGIC);
		proj.put(1593, PrayerStyle.MISSILES);
		// Verzik P2 range ball (style cue); lightning 1585 is special not overhead style
		proj.put(1583, PrayerStyle.MISSILES);
		// TODO: Maiden / Bloat / Xarpus primary attack anims uncertain — skip.
		// TODO: Nylocas Vasilias style follows NPC form ID (NpcChanged), not anim→style.

		// --- Chambers of Xeric (Confirmed projectiles) ---
		proj.put(1339, PrayerStyle.MAGIC);    // Olm mage auto
		proj.put(1340, PrayerStyle.MISSILES); // Olm range auto
		putAnim(anim, animTicks, 7482, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Tekton
		putAnim(anim, animTicks, 7483, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7484, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7478, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 7488, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		// TODO: Olm sphere specials via ChatMessage; per-style head anims uncertain.

		// --- Tombs of Amascut: Wardens / phantoms (Plugin-sourced) ---
		putAnim(anim, animTicks, 9659, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Wardens P2
		putAnim(anim, animTicks, 9660, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 9661, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(2224, PrayerStyle.MAGIC);
		proj.put(2241, PrayerStyle.MISSILES);
		proj.put(2204, PrayerStyle.MELEE);    // divine specials
		proj.put(2206, PrayerStyle.MISSILES);
		proj.put(2208, PrayerStyle.MAGIC);
		// Akkha / Zebak phantoms (P3)
		putAnim(anim, animTicks, 9772, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 9774, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(2181, PrayerStyle.MAGIC);    // Zebak phantom / final orbs
		proj.put(2187, PrayerStyle.MISSILES);
		// TODO: Akkha rotating auto anim→style uncertain (delayed projectile boss).
		// TODO: Wardens P3 slam pairs are typeless — no overhead.

		// --- Nightmare / Phosani (Plugin-sourced) ---
		putAnim(anim, animTicks, 8594, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8595, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8596, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);

		// --- Zulrah (Confirmed projectiles; form NPC ID also available) ---
		proj.put(1044, PrayerStyle.MAGIC);
		proj.put(1046, PrayerStyle.MISSILES);

		// --- Vorkath (Confirmed OpenOSRS regular autos; skip AOE specials) ---
		proj.put(1479, PrayerStyle.MAGIC);    // regular mage
		proj.put(1477, PrayerStyle.MISSILES); // regular ranged
		// TODO: dragonfire 393 / specials 1481–1484 are not 3-way flick overheads.

		// --- Alchemical Hydra (Confirmed OpenOSRS; MobCheck 1662/1663 conflict — prefer OpenOSRS) ---
		putAnim(anim, animTicks, 8235, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8236, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8242, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 8243, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1662, PrayerStyle.MAGIC);
		proj.put(1663, PrayerStyle.MISSILES);

		// --- Demonic Gorillas (Confirmed) ---
		putAnim(anim, animTicks, net.runelite.api.AnimationID.DEMONIC_GORILLA_MAGIC_ATTACK, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS); // 7225
		putAnim(anim, animTicks, net.runelite.api.AnimationID.DEMONIC_GORILLA_MELEE_ATTACK, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // 7226
		putAnim(anim, animTicks, net.runelite.api.AnimationID.DEMONIC_GORILLA_RANGED_ATTACK, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS); // 7227
		proj.put(1304, PrayerStyle.MAGIC);
		proj.put(1302, PrayerStyle.MISSILES);
		// TODO: boulder 856 is AOE dodge, not a protection style.

		// --- Mad Angel (Confirmed via RuneLite gameval AnimationID / SpotanimID) ---
		// Styles are Melee + Magic only — no Ranged attack on this boss (wiki + gamevals).
		// NPC ids: 16305–16315 (quest / cathedral variants).
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_MELEE, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // 4589
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SMITE, PrayerStyle.MAGIC, MAD_ANGEL_SMITE_DISPLAY_TICKS); // 4590 — same-tick Magic pray
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SMITE_ENRAGED, PrayerStyle.MAGIC, MAD_ANGEL_SMITE_ENRAGED_DISPLAY_TICKS); // 8543
		// Sweep cleave (dodge preferred; Protect Melee mitigates if hit)
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_01, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14429
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_02, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14430
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_LEFT, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14431
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_01, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14433
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_02, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14434
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_RIGHT, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14435
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_ENRAGED_01, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14437
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_ENRAGED_02, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14438
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_LEFT_ENRAGED, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14439
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_ENRAGED_01, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14440
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_ENRAGED_02, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14441
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_LEFT_RIGHT_ENRAGED, PrayerStyle.MELEE, MAD_ANGEL_SWEEP_DISPLAY_TICKS); // 14442
		// Blast / bomb — Protect Magic vs explosion; prefer projectile when present
		putAnim(anim, animTicks, AnimationID.NPC_MAD_ANGEL_ATTACK_BOMB_THROW, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS); // 14443
		proj.put(SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE, PrayerStyle.MAGIC); // 4015
		// Reset / VFX-only anims intentionally omitted (sweep reset 14432/14436, smite VFX 8542/8544).

		// --- Cerberus (Plugin-sourced) ---
		putAnim(anim, animTicks, 4492, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1243, PrayerStyle.MAGIC);
		proj.put(1244, PrayerStyle.MISSILES);

		// --- Hunllef / Gauntlet (Confirmed OpenOSRS; note MobCheck 1708 conflict) ---
		proj.put(1707, PrayerStyle.MAGIC);
		proj.put(1708, PrayerStyle.MAGIC);    // corrupted mage (OpenOSRS)
		proj.put(1711, PrayerStyle.MISSILES);
		proj.put(1712, PrayerStyle.MISSILES); // corrupted range

		// --- Phantom Muspah / Tormented Demon (Plugin-sourced) ---
		putAnim(anim, animTicks, 9920, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 9922, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(2329, PrayerStyle.MAGIC);
		proj.put(2330, PrayerStyle.MISSILES);
		putAnim(anim, animTicks, 10922, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1885, PrayerStyle.MAGIC);
		proj.put(1884, PrayerStyle.MISSILES);

		// --- Dagannoth Kings (Confirmed / Plugin-sourced) ---
		putAnim(anim, animTicks, 2853, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Rex
		putAnim(anim, animTicks, 2851, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS);
		putAnim(anim, animTicks, 2854, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS); // Prime
		putAnim(anim, animTicks, 2855, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS); // Supreme
		// TODO: Prime Water Wave proj 162 is generic — region-gate before enabling.
		proj.put(475, PrayerStyle.MISSILES); // Supreme spines
		proj.put(476, PrayerStyle.MISSILES);

		// --- God Wars (Confirmed / Plugin-sourced) ---
		putAnim(anim, animTicks, 6948, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // K'ril
		proj.put(1211, PrayerStyle.MAGIC);
		putAnim(anim, animTicks, 6964, PrayerStyle.MELEE, DEFAULT_ANIM_DISPLAY_TICKS); // Zilyana
		putAnim(anim, animTicks, 6967, PrayerStyle.MAGIC, DEFAULT_ANIM_DISPLAY_TICKS);
		proj.put(1220, PrayerStyle.MAGIC);
		putAnim(anim, animTicks, 6978, PrayerStyle.MISSILES, DEFAULT_ANIM_DISPLAY_TICKS); // Kree'arra
		// TODO: Graardor melee vs ranged slam anim split (7060 vs 7018/7020/7021) — verify live.

		// --- TODOs: Uncertain / DT2 / Wilderness gaps (no IDs wired) ---
		// TODO: Callisto/Artio, Venenatis/Spindel, Vet'ion/Calvar'ion — anim/proj IDs uncertain.
		// TODO: DT2 (Leviathan, Whisperer, Vardorvis, Duke) / Yama / Araxxor — timing only in research doc.
		// TODO: Kalphite Queen form-based styles — dump in-client.
		// TODO: Chaos Fanatic 551 / Crazy Archaeologist 1260 are AOE, not classic flick.

		ANIMATION_STYLES = Collections.unmodifiableMap(anim);
		ANIMATION_DISPLAY_TICKS = Collections.unmodifiableMap(animTicks);
		PROJECTILE_STYLES = Collections.unmodifiableMap(proj);
		GRAPHICS_STYLES = Collections.unmodifiableMap(gfx);
		JAD_NPC_IDS = Collections.unmodifiableSet(jadNpcs);
		JAD_PROJECTILE_IDS = Collections.unmodifiableSet(jadProjs);
		JAD_ATTACK_ANIMATIONS = Collections.unmodifiableSet(jadAnims);
	}

	private BossAttackMappings()
	{
	}

	static PrayerStyle styleForAnimation(int animationId)
	{
		return ANIMATION_STYLES.get(animationId);
	}

	static int displayTicksForAnimation(int animationId)
	{
		return ANIMATION_DISPLAY_TICKS.getOrDefault(animationId, DEFAULT_ANIM_DISPLAY_TICKS);
	}

	static PrayerStyle styleForProjectile(int projectileId)
	{
		return PROJECTILE_STYLES.get(projectileId);
	}

	static PrayerStyle styleForGraphics(int spotanimId)
	{
		return GRAPHICS_STYLES.get(spotanimId);
	}

	/**
	 * Jad spit projectiles are often aimed at a tile rather than {@code TargetActor}.
	 * When true, prayer activation must not require {@code targetsLocalPlayer}.
	 */
	static boolean isJadProjectile(int projectileId)
	{
		return JAD_PROJECTILE_IDS.contains(projectileId);
	}

	static boolean isJadNpc(int npcId)
	{
		return JAD_NPC_IDS.contains(npcId);
	}

	static boolean isJadAttackAnimation(int animationId)
	{
		return JAD_ATTACK_ANIMATIONS.contains(animationId);
	}

	static Map<Integer, PrayerStyle> animationStyles()
	{
		return ANIMATION_STYLES;
	}

	static Map<Integer, PrayerStyle> projectileStyles()
	{
		return PROJECTILE_STYLES;
	}

	static Set<Integer> jadNpcIds()
	{
		return JAD_NPC_IDS;
	}

	private static void putJadAnim(
		Map<Integer, PrayerStyle> styles,
		Map<Integer, Integer> ticks,
		Set<Integer> jadAnims,
		int animationId,
		PrayerStyle style)
	{
		putAnim(styles, ticks, animationId, style, JAD_ANIM_DISPLAY_TICKS);
		jadAnims.add(animationId);
	}

	private static void putAnim(
		Map<Integer, PrayerStyle> styles,
		Map<Integer, Integer> ticks,
		int animationId,
		PrayerStyle style,
		int displayTicks)
	{
		styles.put(animationId, style);
		ticks.put(animationId, displayTicks);
	}
}
