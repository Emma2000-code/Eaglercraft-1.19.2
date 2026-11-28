package net.minecraft.world.item;

/** Item type whose stacks always render the standard enchantment glint. */
public class SimpleFoiledItem extends Item {
   public SimpleFoiledItem(Item.Properties properties) {
      super(properties);
   }

   @Override
   public boolean isFoil(ItemStack stack) {
      return true;
   }
}
