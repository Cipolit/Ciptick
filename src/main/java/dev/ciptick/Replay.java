package dev.ciptick;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickContainerAccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Replay {
	private record Change(int index, BlockState before, BlockState after, CompoundTag tagBefore, CompoundTag tagAfter) {
	}

	private record Frame(List<Change> changes, List<ScheduledTick<Block>> blockTicks, List<ScheduledTick<Fluid>> fluidTicks) {
	}

	private static final List<Frame> frames = new ArrayList<>();
	private static ResourceKey<Level> dimension;
	private static BoundingBox box;
	private static BlockState[] states;
	private static CompoundTag[] tags;
	private static int cursor;
	private static long time;
	private static boolean playing;
	private static int wait;

	private Replay() {
	}

	static void clear() {
		box = null;
		states = null;
		tags = null;
		playing = false;
		frames.clear();
	}

	static void toggleRecord(ServerPlayer player, int radius) {
		if (box != null) {
			clear();
			message(player, Component.translatable("message.ciptick.replay.stop"));
			return;
		}
		ServerLevel level = player.level();
		BlockPos center = player.blockPosition();
		dimension = level.dimension();
		box = new BoundingBox(
				center.getX() - radius, Math.max(level.getMinY(), center.getY() - radius), center.getZ() - radius,
				center.getX() + radius, Math.min(level.getMaxY(), center.getY() + radius), center.getZ() + radius);
		int size = box.getXSpan() * box.getYSpan() * box.getZSpan();
		states = new BlockState[size];
		tags = new CompoundTag[size];
		diff(level);
		frames.add(frame(level, List.of()));
		cursor = 0;
		time = level.getGameTime();
		message(player, Component.translatable("message.ciptick.replay.start", radius));
	}

	static void tick(MinecraftServer server) {
		if (box == null) return;
		ServerLevel level = server.getLevel(dimension);
		if (level == null) return;
		if (playing) {
			if (!server.tickRateManager().isFrozen() || cursor >= frames.size() - 1) {
				playing = false;
			} else if (--wait <= 0) {
				move(level, 1);
				wait = Config.INSTANCE.replayDelay;
				announce(server);
			}
			return;
		}
		if (level.getGameTime() == time) return;
		time = level.getGameTime();
		if (cursor < frames.size() - 1) frames.subList(cursor + 1, frames.size()).clear();
		frames.add(frame(level, diff(level)));
		while (frames.size() > Config.INSTANCE.replayTicks + 1) frames.removeFirst();
		cursor = frames.size() - 1;
	}

	static void back(ServerPlayer player) {
		ServerLevel level = ready(player);
		if (level == null) return;
		playing = false;
		if (cursor > 0) move(level, -1);
		announce(level.getServer());
	}

	static void play(ServerPlayer player) {
		ServerLevel level = ready(player);
		if (level == null) return;
		playing = !playing;
		if (playing) {
			while (cursor >= frames.size() - 1 && cursor > 0) move(level, -1);
			wait = Config.INSTANCE.replayDelay;
		}
		announce(level.getServer());
	}

	static boolean forward(MinecraftServer server) {
		if (box == null || cursor >= frames.size() - 1) return false;
		ServerLevel level = server.getLevel(dimension);
		if (level == null) return false;
		playing = false;
		move(level, 1);
		announce(server);
		return true;
	}

	private static ServerLevel ready(ServerPlayer player) {
		ServerLevel level = player.level();
		if (box == null || !level.dimension().equals(dimension)) {
			message(player, Component.translatable("message.ciptick.replay.none"));
			return null;
		}
		level.getServer().tickRateManager().setFrozen(true);
		if (cursor == frames.size() - 1) {
			List<Change> edits = diff(level);
			if (!edits.isEmpty()) {
				frames.add(frame(level, edits));
				cursor++;
			}
		}
		return level;
	}

	private static void announce(MinecraftServer server) {
		Component text = Component.translatable("message.ciptick.replay.position", cursor, frames.size() - 1);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) message(player, text);
	}

	private static void message(ServerPlayer player, Component text) {
		player.sendOverlayMessage(text);
	}

	private static BlockPos pos(int index) {
		int x = box.getXSpan();
		int z = box.getZSpan();
		return new BlockPos(box.minX() + index % x, box.minY() + index / (x * z), box.minZ() + index / x % z);
	}

	private static List<Change> diff(ServerLevel level) {
		List<Change> changes = new ArrayList<>();
		for (int i = 0; i < states.length; i++) {
			BlockPos pos = pos(i);
			if (!level.isLoaded(pos)) continue;
			BlockState state = level.getBlockState(pos);
			BlockEntity entity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
			CompoundTag tag = entity == null ? null : entity.saveWithFullMetadata(level.registryAccess());
			if (state == states[i] && Objects.equals(tag, tags[i])) continue;
			if (states[i] != null) changes.add(new Change(i, states[i], state, tags[i], tag));
			states[i] = state;
			tags[i] = tag;
		}
		return changes;
	}

	private static Frame frame(ServerLevel level, List<Change> changes) {
		List<ScheduledTick<Block>> blockTicks = new ArrayList<>();
		List<ScheduledTick<Fluid>> fluidTicks = new ArrayList<>();
		long now = level.getGameTime();
		for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
			for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
				if (!level.isLoaded(new BlockPos(x << 4, box.minY(), z << 4))) continue;
				LevelChunk chunk = level.getChunk(x, z);
				collect(chunk.getBlockTicks(), now, blockTicks);
				collect(chunk.getFluidTicks(), now, fluidTicks);
			}
		}
		return new Frame(changes, blockTicks, fluidTicks);
	}

	private static <T> void collect(TickContainerAccess<T> container, long now, List<ScheduledTick<T>> out) {
		if (!(container instanceof LevelChunkTicks<T> ticks)) return;
		ticks.getAll().filter(tick -> box.isInside(tick.pos())).forEach(tick -> out.add(
				new ScheduledTick<>(tick.type(), tick.pos(), tick.triggerTick() - now, tick.priority(), tick.subTickOrder())));
	}

	private static void move(ServerLevel level, int direction) {
		boolean forward = direction > 0;
		List<Change> changes = frames.get(forward ? cursor + 1 : cursor).changes();
		cursor += direction;
		level.clearBlockEvents(box);
		int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ALL_SIDEEFFECTS;
		for (Change change : changes) {
			BlockPos pos = pos(change.index());
			if (!level.isLoaded(pos)) continue;
			BlockState state = forward ? change.after() : change.before();
			CompoundTag tag = forward ? change.tagAfter() : change.tagBefore();
			if (level.getBlockEntity(pos) != null) level.removeBlockEntity(pos);
			if (level.getBlockState(pos) != state) level.setBlock(pos, state, flags);
			if (tag != null) {
				BlockEntity entity = BlockEntity.loadStatic(pos, state, tag, level.registryAccess());
				if (entity != null) {
					level.setBlockEntity(entity);
					entity.setChanged();
					level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
				}
			}
			states[change.index()] = state;
			tags[change.index()] = tag;
		}
		Frame frame = frames.get(cursor);
		level.getBlockTicks().clearArea(box);
		level.getFluidTicks().clearArea(box);
		schedule(level.getBlockTicks(), frame.blockTicks(), level.getGameTime());
		schedule(level.getFluidTicks(), frame.fluidTicks(), level.getGameTime());
	}

	private static <T> void schedule(LevelTicks<T> ticks, List<ScheduledTick<T>> saved, long now) {
		for (ScheduledTick<T> tick : saved) {
			ticks.schedule(new ScheduledTick<>(tick.type(), tick.pos(), now + tick.triggerTick(), tick.priority(), tick.subTickOrder()));
		}
	}
}
