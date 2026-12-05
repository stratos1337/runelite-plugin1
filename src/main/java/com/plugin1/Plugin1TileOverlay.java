package com.plugin1;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Collection;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Draws danger / safe / NPC / player true-tile highlights above the scene.
 */
class Plugin1TileOverlay extends Overlay
{
	private static final Color DANGER_BORDER = new Color(255, 40, 40, 255);
	private static final Color DANGER_FILL = new Color(255, 40, 40, 50);
	private static final Color SAFE_BORDER = new Color(40, 220, 80, 255);
	private static final Color SAFE_FILL = new Color(40, 220, 80, 45);
	private static final Color NPC_BORDER = new Color(40, 200, 255, 255);
	private static final Color NPC_FILL = new Color(40, 200, 255, 40);
	private static final Color PLAYER_BORDER = new Color(255, 220, 40, 255);
	private static final Color PLAYER_FILL = new Color(255, 220, 40, 40);

	private final Client client;
	private final Plugin1Plugin plugin;
	private final Plugin1Config config;

	@Inject
	Plugin1TileOverlay(Client client, Plugin1Plugin plugin, Plugin1Config config)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(PRIORITY_MED);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.tileIndicators())
		{
			return null;
		}

		Collection<TileHazard> hazards = plugin.getTileHazards();
		if (hazards.isEmpty())
		{
			return null;
		}

		final BasicStroke stroke = new BasicStroke(2);
		for (TileHazard hazard : hazards)
		{
			renderHazard(graphics, hazard, stroke);
		}
		return null;
	}

	private void renderHazard(Graphics2D graphics, TileHazard hazard, BasicStroke stroke)
	{
		Color border;
		Color fill;
		switch (hazard.getKind())
		{
			case SAFE:
				border = SAFE_BORDER;
				fill = SAFE_FILL;
				break;
			case NPC_TRUE:
				border = NPC_BORDER;
				fill = NPC_FILL;
				break;
			case PLAYER_TRUE:
				border = PLAYER_BORDER;
				fill = PLAYER_FILL;
				break;
			case DANGER:
			default:
				border = DANGER_BORDER;
				fill = DANGER_FILL;
				break;
		}

		WorldPoint centre = hazard.getWorldPoint();
		int radius = (hazard.getAoeSize() - 1) / 2;
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dy = -radius; dy <= radius; dy++)
			{
				WorldPoint wp = new WorldPoint(centre.getX() + dx, centre.getY() + dy, centre.getPlane());
				LocalPoint lp = LocalPoint.fromWorld(client, wp);
				if (lp == null)
				{
					continue;
				}
				Polygon poly = Perspective.getCanvasTilePoly(client, lp);
				if (poly == null)
				{
					continue;
				}
				OverlayUtil.renderPolygon(graphics, poly, border, fill, stroke);
			}
		}
	}
}
