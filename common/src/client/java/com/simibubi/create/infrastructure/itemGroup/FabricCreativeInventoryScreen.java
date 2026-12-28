/*
 * Copyright (c) 2016, 2017, 2018, 2019 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.simibubi.create.infrastructure.itemGroup;

import net.minecraft.world.item.CreativeModeTab;

public interface FabricCreativeInventoryScreen {
	default boolean fabric_switchToPage(int page) {
		throw new AssertionError("Implemented by mixin");
	}

	default boolean fabric_switchToNextPage() {
		return fabric_switchToPage(fabric_getCurrentPage() + 1);
	}

	default boolean fabric_switchToPreviousPage() {
		return fabric_switchToPage(fabric_getCurrentPage() - 1);
	}

	default int fabric_getCurrentPage() {
		throw new AssertionError("Implemented by mixin");
	}

	default int fabric_getPageCount() {
		throw new AssertionError("Implemented by mixin");
	}

	default int fabric_getPage(CreativeModeTab itemGroup) {
		throw new AssertionError("Implemented by mixin");
	}

	default boolean fabric_hasAdditionalPages() {
		throw new AssertionError("Implemented by mixin");
	}
}
