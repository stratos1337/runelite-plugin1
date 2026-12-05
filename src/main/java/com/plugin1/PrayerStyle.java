package com.plugin1;

import net.runelite.api.gameval.SpriteID;

/**
 * Overhead protection style shown by the prayer overlay.
 */
enum PrayerStyle
{
	MELEE(SpriteID.Prayeron.PROTECT_FROM_MELEE),
	MAGIC(SpriteID.Prayeron.PROTECT_FROM_MAGIC),
	MISSILES(SpriteID.Prayeron.PROTECT_FROM_MISSILES);

	private final int spriteId;

	PrayerStyle(int spriteId)
	{
		this.spriteId = spriteId;
	}

	int getSpriteId()
	{
		return spriteId;
	}
}
