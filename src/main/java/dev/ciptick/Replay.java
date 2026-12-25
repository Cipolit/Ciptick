package dev.ciptick;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Replay {
	private record Snapshot(ResourceKey<Level> dimension, BoundingBox box, Map<BlockPos, BlockState> blocks,
							Map<BlockPos, CompoundTag> entities, List<ScheduledTick<Block>> blockTicks,
							List<ScheduledTick<Fluid>> fluidTicks) {
	}

	private static Snapshot snapshot;

	private Replay() {
	}

	static void clear() {
		snapshot = null;
	}

	static void save(ServerPlayer player, int radius) {
		ServerLevel level = player.level();
		BlockPos center = player.blockPosition();
		BoundingBox box = new BoundingBox(
				center.getX() - radius, Math.max(level.getMinY(), center.getY() - radius), center.getZ() - radius,
				center.getX() + radius, Math.min(level.getMaxY(), center.getY() + radius), center.getZ() + radius);
		Map<BlockPos, BlockState> blocks = new HashMap<>();
		Map<BlockPos, CompoundTag> entities = new HashMap<>();
		for (BlockPos cursor : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (!level.isLoaded(cursor)) continue;
			BlockPos pos = cursor.immutable();
			blocks.put(pos, level.getBlockState(pos));
			BlockEntity entity = level.getBlockEntity(pos);
			if (entity != null) entities.put(pos, entity.saveWithFullMetadata(level.registryAccess()));
		}
		List<ScheduledTick<Block>> blockTicks = new ArrayList<>();
		List<ScheduledTick<Fluid>> fluidTicks = new ArrayList<>();
		long now = level.getGameTime();
		for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
			for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
				if (!level.isLoaded(new BlockPos(x << 4, box.minY(), z << 4))) continue;
				LevelChunk chunk = level.getChunk(x, z);
				collect(chunk.getBlockTicks(), box, now, blockTicks);
				collect(chunk.getFluidTicks(), box, now, fluidTicks);
			}
		}
		snapshot = new Snapshot(level.dimension(), box, blocks, entities, blockTicks, fluidTicks);
		player.sendOverlayMessage(Component.translatable("message.ciptick.checkpoint.saved", radius));
	}

	private static <T> void collect(TickContainerAccess<T> container, BoundingBox box, long now, List<ScheduledTick<T>> out) {
		if (!(container instanceof LevelChunkTicks<T> ticks)) return;
		ticks.getAll().filter(tick -> box.isInside(tick.pos())).forEach(tick -> out.add(
				new ScheduledTick<>(tick.type(), tick.pos(), tick.triggerTick() - now, tick.priority(), tick.subTickOrder())));
	}

	static void restore(ServerPlayer player) {
		ServerLevel level = player.level();
		Snapshot saved = snapshot;
		if (saved == null || !saved.dimension().equals(level.dimension())) {
			player.sendOverlayMessage(Component.translatable("message.ciptick.checkpoint.none"));
			return;
		}
		level.getBlockTicks().clearArea(saved.box());
		level.getFluidTicks().clearArea(saved.box());
		level.clearBlockEvents(saved.box());
		int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ALL_SIDEEFFECTS;
		saved.blocks().forEach((pos, state) -> {
			if (!level.isLoaded(pos)) return;
			if (level.getBlockEntity(pos) != null) level.removeBlockEntity(pos);
			if (level.getBlockState(pos) != state) level.setBlock(pos, state, flags);
		});
		saved.entities().forEach((pos, tag) -> {
			if (!level.isLoaded(pos)) return;
			BlockState state = level.getBlockState(pos);
			BlockEntity entity = BlockEntity.loadStatic(pos, state, tag, level.registryAccess());
			if (entity == null) return;
			level.setBlockEntity(entity);
			entity.setChanged();
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		});
		schedule(level.getBlockTicks(), saved.blockTicks(), level.getGameTime());
		schedule(level.getFluidTicks(), saved.fluidTicks(), level.getGameTime());
		player.sendOverlayMessage(Component.translatable("message.ciptick.checkpoint.restored"));
	}

	private static <T> void schedule(LevelTicks<T> ticks, List<ScheduledTick<T>> saved, long now) {
		for (ScheduledTick<T> tick : saved) {
			ticks.schedule(new ScheduledTick<>(tick.type(), tick.pos(), now + tick.triggerTick(), tick.priority(), tick.subTickOrder()));
		}
	}
}
