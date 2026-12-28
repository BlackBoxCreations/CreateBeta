package com.simibubi.create.content.fluids;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity.InterfaceFluidHandler;
import com.simibubi.create.content.fluids.PipeConnection.Flow;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.infrastructure.fluids.FluidInventory;
import com.simibubi.create.infrastructure.fluids.FluidStack;
import com.simibubi.create.infrastructure.fluids.FluidUnits;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class FluidNetwork {

	private static final int CYCLES_PER_TICK = 16;

	Level world;
	BlockFace start;

	Supplier<@Nullable FluidInventory> sourceSupplier;
	@Nullable FluidInventory source;
	int transferSpeed;

	int pauseBeforePropagation;
	List<BlockFace> queued;
	Set<Pair<BlockFace, PipeConnection>> frontier;
	Set<BlockPos> visited;
	FluidStack fluid;
	List<Pair<BlockFace, FlowSource>> targets;
	Map<BlockPos, WeakReference<FluidTransportBehaviour>> cache;

	public FluidNetwork(Level world, BlockFace location, Supplier<@Nullable FluidInventory> sourceSupplier) {
		this.world = world;
		start = location;
		this.sourceSupplier = sourceSupplier;
		fluid = FluidStack.EMPTY;
		frontier = new HashSet<>();
		visited = new HashSet<>();
		targets = new ArrayList<>();
		cache = new HashMap<>();
		queued = new ArrayList<>();
		reset();
	}

	public void tick() {
		if (pauseBeforePropagation > 0) {
			pauseBeforePropagation--;
			return;
		}

		for (int cycle = 0; cycle < CYCLES_PER_TICK; cycle++) {
			boolean shouldContinue = false;
			for (Iterator<BlockFace> iterator = queued.iterator(); iterator.hasNext(); ) {
				BlockFace blockFace = iterator.next();
				if (!isPresent(blockFace)) {
					continue;
				}
				PipeConnection pipeConnection = get(blockFace);
				if (pipeConnection != null) {
					if (blockFace.equals(start)) {
						transferSpeed = (int) Math.max(1, pipeConnection.pressure.get(true) / 2.0f) * FluidUnits.MB;
					}
					frontier.add(Pair.of(blockFace, pipeConnection));
				}
				iterator.remove();
			}

			for (Iterator<Pair<BlockFace, PipeConnection>> iterator = frontier.iterator(); iterator.hasNext(); ) {
				Pair<BlockFace, PipeConnection> pair = iterator.next();
				BlockFace blockFace = pair.getFirst();
				PipeConnection pipeConnection = pair.getSecond();

				if (!pipeConnection.hasFlow()) {
					continue;
				}

				Flow flow = pipeConnection.flow.get();
				if (!fluid.isEmpty() && !FluidStack.areFluidsAndComponentsEqualIgnoreCapacity(flow.fluid, fluid)) {
					iterator.remove();
					continue;
				}
				if (!flow.inbound) {
					if (pipeConnection.comparePressure() >= 0) {
						iterator.remove();
					}
					continue;
				}
				if (!flow.complete) {
					continue;
				}

				if (fluid.isEmpty()) {
					fluid = flow.fluid;
				}

				boolean canRemove = true;
				for (Direction side : Iterate.directions) {
					if (side == blockFace.getFace()) {
						continue;
					}
					BlockFace adjacentLocation = new BlockFace(blockFace.getPos(), side);
					PipeConnection adjacent = get(adjacentLocation);
					if (adjacent == null) {
						continue;
					}
					if (!adjacent.hasFlow()) {
						if (adjacent.hasPressure() && adjacent.pressure.getSecond() > 0) {
							canRemove = false;
						}
						continue;
					}
					Flow outFlow = adjacent.flow.get();
					if (outFlow.inbound) {
						if (adjacent.comparePressure() > 0) {
							canRemove = false;
						}
						continue;
					}
					if (!outFlow.complete) {
						canRemove = false;
						continue;
					}

					if (adjacent.source.isEmpty() && !adjacent.determineSource(world, blockFace.getPos())) {
						canRemove = false;
						continue;
					}

					if (adjacent.source.isPresent() && adjacent.source.get().isEndpoint()) {
						targets.add(Pair.of(adjacentLocation, adjacent.source.get()));
						continue;
					}

					if (visited.add(adjacentLocation.getConnectedPos())) {
						queued.add(adjacentLocation.getOpposite());
						shouldContinue = true;
					}
				}
				if (canRemove) {
					iterator.remove();
				}
			}
			if (!shouldContinue) {
				break;
			}
		}

		if (source == null) {
			source = sourceSupplier.get();
		}
		if (source == null) {
			return;
		}

		keepPortableFluidInterfaceEngaged();

		if (targets.isEmpty()) {
			return;
		}
		for (Pair<BlockFace, @Nullable FlowSource> pair : targets) {
			if (pair.getSecond() != null && world.getGameTime() % 40 != 0) {
				continue;
			}
			PipeConnection pipeConnection = get(pair.getFirst());
			if (pipeConnection == null) {
				continue;
			}
			pipeConnection.source.ifPresent(fs -> {
				if (fs.isEndpoint()) {
					pair.setSecond(fs);
				}
			});
		}

		int amount = source.count(fluid, transferSpeed, start.getFace().getOpposite());
		if (amount == 0) {
			return;
		}
		int transferredAmount = amount;
		List<Pair<BlockFace, FlowSource>> availableOutputs = new ArrayList<>(targets);
		while (!availableOutputs.isEmpty() && amount > 0) {
			int dividedTransfer = amount / availableOutputs.size();
			int remainder = amount % availableOutputs.size();
			for (Iterator<Pair<BlockFace, FlowSource>> iterator = availableOutputs.iterator(); amount > 0 && iterator.hasNext(); ) {
				Pair<BlockFace, FlowSource> pair = iterator.next();
				int toTransfer = dividedTransfer;
				if (remainder > 0) {
					toTransfer++;
					remainder--;
				}
				FluidInventory targetHandlerProvider = pair.getSecond().provideHandler();
				if (targetHandlerProvider == null) {
					iterator.remove();
					continue;
				}
				int fill = targetHandlerProvider.insert(fluid, toTransfer, pair.getFirst().getFace().getOpposite());
				if (fill == toTransfer) {
					amount -= fill;
				} else {
					iterator.remove();
					if (fill != 0) {
						amount -= fill;
					}
				}
			}
		}
		if (transferredAmount != amount) {
			source.extract(fluid, transferredAmount - amount, start.getFace().getOpposite());
		}
	}

	private void keepPortableFluidInterfaceEngaged() {
		if (!(source instanceof InterfaceFluidHandler)) {
			return;
		}
		if (frontier.isEmpty()) {
			return;
		}
		source.markDirty();
	}

	public void reset() {
		frontier.clear();
		visited.clear();
		targets.clear();
		queued.clear();
		fluid = FluidStack.EMPTY;
		queued.add(start);
		pauseBeforePropagation = 2;
	}

	@Nullable
	private PipeConnection get(BlockFace location) {
		BlockPos pos = location.getPos();
		FluidTransportBehaviour fluidTransfer = getFluidTransfer(pos);
		if (fluidTransfer == null) {
			return null;
		}
		return fluidTransfer.getConnection(location.getFace());
	}

	private boolean isPresent(BlockFace location) {
		return world.isLoaded(location.getPos());
	}

	@Nullable
	private FluidTransportBehaviour getFluidTransfer(BlockPos pos) {
		WeakReference<FluidTransportBehaviour> weakReference = cache.get(pos);
		FluidTransportBehaviour behaviour = weakReference != null ? weakReference.get() : null;
		if (behaviour != null && behaviour.blockEntity.isRemoved()) {
			behaviour = null;
		}
		if (behaviour == null) {
			behaviour = BlockEntityBehaviour.get(world, pos, FluidTransportBehaviour.TYPE);
			if (behaviour != null) {
				cache.put(pos, new WeakReference<>(behaviour));
			}
		}
		return behaviour;
	}

}
