package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorPackage;
import com.simibubi.create.content.kinetics.chainConveyor.ChainPackageInteractionPacket;
import com.simibubi.create.foundation.utility.RaycastHelper;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ChainPackageInteractionHandler {
	public static boolean onUse(Minecraft mc) {
		LocalPlayer player = mc.player;
		ItemStack stack = player.getMainHandItem();
		if (stack.is(AllItemTags.TOOLS_WRENCH.tag) || stack.is(Items.IRON_CHAIN) || AllItems.PACKAGE_FROGPORT.isIn(stack)) {
			return false;
		}
		double range = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1;
		for (Map.Entry<Integer, @Nullable ChainConveyorPackagePhysicsData> entry : ChainConveyorClientBehaviour.physicsDataCache.get(
			mc.level).asMap().entrySet()) {
			ChainConveyorPackagePhysicsData data = entry.getValue();
			if (data == null || data.targetPos == null || data.beReference == null) {
				continue;
			}
			AABB bounds = new AABB(data.targetPos, data.targetPos).move(0, -0.25, 0).expandTowards(0, 0.5, 0)
				.inflate(0.45);

			Vec3 from = player.getEyePosition();
			Vec3 to = RaycastHelper.getTraceTarget(player, range, from);

			if (bounds.clip(from, to).isEmpty()) {
				continue;
			}

			ChainConveyorBlockEntity ccbe = data.beReference.get();
			if (ccbe == null || ccbe.isRemoved()) {
				continue;
			}

			int i = entry.getKey();
			for (ChainConveyorPackage pckg : ccbe.getLoopingPackages()) {
				if (pckg.netId == i) {
					CatnipServices.NETWORK.sendToServer(new ChainPackageInteractionPacket(
						ccbe.getBlockPos(),
						BlockPos.ZERO,
						pckg.chainPosition,
						true
					));
					return true;
				}
			}

			for (BlockPos connection : ccbe.connections) {
				List<ChainConveyorPackage> list = ccbe.getTravellingPackages().get(connection);
				if (list == null) {
					continue;
				}
				for (ChainConveyorPackage pckg : list) {
					if (pckg.netId == i) {
						CatnipServices.NETWORK.sendToServer(new ChainPackageInteractionPacket(
							ccbe.getBlockPos(),
							connection,
							pckg.chainPosition,
							true
						));
						return true;
					}
				}
			}
		}
		return false;
	}
}
