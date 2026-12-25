package dev.ciptick;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.TickRateManager;

public final class Hud {
	private Hud() {
	}

	public static void register() {
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ciptick", "tps"), new HudElement() {
			@Override
			public void extractRenderState(GuiGraphicsExtractor g) {
				draw(g);
			}
		});
	}

	private static void draw(GuiGraphicsExtractor g) {
		Config c = Config.INSTANCE;
		Minecraft mc = Minecraft.getInstance();
		if (!c.hud || mc.level == null) return;
		TickRateManager ticks = mc.level.tickRateManager();
		boolean frozen = ticks.isFrozen();
		String rate = String.valueOf(Math.round(ticks.tickrate()));
		Component text = frozen
				? Component.translatable("hud.ciptick.frozen", rate)
				: Component.translatable("hud.ciptick.tps", rate);
		int x = (g.guiWidth() - mc.font.width(text)) * c.hudX / 100;
		int y = (g.guiHeight() - mc.font.lineHeight) * c.hudY / 100;
		g.text(mc.font, text, x, y, 0xFF000000 | (frozen ? c.hudFrozenColor : c.hudColor), true);
	}
}
