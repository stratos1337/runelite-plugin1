package com.plugin1;

import net.runelite.api.AnimationID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class BossAttackMappingsTest
{
	@Test
	public void jadAnimationsMapToStyles()
	{
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(2652));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(2655));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(AnimationID.TZTOK_JAD_MAGIC_ATTACK));
		assertEquals(Integer.valueOf(BossAttackMappings.JAD_ANIM_DISPLAY_TICKS),
			Integer.valueOf(BossAttackMappings.displayTicksForAnimation(2652)));
	}

	@Test
	public void infernoAndNightmareAnimations()
	{
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(7590));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(7592));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(7593));
		assertEquals(PrayerStyle.MELEE, BossAttackMappings.styleForAnimation(8594));
		assertEquals(PrayerStyle.MAGIC, BossAttackMappings.styleForAnimation(8595));
		assertEquals(PrayerStyle.MISSILES, BossAttackMappings.styleForAnimation(8596));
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
}
