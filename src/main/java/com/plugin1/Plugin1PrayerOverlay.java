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
 * Draws the single relevant Protect from Melee / Magic / Missiles icon when
 * {@link Plugin1Plugin} has an active boss-attack style (or preview is on).
 * <p>
 * Movable + snappable: hold Alt and drag; {@link net.runelite.client.ui.overlay.OverlayManager}
 * persists preferred location/position via ConfigManager. Right-click → Reset restores the
 * configured snap corner.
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
		// Explicit: TOP_LEFT already enables these via setPosition; keep them on if position changes.
		setMovable(true);
		setSnappable(true);
		setResettable(true);
	}

	/**
	 * Stable OverlayManager persistence key (runelite config group).
	 */
	@Override
	public String getName()
	{
		return "Plugin1PrayerOverlay";
	}

	void applyPlacement(PrayerOverlayPlacement placement)
	{
		if (placement == null)
		{
			placement = PrayerOverlayPlacement.TOP_LEFT;
		}
		setPosition(placement.toOverlayPosition());
		setMovable(true);
		setSnappable(true);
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
			if (!config.prayerOverlayPreview())
			{
				return null;
			}
			// Preview handle for Alt-drag between attacks.
			style = PrayerStyle.MAGIC;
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
