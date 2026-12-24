package dev.ciptick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class Cheats {
	public static volatile UUID noclip;
	public static volatile Player body;
	private static boolean reach;

	private static final AttributeModifier REACH = new AttributeModifier(
			Identifier.fromNamespaceAndPath("ciptick", "reach"), 64, AttributeModifier.Operation.ADD_VALUE);

	public static boolean isNoclipping(Player player) {
		return player != null && player.getUUID().equals(noclip) && player.getAbilities().flying;
	}

	static void toggleNoclip(Minecraft mc) {
		if (!singleplayer(mc)) return;
		noclip = noclip == null ? mc.player.getUUID() : null;
		message(mc, "noclip", noclip != null);
	}

	static void toggleReach(Minecraft mc) {
		if (!singleplayer(mc)) return;
		reach = !reach;
		message(mc, "reach", reach);
	}

	static void tick(Minecraft mc) {
		IntegratedServer server = mc.getSingleplayerServer();
		if (mc.level == null || server == null) {
			noclip = null;
			reach = false;
			return;
		}
		UUID id = mc.player.getUUID();
		boolean on = reach;
		server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null) return;
			apply(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), on);
			apply(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), on);
		});
	}

	private static void apply(AttributeInstance attribute, boolean on) {
		if (on) attribute.addOrUpdateTransientModifier(REACH);
		else attribute.removeModifier(REACH.id());
	}

	private static boolean singleplayer(Minecraft mc) {
		if (mc.getSingleplayerServer() != null) return true;
		mc.player.sendOverlayMessage(Component.translatable("message.ciptick.singleplayer"));
		return false;
	}

	private static void message(Minecraft mc, String name, boolean on) {
		mc.player.sendOverlayMessage(Component.translatable("message.ciptick." + name + (on ? ".on" : ".off")));
	}
}
