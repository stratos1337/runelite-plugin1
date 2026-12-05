package com.plugin1;

/**
 * Visual role of a tile highlight on the ground overlay.
 */
public enum TileHazardKind
{
	/** Dangerous / avoid tiles (acid, poison, bomb AoE, etc.). */
	DANGER,
	/** Safe stand tiles (Nightmare blossom quadrant, Muspah darkness spot). */
	SAFE,
	/** Player true-tile helper while a movement mechanic is active. */
	PLAYER_TRUE,
	/** Live NPC true-tile outline (tornadoes, waves, husks, rubble). */
	NPC_TRUE
}
