package com.simibubi.create.content.logistics.packagePort;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortPlacementPacket;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

public class PackagePortTargetSelectionHandler {

	public static @Nullable PackagePortTarget activePackageTarget;
	public static Vec3 exactPositionOfTarget;
	public static boolean isPostbox;

	public static void flushSettings(LocalPlayer player, BlockPos pos) {
		if (activePackageTarget == null) {
			CreateLang.translate("gui.package_port.not_targeting_anything").sendStatus(player);
			return;
		}

		if (validateDiff(exactPositionOfTarget, pos) == null) {
			activePackageTarget.relativePos = activePackageTarget.relativePos.subtract(pos);
			CatnipServices.NETWORK.sendToServer(new PackagePortPlacementPacket(activePackageTarget, pos));
		}

		activePackageTarget = null;
		isPostbox = false;
	}

	public static boolean onUse(Minecraft mc) {
		HitResult hitResult = mc.hitResult;

		if (hitResult == null || hitResult.getType() == Type.MISS) {
			return false;
		}
		if (!(hitResult instanceof BlockHitResult bhr)) {
			return false;
		}

		BlockPos pos = bhr.getBlockPos();
		if (!(mc.level.getBlockEntity(pos) instanceof StationBlockEntity sbe)) {
			return false;
		}
		if (sbe.edgePoint == null) {
			return false;
		}
		ItemStack mainHandItem = mc.player.getMainHandItem();
		if (!mainHandItem.is(AllItemTags.POSTBOXES.tag)) {
			return false;
		}

		exactPositionOfTarget = Vec3.atCenterOf(pos);
		activePackageTarget = new PackagePortTarget.TrainStationFrogportTarget(pos);
		isPostbox = true;
		return true;
	}

	public static void tick(Minecraft mc) {
		LocalPlayer player = mc.player;
		ItemStack stack = player.getMainHandItem();
		boolean isPostbox = stack.is(AllItemTags.POSTBOXES.tag);
		boolean isWrench = stack.is(AllItemTags.TOOLS_WRENCH.tag);

		if (!isWrench) {
			if (activePackageTarget == null) {
				return;
			}
			if (!AllItems.PACKAGE_FROGPORT.isIn(stack) && !isPostbox) {
				return;
			}
		}

		HitResult objectMouseOver = mc.hitResult;
		if (!(objectMouseOver instanceof BlockHitResult blockRayTraceResult)) {
			return;
		}

		if (isWrench) {
			if (blockRayTraceResult.getType() == Type.MISS) {
				return;
			}
			BlockPos pos = blockRayTraceResult.getBlockPos();
			if (!(mc.level.getBlockEntity(pos) instanceof PackagePortBlockEntity ppbe)) {
				return;
			}
			if (ppbe.target == null) {
				return;
			}
			Vec3 source = Vec3.atBottomCenterOf(pos);
			Vec3 target = ppbe.target.getExactTargetLocation(ppbe, mc.level, pos);
			if (target == Vec3.ZERO) {
				return;
			}
			Color color = new Color(0x9ede73);
			animateConnection(mc, source, target, color);
			Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target)).colored(color)
				.lineWidth(1 / 5.0f).disableLineNormals();
			return;
		}

		Vec3 target = exactPositionOfTarget;
		if (blockRayTraceResult.getType() == Type.MISS) {
			Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target)).colored(0x9ede73)
				.lineWidth(1 / 5.0f).disableLineNormals();
			return;
		}

		BlockPos pos = blockRayTraceResult.getBlockPos();
		if (!mc.level.getBlockState(pos).canBeReplaced()) {
			pos = pos.relative(blockRayTraceResult.getDirection());
		}

		String validateDiff = validateDiff(target, pos);
		boolean valid = validateDiff == null;
		Color color = new Color(valid ? 0x9ede73 : 0xff7171);
		Vec3 source = Vec3.atBottomCenterOf(pos);

		CreateLang.translate(validateDiff != null ? validateDiff : "package_port.valid").color(color.getRGB())
			.sendStatus(player);

		Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target)).colored(color)
			.lineWidth(1 / 5.0f).disableLineNormals();

		if (!mc.level.getBlockState(pos).canBeReplaced()) {
			return;
		}

		Outliner.getInstance().chaseAABB("TargetedFrogPos", new AABB(pos).contract(0, 1, 0).deflate(0.125, 0, 0.125))
			.colored(color).lineWidth(1 / 16.0f).disableLineNormals();

		animateConnection(mc, source, target, color);

	}

	public static void animateConnection(Minecraft mc, Vec3 source, Vec3 target, Color color) {
		DustParticleOptions data = new DustParticleOptions(color.getRGB(), 1);
		ClientLevel world = mc.level;
		double totalFlyingTicks = 10;
		int segments = (int) totalFlyingTicks / 3 + 1;
		double tickOffset = totalFlyingTicks / segments;

		for (int i = 0; i < segments; i++) {
			double ticks = (AnimationTickHolder.getRenderTime() / 3) % tickOffset + i * tickOffset;
			Vec3 vec = source.lerp(target, ticks / totalFlyingTicks);
			world.addParticle(data, vec.x, vec.y, vec.z, 0, 0, 0);
		}

	}

	@Nullable
	public static String validateDiff(Vec3 target, BlockPos placedPos) {
		Vec3 source = Vec3.atBottomCenterOf(placedPos);
		Vec3 diff = target.subtract(source);
		if (diff.y < 0 && !isPostbox) {
			return "package_port.cannot_reach_down";
		}
		if (diff.length() > AllConfigs.server().logistics.packagePortRange.get()) {
			return "package_port.too_far";
		}
		return null;
	}

}
