package dev.ciptick;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.lwjgl.sdl.SDLScancode;

import java.util.UUID;
import java.util.function.Consumer;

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

		KeyMapping freeze = key("freeze", InputConstants.KEY_H);
		KeyMapping step = key("tickStep", InputConstants.KEY_B);

		KeyMapping sprint = key("sprint", InputConstants.KEY_O);
		KeyMapping save = key("replayRecord", InputConstants.KEY_Y);
		KeyMapping restore = key("replayBack", InputConstants.KEY_I);
		KeyMapping play = key("replayPlay", InputConstants.KEY_G);

		KeyMapping noclip = key("noclip", InputConstants.KEY_N);
		KeyMapping reach = key("reach", InputConstants.KEY_V);

		Hud.register();

		ServerTickEvents.END_SERVER_TICK.register(Replay::tick);

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			Cheats.tick(mc);
			if (mc.level == null) {
				Replay.clear();
				return;
			}
			while (noclip.consumeClick()) Cheats.toggleNoclip(mc);
			while (reach.consumeClick()) Cheats.toggleReach(mc);
			float now = mc.level.tickRateManager().tickrate();
			while (faster.consumeClick()) setRate(mc, now + Config.INSTANCE.step);
			while (slower.consumeClick()) setRate(mc, now - Config.INSTANCE.step);
			while (twice.consumeClick()) setRate(mc, now * 2);
			while (half.consumeClick()) setRate(mc, now / 2);
			while (reset.consumeClick()) setRate(mc, 20);
			while (toggle.consumeClick()) setRate(mc, now == 20 ? Config.INSTANCE.toggleRate : 20);
			while (freeze.consumeClick()) toggleFreeze(mc);
			while (step.consumeClick()) stepTick(mc);
			while (sprint.consumeClick()) toggleSprint(mc);
			while (save.consumeClick()) replay(mc, player -> Replay.toggleRecord(player, Config.INSTANCE.replayRadius));
			while (restore.consumeClick()) replay(mc, Replay::back);
			while (play.consumeClick()) replay(mc, Replay::play);
			while (config.consumeClick()) mc.gui.setScreen(ConfigScreen.create(null));
		});
	}

	public static float serverPerClientTick(Level level) {
		if (!level.tickRateManager().runsNormally()) return 1f;
		float rate = level.tickRateManager().tickrate();
		boolean clientAt20 = Config.INSTANCE.normalPlayer || (!Config.INSTANCE.syncClient && rate > 20);
		return clientAt20 ? rate / 20f : 1f;
	}

	private static void toggleFreeze(Minecraft mc) {
		boolean frozen = !mc.level.tickRateManager().isFrozen();
		MinecraftServer server = mc.getSingleplayerServer();
		if (server != null) {
			server.execute(() -> server.tickRateManager().setFrozen(frozen));
		} else {
			mc.player.connection.sendCommand(frozen ? "tick freeze" : "tick unfreeze");
		}
		message(mc, Component.translatable("message.ciptick.freeze." + (frozen ? "on" : "off")));
	}

	private static void stepTick(Minecraft mc) {
		if (!mc.level.tickRateManager().isFrozen()) {
			message(mc, Component.translatable("message.ciptick.step.unfrozen"));
			return;
		}
		MinecraftServer server = mc.getSingleplayerServer();
		if (server != null) {
			server.execute(() -> {
				if (!Replay.forward(server)) server.tickRateManager().stepGameIfPaused(1);
			});
		} else {
			mc.player.connection.sendCommand("tick step 1");
		}
		message(mc, Component.translatable("message.ciptick.step"));
	}

	private static void toggleSprint(Minecraft mc) {
		int length = Config.INSTANCE.sprintTicks;
		MinecraftServer server = mc.getSingleplayerServer();
		if (server == null) {
			mc.player.connection.sendCommand("tick sprint " + length);
			return;
		}
		server.execute(() -> {
			if (server.tickRateManager().isSprinting()) {
				server.tickRateManager().stopSprinting(server.createCommandSourceStack());
			} else {
				server.tickRateManager().requestGameToSprint(length);
			}
		});
		message(mc, Component.translatable("message.ciptick.sprint"));
	}

	private static void replay(Minecraft mc, Consumer<ServerPlayer> action) {
		MinecraftServer server = mc.getSingleplayerServer();
		if (server == null) {
			mc.player.sendOverlayMessage(Component.translatable("message.ciptick.singleplayer"));
			return;
		}
		UUID id = mc.player.getUUID();
		server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player != null) action.accept(player);
		});
	}

	private static void message(Minecraft mc, Component text) {
		if (Config.INSTANCE.showMessage) {
			mc.player.sendOverlayMessage(text);
		}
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
			mc.player.connection.sendCommand("tick rate " + rate);
		}
		message(mc, Component.translatable("message.ciptick.rate", rate));
	}
}
