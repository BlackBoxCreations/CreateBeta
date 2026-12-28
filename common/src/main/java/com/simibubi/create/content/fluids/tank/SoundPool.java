package com.simibubi.create.content.fluids.tank;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;

public class SoundPool {
	private final int maxConcurrent;
	private final int mergeTicks;

	private final Sound sound;

	private final LongList queuedPositions = new LongArrayList();

	private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

	private int ticks;

	public SoundPool(int maxConcurrent, int mergeTicks, Sound sound) {
		this.maxConcurrent = maxConcurrent;
		this.sound = sound;
		this.mergeTicks = mergeTicks;
	}

	public void queueAt(BlockPos pos) {
		queueAt(pos.asLong());
	}

	public void queueAt(long pos) {
		queuedPositions.add(pos);
	}

	public void play(Level level) {
		if (queuedPositions.isEmpty()) {
			return;
		}

		ticks++;

		if (ticks < mergeTicks) {
			return;
		}

		ticks = 0;

		var numberOfPositions = queuedPositions.size();

		if (numberOfPositions <= maxConcurrent) {
			for (long pos : queuedPositions) {
				playAt(level, pos);
			}
		} else {
			while (!queuedPositions.isEmpty() && queuedPositions.size() > numberOfPositions - maxConcurrent) {
				rollNextPosition(level);
			}
		}

		queuedPositions.clear();
	}

	private void rollNextPosition(Level level) {
		int index = level.getRandom().nextInt(queuedPositions.size());
		long pos = queuedPositions.removeLong(index);
		playAt(level, pos);
	}

	private void playAt(Level level, long pos) {
		sound.playAt(level, this.pos.set(pos));
	}

	public interface Sound {
		void playAt(Level level, Vec3i pos);
	}
}
