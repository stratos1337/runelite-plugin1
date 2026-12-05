package com.plugin1;

import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TileHazardMappingsTest
{
	@Test
	public void vorkathProjectiles()
	{
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.VORKATH_ACID_TRAVEL));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.VORKATH_AREA_SMALL_TRAVEL));
		assertEquals(Integer.valueOf(3), TileHazardMappings.aoeSizeForProjectile(SpotanimID.VORKATH_AREA_TRAVEL));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.VORKATH_SPAWN_TRAVEL));
		assertTrue(TileHazardMappings.lingerTicksForProjectile(SpotanimID.VORKATH_ACID_TRAVEL)
			>= TileHazardMappings.DEFAULT_LINGER_TICKS);
	}

	@Test
	public void hydraCerberusOlmProjectiles()
	{
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.HYDRABOSS_POOLS_PROJ));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.HYDRABOSS_LIGHTNING_TRAVEL));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.CERBERUS_SPECIAL_ATTACK_FLAME));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.OLM_ACID_SPIT));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(SpotanimID.OLM_FIREWALL_TRAVEL));
		assertEquals(Integer.valueOf(3), TileHazardMappings.aoeSizeForProjectile(SpotanimID.OLM_CRYSTALROCK_FALLING));
	}

	@Test
	public void gorillaAndMadAngelProjectiles()
	{
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForProjectile(856));
		assertEquals(Integer.valueOf(1),
			TileHazardMappings.aoeSizeForProjectile(SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE));
		assertNull(TileHazardMappings.aoeSizeForProjectile(999999));
	}

	@Test
	public void objectHazards()
	{
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForDangerObject(TileHazardMappings.OBJ_VORKATH_ACID));
		assertEquals(Integer.valueOf(3), TileHazardMappings.aoeSizeForDangerObject(ObjectID.SNAKEBOSS_POISONCLOUD));
		assertEquals(Integer.valueOf(3), TileHazardMappings.aoeSizeForDangerObject(TileHazardMappings.OBJ_NIGHTMARE_SPORES));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForSafeObject(TileHazardMappings.OBJ_NIGHTMARE_SEGMENT_SAFE));
		assertEquals(Integer.valueOf(1), TileHazardMappings.aoeSizeForSafeObject(TileHazardMappings.OBJ_NIGHTMARE_SEGMENT_SAFE_READY));
	}

	@Test
	public void npcTrueTiles()
	{
		assertTrue(TileHazardMappings.isDangerNpc(NpcID.CRYSTAL_HUNLLEF_CRYSTALS));
		assertTrue(TileHazardMappings.isDangerNpc(NpcID.CRYSTAL_HUNLLEF_CRYSTALS_HM));
		assertTrue(TileHazardMappings.isDangerNpc(NpcID.TOA_ZEBAK_WAVE));
		assertTrue(TileHazardMappings.isDangerNpc(NpcID.TOA_BABA_BOULDER_WEAK));
		assertTrue(TileHazardMappings.isDangerNpc(NpcID.NIGHTMARE_HUSK_MAGIC));
		assertFalse(TileHazardMappings.isDangerNpc(NpcID.VORKATH));
	}

	@Test
	public void graphicsAndAnims()
	{
		assertTrue(TileHazardMappings.isDangerGraphics(SpotanimID.HYDRABOSS_POOLS_LANDED_0));
		assertTrue(TileHazardMappings.isDangerGraphics(SpotanimID.TOA_BABA_ROCK_FALL));
		assertTrue(TileHazardMappings.isMechanicActiveAnimation(AnimationID.DS2_VORKATH_ACID));
		assertTrue(TileHazardMappings.isMechanicActiveAnimation(AnimationID.HYDRA_STAGE_1_ATTACK_SPECIAL));
		assertTrue(TileHazardMappings.isMechanicActiveAnimation(AnimationID.HUNLLEF_ATTACK_SPECIAL));
		assertNotNull(TileHazardMappings.projectileAoeView());
		assertFalse(TileHazardMappings.dangerNpcView().isEmpty());
		assertFalse(TileHazardMappings.dangerGraphicsView().isEmpty());
	}

	@Test
	public void cyclesToTicksMatchesPrayerMath()
	{
		assertEquals(1, Plugin1Plugin.cyclesToTicks(0));
		assertEquals(1, Plugin1Plugin.cyclesToTicks(1));
		assertEquals(1, Plugin1Plugin.cyclesToTicks(30));
		assertEquals(2, Plugin1Plugin.cyclesToTicks(31));
		assertEquals(2, Plugin1Plugin.cyclesToTicks(60));
		assertEquals(3, Plugin1Plugin.cyclesToTicks(61));
	}
}
