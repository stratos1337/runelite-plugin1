package com.plugin1;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.components.ImageComponent;

/**
 * Shows Protect from Melee / Magic / Missiles prayer icons in the top-left.
 * Until attack-style triggers exist, all three are drawn side by side.
 */
class Plugin1PrayerOverlay extends OverlayPanel
{
	private static final int[] PROTECTION_SPRITE_IDS = {
		SpriteID.Prayeron.PROTECT_FROM_MELEE,
		SpriteID.Prayeron.PROTECT_FROM_MAGIC,
		SpriteID.Prayeron.PROTECT_FROM_MISSILES,
	};

	private final SpriteManager spriteManager;

	@Inject
	Plugin1PrayerOverlay(Plugin1Plugin plugin, SpriteManager spriteManager)
	{
		super(plugin);
		this.spriteManager = spriteManager;
		setPosition(OverlayPosition.TOP_LEFT);
		panelComponent.setOrientation(ComponentOrientation.HORIZONTAL);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		for (int spriteId : PROTECTION_SPRITE_IDS)
		{
			BufferedImage image = spriteManager.getSprite(spriteId, 0);
			if (image != null)
			{
				panelComponent.getChildren().add(new ImageComponent(image));
			}
		}

		return super.render(graphics);
	}
}
