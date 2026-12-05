package com.plugin1;

import net.runelite.api.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.SpotanimID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class BossAttackMappingsTest
{
	@Test
	public void jadAnimationsMapToStyles()
	{
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(2652));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(2655));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(AnimationID.TZTOK_JAD_MAGIC_ATTACK));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.LORDMAGMUS_SMASH));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.LORDMAGMUS_ATTACK));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.LORDMAGMUS_FIRE));
		assertEquals(Integer.valueOf(BossAttackMappings.JAD_ANIM_DISPLAY_TICKS),
			Integer.valueOf(BossAttackMappings.displayTicksForAnimation(2652)));
		assertTrue(BossAttackMappings.isJadAttackAnimation(2652));
		assertTrue(BossAttackMappings.isJadAttackAnimation(2655));
		assertTrue(BossAttackMappings.isJadAttackAnimation(2656));
	}

	@Test
	public void infernoAndNightmareAnimations()
	{
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(7590));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(7592));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(7593));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_MELEE));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_MAGIC));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_RANGED));
		assertTrue(BossAttackMappings.isJadAttackAnimation(7590));
		assertTrue(BossAttackMappings.isJadAttackAnimation(7592));
		assertTrue(BossAttackMappings.isJadAttackAnimation(7593));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(8594));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(8595));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(8596));
		assertFalse(BossAttackMappings.isJadAttackAnimation(8594));
	}

	@Test
	public void jadNpcIdsCoverFightCavesAndInferno()
	{
		assertTrue(BossAttackMappings.isJadNpc(NpcID.TZHAAR_FIGHTCAVE_SWARM_BOSS));
		assertTrue(BossAttackMappings.isJadNpc(NpcID.CLANCUP_TZHAAR_FIGHTCAVE_SWARM_BOSS));
		assertTrue(BossAttackMappings.isJadNpc(NpcID.INFERNO_JAD));
		assertTrue(BossAttackMappings.isJadNpc(NpcID.INFERNO_JAD_FINALWAVE));
		assertTrue(BossAttackMappings.isJadNpc(NpcID.JAD_CHALLENGE_JAD));
		assertTrue(BossAttackMappings.isJadNpc(NpcID.DEADMAN_BREACH_JAD));
		assertFalse(BossAttackMappings.isJadNpc(NpcID.INFERNO_JAD_HEALER));
		assertFalse(BossAttackMappings.isJadNpc(1));
		assertTrue(BossAttackMappings.jadNpcIds().size() >= 6);
	}

	@Test
	public void jadProjectilesDoNotRequirePlayerTarget()
	{
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(SpotanimID.TZHAAR_FIRE_SPIT_TRAVEL));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(SpotanimID.TZHAAR_FIRE_SPIT_FOLLOW_TRAVEL));
		assertTrue(BossAttackMappings.isJadProjectile(448));
		assertTrue(BossAttackMappings.isJadProjectile(449));
		assertFalse(BossAttackMappings.isJadProjectile(1606)); // Sotetseg still needs local target
	}

	@Test
	public void fightCavesRangeGraphicsMapsToMissiles()
	{
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForGraphics(SpotanimID.TZHAAR_ROCK_SMASH));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForGraphics(451));
		assertNull(BossAttackMappings.styleForGraphics(-1));
	}

	@Test
	public void confirmedProjectiles()
	{
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(1606)); // Sotetseg
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(1607));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(1044)); // Zulrah
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(1046));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(1479)); // Vorkath
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(1477));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(1662)); // Hydra OpenOSRS
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(1663));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(1304)); // Gorillas
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(1302));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(2224)); // Wardens
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForProjectile(2241));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForProjectile(2204));
	}

	@Test
	public void demonicGorillaAnimationConstants()
	{
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(AnimationID.DEMONIC_GORILLA_MAGIC_ATTACK));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(AnimationID.DEMONIC_GORILLA_MELEE_ATTACK));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(AnimationID.DEMONIC_GORILLA_RANGED_ATTACK));
	}

	@Test
	public void madAngelMeleeAndMagicOnly()
	{
		// Confirmed gameval AnimationID / SpotanimID — Melee + Magic; no Ranged style exists.
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_MELEE));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_SMITE));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_SMITE_ENRAGED));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_SWEEP_RIGHT_01));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(
			net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_BOMB_THROW));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForProjectile(
			net.runelite.api.gameval.SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE));
		assertEquals(Integer.valueOf(BossAttackMappings.MAD_ANGEL_SMITE_DISPLAY_TICKS),
			Integer.valueOf(BossAttackMappings.displayTicksForAnimation(
				net.runelite.api.gameval.AnimationID.NPC_MAD_ANGEL_ATTACK_SMITE)));
	}

	@Test
	public void unknownIdsAreIgnored()
	{
		assertNull(BossAttackMappings.styleForAnimation(-1));
		assertNull(BossAttackMappings.styleForProjectile(-1));
		assertNotNull(BossAttackMappings.animationStyles());
		assertNotNull(BossAttackMappings.projectileStyles());
	}

	@Test
	public void cyclesToTicksRoundsUp()
	{
		assertEquals(1, Plugin1Plugin.cyclesToTicks(0));
		assertEquals(1, Plugin1Plugin.cyclesToTicks(1));
		assertEquals(1, Plugin1Plugin.cyclesToTicks(30));
		assertEquals(2, Plugin1Plugin.cyclesToTicks(31));
		assertEquals(4, Plugin1Plugin.cyclesToTicks(100));
	}

	@Test
	public void jadSecondaryConfirmsMatchingAnimButRejectsStaleMismatch()
	{
		int animTick = 100;
		int grace = BossAttackMappings.JAD_ANIM_DISPLAY_TICKS + BossAttackMappings.JAD_SECONDARY_GRACE_TICKS;

		// Matching spit after magic anim — accept.
		assertTrue(Plugin1Plugin.shouldAcceptJadSecondary(
			PrayerStyle.MAGIC, PrayerStyle.MAGIC, animTick, PrayerStyle.MAGIC, 90, animTick + 2));

		// Spit-follow / late rock-smash mapped to Missiles while Magic was the last anim — reject
		// (this is the premature Magic → Range flicker after an attack ends).
		assertFalse(Plugin1Plugin.shouldAcceptJadSecondary(
			PrayerStyle.MAGIC, PrayerStyle.MAGIC, animTick, PrayerStyle.MISSILES, 60, animTick + 3));
		assertFalse(Plugin1Plugin.shouldAcceptJadSecondary(
			null, PrayerStyle.MAGIC, animTick, PrayerStyle.MISSILES, Integer.MAX_VALUE, animTick + grace));

		// Dying projectile after prune — reject even if styles would otherwise match.
		assertFalse(Plugin1Plugin.shouldAcceptJadSecondary(
			PrayerStyle.MAGIC, PrayerStyle.MAGIC, animTick, PrayerStyle.MAGIC, 0, animTick + 1));
		assertFalse(Plugin1Plugin.shouldAcceptJadSecondary(
			null, PrayerStyle.MISSILES, animTick, PrayerStyle.MISSILES, -10, animTick + 1));
	}

	@Test
	public void jadSecondaryAllowsFreshCueWhenAnimMissedAndOverlayBlank()
	{
		// Cold start: blank overlay, no recent conflicting anim, fresh travel — accept.
		assertTrue(Plugin1Plugin.shouldAcceptJadSecondary(
			null, null, 0, PrayerStyle.MISSILES, 120, 50));

		// Blank overlay after grace window of a different style — fresh projectile OK.
		int oldAnimTick = 10;
		int later = oldAnimTick + BossAttackMappings.JAD_ANIM_DISPLAY_TICKS
			+ BossAttackMappings.JAD_SECONDARY_GRACE_TICKS + 1;
		assertTrue(Plugin1Plugin.shouldAcceptJadSecondary(
			null, PrayerStyle.MAGIC, oldAnimTick, PrayerStyle.MISSILES, 90, later));

		// GFX confirm of recent range anim with blank/active matching style — accept.
		assertTrue(Plugin1Plugin.shouldAcceptJadSecondary(
			PrayerStyle.MISSILES, PrayerStyle.MISSILES, 200, PrayerStyle.MISSILES, Integer.MAX_VALUE, 201));
	}
}
