package com.plugin1;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.OverlayLayer;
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
	private final Plugin1Config config;
	private final SpriteManager spriteManager;

	private BufferedImage meleeSprite;
	private BufferedImage magicSprite;
	private BufferedImage missilesSprite;

	@Inject
	Plugin1PrayerOverlay(Plugin1Plugin plugin, Plugin1Config config, SpriteManager spriteManager)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		this.spriteManager = spriteManager;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	void preloadSprites()
	{
		spriteManager.getSpriteAsync(PrayerStyle.MELEE.getSpriteId(), 0, img -> meleeSprite = img);
		spriteManager.getSpriteAsync(PrayerStyle.MAGIC.getSpriteId(), 0, img -> magicSprite = img);
		spriteManager.getSpriteAsync(PrayerStyle.MISSILES.getSpriteId(), 0, img -> missilesSprite = img);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.prayerIndicators())
		{
			return null;
		}

		PrayerStyle style = plugin.getActivePrayerStyle();
		if (style == null)
		{
			return null;
		}

		BufferedImage image = spriteFor(style);
		if (image == null)
		{
			image = spriteManager.getSprite(style.getSpriteId(), 0);
			if (image == null)
			{
				return null;
			}
		}

		panelComponent.getChildren().add(new ImageComponent(image));
		return super.render(graphics);
	}

	private BufferedImage spriteFor(PrayerStyle style)
	{
		switch (style)
		{
			case MELEE:
				return meleeSprite;
			case MAGIC:
				return magicSprite;
			case MISSILES:
				return missilesSprite;
			default:
				return null;
		}
	}
}
