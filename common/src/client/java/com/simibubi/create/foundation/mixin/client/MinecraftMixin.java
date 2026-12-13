package com.simibubi.create.foundation.mixin.client;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.zapper.ZapperItem;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.foundation.block.BigOutlines;
import com.simibubi.create.foundation.networking.LeftClickPacket;

import dev.engine_room.flywheel.impl.BackendManagerImpl;
import dev.engine_room.flywheel.impl.FlwImpl;
import dev.engine_room.flywheel.impl.task.FlwTaskExecutor;
import dev.engine_room.flywheel.impl.visualization.VisualizationEventHandler;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.GameLoadCookie;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.world.item.ItemStack;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	@Nullable
	public ClientLevel level;

	@Shadow
	@Final
	private ReloadableResourceManager resourceManager;

	@Shadow
	@Nullable
	public LocalPlayer player;

	@Shadow
	protected abstract void startUseItem();

	@Shadow
	private int rightClickDelay;

	@Inject(method = "pick(F)V", at = @At("TAIL"))
	private void bigShapePick(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		BigOutlines.pick(mc);
		TrackBlockOutline.pickCurves(mc);
	}

	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/ReloadableResourceManager;createReload(Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/CompletableFuture;Ljava/util/List;)Lnet/minecraft/server/packs/resources/ReloadInstance;"))
	private void flywheel$onBeginInitialResourceReload(GameConfig gameConfig, CallbackInfo ci) {
		FlwImpl.freezeRegistries();
	}

	@Inject(method = "onResourceLoadFinished(Lnet/minecraft/client/GameLoadCookie;)V", at = @At("HEAD"))
	private void endReload(GameLoadCookie cookie, CallbackInfo ci) {
		BackendManagerImpl.onEndClientResourceReload();
		RendererReloadCache.onReloadLevelRenderer();
	}

	@Inject(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V", shift = At.Shift.AFTER))
	private void tick(CallbackInfo ci) {
		VisualizationEventHandler.onClientTick((Minecraft) (Object) this, level);
	}

	@Inject(method = "startAttack()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V"))
	private void missingAttack(CallbackInfoReturnable<Boolean> cir, @Local ItemStack heldItem) {
		if (heldItem.getItem() instanceof ZapperItem) {
			CatnipServices.NETWORK.sendToServer(LeftClickPacket.INSTANCE);
		}
	}

	@Inject(method = "run()V", at = @At(value = "INVOKE", target = "Ljava/lang/Runtime;getRuntime()Ljava/lang/Runtime;"))
	private void run(CallbackInfo ci) {
		PonderIndex.registerAll();
	}

	@WrapOperation(method = "handleKeybinds()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z", ordinal = 2))
	private boolean onUse(KeyMapping instance, Operation<Boolean> original) {
		if (player.getActiveItem().getItem() instanceof LinkedControllerItem) {
			if (rightClickDelay == 0 && original.call(instance)) {
				startUseItem();
			}
			return true;
		}
		return original.call(instance);
	}

	@Inject(at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;)V", shift = At.Shift.AFTER), method = "exitWorldAndClose()V")
	private void onStopping(CallbackInfo ci) {
		FlwTaskExecutor.get().shutdown();
	}
}
