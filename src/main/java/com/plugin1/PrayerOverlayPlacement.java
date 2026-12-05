package com.plugin1;

import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Snap-corner presets for the prayer overlay. Excludes {@link OverlayPosition#DYNAMIC}
 * / {@link OverlayPosition#TOOLTIP} (not movable) and {@link OverlayPosition#DETACHED}
 * (free-drag without snap corners — use Alt-drag instead).
 */
public enum PrayerOverlayPlacement
{
	TOP_LEFT(OverlayPosition.TOP_LEFT, "Top left"),
	TOP_CENTER(OverlayPosition.TOP_CENTER, "Top center"),
	TOP_RIGHT(OverlayPosition.TOP_RIGHT, "Top right"),
	BOTTOM_LEFT(OverlayPosition.BOTTOM_LEFT, "Bottom left"),
	BOTTOM_RIGHT(OverlayPosition.BOTTOM_RIGHT, "Bottom right"),
	ABOVE_CHATBOX_RIGHT(OverlayPosition.ABOVE_CHATBOX_RIGHT, "Above chatbox (right)"),
	CANVAS_TOP_RIGHT(OverlayPosition.CANVAS_TOP_RIGHT, "Canvas top right");

	private final OverlayPosition position;
	private final String label;

	PrayerOverlayPlacement(OverlayPosition position, String label)
	{
		this.position = position;
		this.label = label;
	}

	OverlayPosition toOverlayPosition()
	{
		return position;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
