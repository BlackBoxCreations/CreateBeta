package com.simibubi.create.content.equipment.clipboard;

import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllClientHandle;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ClipboardBlockEntity extends SmartBlockEntity {
	private @Nullable UUID lastEdit;

	public ClipboardBlockEntity(BlockPos pos, BlockState state) {
		super(AllBlockEntityTypes.CLIPBOARD.get(), pos, state);
	}

	@Override
	public void initialize() {
		super.initialize();
		updateWrittenState();
	}

	public void onEditedBy(Player player) {
		lastEdit = player.getUUID();
		notifyUpdate();
		updateWrittenState();
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (level.isClientSide()) {
			AllClientHandle.INSTANCE.advertiseToAddressHelper(this);
		}
	}

	public void updateWrittenState() {
		BlockState blockState = getBlockState();
		if (!AllBlocks.CLIPBOARD.has(blockState)) {
			return;
		}
		if (level.isClientSide()) {
			return;
		}
		boolean isWritten = blockState.getValue(ClipboardBlock.WRITTEN);
		boolean shouldBeWritten = components().has(AllDataComponents.CLIPBOARD_CONTENT);
		if (isWritten == shouldBeWritten) {
			return;
		}
		level.setBlockAndUpdate(worldPosition, blockState.setValue(ClipboardBlock.WRITTEN, shouldBeWritten));
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
	}

	@Override
	protected void write(ValueOutput view, boolean clientPacket) {
		super.write(view, clientPacket);
		if (clientPacket) {
			view.store("components", DataComponentMap.CODEC, components());
		}
		if (lastEdit != null) {
			view.store("LastEdit", UUIDUtil.CODEC, lastEdit);
		}
	}

	@Override
	protected void read(ValueInput view, boolean clientPacket) {
		super.read(view, clientPacket);
		if (clientPacket) {
			view.read("components", DataComponentMap.CODEC).ifPresent(this::setComponents);
			UUID lastEdit = view.read("LastEdit", UUIDUtil.CODEC).orElse(null);
			AllClientHandle.INSTANCE.updateClipboardScreen(
				lastEdit,
				worldPosition,
				components().getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY)
			);
		}
	}
}
