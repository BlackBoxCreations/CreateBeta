package com.simibubi.create.fabric.mixin;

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
import com.simibubi.create.AllClientReloadListeners;
import com.simibubi.create.foundation.events.ClientEvents;
import com.simibubi.create.foundation.events.InputEvents;
import com.simibubi.create.model.obj.ObjLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	@Final
	private ReloadableResourceManager resourceManager;

	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/realmsclient/client/RealmsClient;getOrCreate(Lnet/minecraft/client/Minecraft;)Lcom/mojang/realmsclient/client/RealmsClient;"))
	private void register(GameConfig gameConfig, CallbackInfo ci) {
		resourceManager.registerReloadListener(ObjLoader.INSTANCE);
		AllClientReloadListeners.all().forEach(resourceManager::registerReloadListener);
	}

	@Shadow
	@Nullable
	public ClientLevel level;

	@Inject(method = "tick()V", at = @At("HEAD"))
	private void onTickPre(CallbackInfo ci) {
		ClientEvents.onTickPre((Minecraft) (Object) this);
	}

	@Inject(method = "tick()V", at = @At("TAIL"))
	private void onTick(CallbackInfo ci) {
		ClientEvents.onTick((Minecraft) (Object) this);
	}

	@Inject(method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("HEAD"))
	private void onUnloadPreviousWorld(CallbackInfo ci) {
		if (level != null) {
			ClientEvents.onUnloadWorld(level);
		}
	}

	@Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;clear()V"))
	private void onLeave(CallbackInfo ci) {
		ClientEvents.onLeave();
	}

	/**
	 * Both ways the client drops its level, a disconnect and a reconfiguration, unload it like NeoForge does.
	 */
	@Inject(method = {"disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V", "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;onDisconnected()V", shift = At.Shift.AFTER))
	private void onUnloadWorld(CallbackInfo ci) {
		if (level != null) {
			ClientEvents.onUnloadWorld(level);
		}
	}

	@Shadow
	@Nullable
	public LocalPlayer player;

	@Inject(method = "startUseItem()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
	private void onUseClick(CallbackInfo ci, @Local InteractionHand hand) {
		InputEvents.Click click = InputEvents.onUseClick((Minecraft) (Object) this, hand);
		if (click == InputEvents.Click.USED) {
			player.swing(hand, SwingAnimation.DEFAULT, false);
		}
		if (click != InputEvents.Click.PASS) {
			ci.cancel();
		}
	}

	@Inject(method = "startAttack()Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/HitResult;getType()Lnet/minecraft/world/phys/HitResult$Type;"), cancellable = true)
	private void onAttackClick(CallbackInfoReturnable<Boolean> cir) {
		if (InputEvents.onAttackClick((Minecraft) (Object) this)) {
			player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
			cir.setReturnValue(false);
		}
	}

	/**
	 * A held attack on a block counts as an attack click too, as NeoForge fires its click event there; a used click
	 * swings the hand like a continued break would.
	 */
	@WrapOperation(method = "continueAttack(Z)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
	private boolean onHeldAttack(MultiPlayerGameMode gameMode, BlockPos pos, Direction direction, Operation<Boolean> original) {
		return InputEvents.onAttackClick((Minecraft) (Object) this) || original.call(gameMode, pos, direction);
	}

	@Inject(method = "pickBlockOrEntity()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;hasControlDown()Z"), cancellable = true)
	private void onPickClick(CallbackInfo ci) {
		if (InputEvents.onPickClick((Minecraft) (Object) this)) {
			ci.cancel();
		}
	}
}
