package com.simibubi.create.compat.computercraft;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.compat.computercraft.implementation.ComputerBehaviour;
import com.simibubi.create.compat.computercraft.implementation.luaObjects.PackageLuaObject;
import com.simibubi.create.compat.computercraft.implementation.peripherals.CreativeMotorPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.DisplayLinkPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.FrogportPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.NixieTubePeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.PackagerPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.PostboxPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.RedstoneRequesterPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.RepackagerPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SequencedGearshiftPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SignalPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SpeedControllerPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SpeedGaugePeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.StationPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.StickerPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.StockTickerPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.StressGaugePeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.TableClothShopPeripheral;
import com.simibubi.create.compat.computercraft.implementation.peripherals.TrackObserverPeripheral;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dan200.computercraft.api.detail.VanillaDetailRegistries;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The block entities Create offers to CC:Tweaked computers. Each loader hands {@link #types()} to CC:Tweaked's own
 * lookup and answers it with {@link #find}.
 */
public class AllComputerPeripherals {
	private static final Map<BlockEntityType<?>, Function<SmartBlockEntity, SyncedPeripheral<?>>> FACTORIES = new LinkedHashMap<>();

	@SuppressWarnings("unchecked")
	private static <T extends SmartBlockEntity> void registerPeripheral(
		BlockEntityType<T> type,
		Function<T, SyncedPeripheral<T>> factory
	) {
		BlockEntityBehaviour.add(type, ComputerBehaviour::new);
		FACTORIES.put(type, blockEntity -> factory.apply((T) blockEntity));
	}

	public static Set<BlockEntityType<?>> types() {
		return FACTORIES.keySet();
	}

	/**
	 * The peripheral of a block entity, made the first time a computer asks for it.
	 */
	public static @Nullable IPeripheral find(BlockEntity blockEntity) {
		if (!(blockEntity instanceof SmartBlockEntity smart)) {
			return null;
		}
		if (!(smart.getBehaviour(AbstractComputerBehaviour.TYPE) instanceof ComputerBehaviour behaviour)) {
			return null;
		}
		if (behaviour.peripheral == null) {
			Function<SmartBlockEntity, SyncedPeripheral<?>> factory = FACTORIES.get(smart.getType());
			if (factory == null) {
				return null;
			}
			behaviour.peripheral = factory.apply(smart);
		}
		return behaviour.peripheral;
	}

	public static void register() {
		registerPeripheral(AllBlockEntityTypes.MOTOR.get(), CreativeMotorPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.DISPLAY_LINK.get(), DisplayLinkPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.STRESSOMETER.get(), StressGaugePeripheral::new);
		registerPeripheral(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FrogportPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.NIXIE_TUBE.get(), NixieTubePeripheral::new);
		registerPeripheral(AllBlockEntityTypes.PACKAGER.get(), PackagerPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.PACKAGE_POSTBOX.get(), PostboxPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.REDSTONE_REQUESTER.get(), RedstoneRequesterPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.REPACKAGER.get(), RepackagerPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.SEQUENCED_GEARSHIFT.get(), SequencedGearshiftPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.TRACK_SIGNAL.get(), SignalPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.ROTATION_SPEED_CONTROLLER.get(), SpeedControllerPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.TRACK_STATION.get(), StationPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.STICKER.get(), StickerPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.TABLE_CLOTH.get(), TableClothShopPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.SPEEDOMETER.get(), SpeedGaugePeripheral::new);
		registerPeripheral(AllBlockEntityTypes.TRACK_OBSERVER.get(), TrackObserverPeripheral::new);
		registerPeripheral(AllBlockEntityTypes.STOCK_TICKER.get(), StockTickerPeripheral::new);
		VanillaDetailRegistries.ITEM_STACK.addProvider((out, stack) -> {
			if (PackageItem.isPackage(stack)) {
				PackageLuaObject packageLuaObject = new PackageLuaObject(null, stack);
				out.put("package", packageLuaObject);
			}
		});
	}
}
