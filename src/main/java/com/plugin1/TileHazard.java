package com.plugin1;

import java.util.Objects;
import javax.annotation.Nullable;
import lombok.Getter;
import net.runelite.api.coords.WorldPoint;

/**
 * One ground highlight: a centre world tile with AoE diameter and expiry.
 */
@Getter
final class TileHazard
{
	private final WorldPoint worldPoint;
	/** AoE diameter in tiles (1 = single tile, 3 = 3×3). */
	private final int aoeSize;
	private final TileHazardKind kind;
	/** Game tick when this hazard should clear; {@link Integer#MAX_VALUE} = until removed. */
	private final int expireTick;
	@Nullable
	private final String label;

	TileHazard(WorldPoint worldPoint, int aoeSize, TileHazardKind kind, int expireTick)
	{
		this(worldPoint, aoeSize, kind, expireTick, null);
	}

	TileHazard(WorldPoint worldPoint, int aoeSize, TileHazardKind kind, int expireTick, @Nullable String label)
	{
		this.worldPoint = worldPoint;
		this.aoeSize = Math.max(1, aoeSize);
		this.kind = kind;
		this.expireTick = expireTick;
		this.label = label;
	}

	boolean isExpired(int tick)
	{
		return tick >= expireTick;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
		{
			return true;
		}
		if (!(o instanceof TileHazard))
		{
			return false;
		}
		TileHazard that = (TileHazard) o;
		return aoeSize == that.aoeSize
			&& kind == that.kind
			&& Objects.equals(worldPoint, that.worldPoint);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(worldPoint, aoeSize, kind);
	}
}
