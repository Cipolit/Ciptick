package dev.ciptick;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import org.lwjgl.sdl.SDLScancode;

public class Ciptick implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ciptick", "main"));

	@Override
	public void onInitializeClient() {
		KeyMapping faster = key("faster", InputConstants.KEY_PAGEUP);
		KeyMapping slower = key("slower", InputConstants.KEY_PAGEDOWN);
		KeyMapping twice = key("double", InputConstants.KEY_K);
		KeyMapping half = key("halve", InputConstants.KEY_J);
		KeyMapping reset = key("reset", InputConstants.KEY_R);
		KeyMapping toggle = key("toggle", SDLScancode.SDL_SCANCODE_HOME);
		KeyMapping config = key("config", InputConstants.KEY_U);

		KeyMapping noclip = key("noclip", InputConstants.KEY_N);
		KeyMapping reach = key("reach", InputConstants.KEY_V);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			Cheats.tick(mc);
			if (mc.level == null) return;
			while (noclip.consumeClick()) Cheats.toggleNoclip(mc);
			while (reach.consumeClick()) Cheats.toggleReach(mc);
			float now = mc.level.tickRateManager().tickrate();
			while (faster.consumeClick()) setRate(mc, now + Config.INSTANCE.step);
			while (slower.consumeClick()) setRate(mc, now - Config.INSTANCE.step);
			while (twice.consumeClick()) setRate(mc, now * 2);
			while (half.consumeClick()) setRate(mc, now / 2);
			while (reset.consumeClick()) setRate(mc, 20);
			while (toggle.consumeClick()) setRate(mc, now == 20 ? Config.INSTANCE.toggleRate : 20);
			while (config.consumeClick()) mc.gui.setScreen(ConfigScreen.create(null));
		});
	}

	/** How many ticks the server runs for each client tick; 1 when they are in step. */
	public static float serverPerClientTick(Level level) {
		if (!level.tickRateManager().runsNormally()) return 1f;
		float rate = level.tickRateManager().tickrate();
		// the client stays at 20 TPS with normalPlayer, or above 20 without syncClient
		boolean clientAt20 = Config.INSTANCE.normalPlayer || (!Config.INSTANCE.syncClient && rate > 20);
		return clientAt20 ? rate / 20f : 1f;
	}

	private static KeyMapping key(String name, int code) {
		return KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.ciptick." + name, InputConstants.Type.KEYBOARD, code, CATEGORY));
	}

	private static void setRate(Minecraft mc, float wanted) {
		int rate = Math.clamp(Math.round(wanted), 1, 200);
		MinecraftServer server = mc.getSingleplayerServer();
		if (server != null) {
			server.execute(() -> server.tickRateManager().setTickRate(rate));
		} else {
			// multiplayer: needs operator permission, the server decides
			mc.player.connection.sendCommand("tick rate " + rate);
		}
		if (Config.INSTANCE.showMessage) {
			mc.player.sendOverlayMessage(Component.translatable("message.ciptick.rate", rate));
		}
	}
}
