package com.simibubi.create.compat.curios;

import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.goggles.GogglesItem;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

/**
 * Goggles count as worn from a Curios slot, and backtanks there supply air.
 */
public class Curios {
	public static void register() {
		GogglesItem.addIsWearingPredicate(player -> CuriosApi.getCuriosInventory(player)
			.map(curios -> curios.isEquipped(AllItems.GOGGLES.get()))
			.orElse(false));
		BacktankUtil.addBacktankSupplier(entity -> CuriosApi.getCuriosInventory(entity)
			.map(curios -> curios.findCurios(stack -> stack.is(AllItemTags.PRESSURIZED_AIR_SOURCES.tag))
				.stream()
				.map(SlotResult::stack)
				.toList())
			.orElse(List.<ItemStack>of()));
	}
}
