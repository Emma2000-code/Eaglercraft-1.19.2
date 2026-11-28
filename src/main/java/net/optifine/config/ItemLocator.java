package net.optifine.config;
import net.minecraft.core.Registry;

import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;

public class ItemLocator implements IObjectLocator {
	public Object getObject(ResourceLocation loc) {
		Item item = Registry.ITEM.getOptional(loc).orElse(null);
		return item;
	}
}
