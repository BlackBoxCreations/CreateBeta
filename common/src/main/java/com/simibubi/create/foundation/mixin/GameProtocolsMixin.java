package com.simibubi.create.foundation.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.infrastructure.packet.s2c.SpawnPackets;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.ProtocolInfoBuilder;
import net.minecraft.network.protocol.SimpleUnboundProtocol;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.util.Unit;

@Mixin(GameProtocols.class)
public class GameProtocolsMixin {
	@WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/ProtocolInfoBuilder;clientboundProtocol(Lnet/minecraft/network/ConnectionProtocol;Ljava/util/function/Consumer;)Lnet/minecraft/network/protocol/SimpleUnboundProtocol;"))
	private static SimpleUnboundProtocol<ClientGamePacketListener, RegistryFriendlyByteBuf> addS2CPacket(
		ConnectionProtocol id,
		Consumer<ProtocolInfoBuilder<ClientGamePacketListener, RegistryFriendlyByteBuf, Unit>> config,
		Operation<SimpleUnboundProtocol<ClientGamePacketListener, RegistryFriendlyByteBuf>> original
	) {
		return original.call(
			id, (Consumer<ProtocolInfoBuilder<ClientGamePacketListener, RegistryFriendlyByteBuf, Unit>>) builder -> {
				config.accept(builder);
				SpawnPackets.S2C.forEach(builder::addPacket);
			}
		);
	}
}
