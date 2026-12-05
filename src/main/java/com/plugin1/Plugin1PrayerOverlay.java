package com.plugin1;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ImageComponent;

/**
 * Draws the single relevant Protect from Melee / Magic / Missiles icon in the
 * top-left when {@link Plugin1Plugin} has an active boss-attack style.
 */
class Plugin1PrayerOverlay extends OverlayPanel
{
	private final Plugin1Plugin plugin;
	private final SpriteManager spriteManager;

	@Inject
	Plugin1PrayerOverlay(Plugin1Plugin plugin, SpriteManager spriteManager)
	{
		super(plugin);
		this.plugin = plugin;
		this.spriteManager = spriteManager;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		PrayerStyle style = plugin.getActivePrayerStyle();
		if (style == null)
		{
			return null;
		}

		BufferedImage image = spriteManager.getSprite(style.getSpriteId(), 0);
		if (image == null)
		{
			return null;
		}

		panelComponent.getChildren().add(new ImageComponent(image));
		return super.render(graphics);
	}
}
