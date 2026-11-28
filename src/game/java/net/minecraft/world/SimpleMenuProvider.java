package net.minecraft.world;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class SimpleMenuProvider implements MenuProvider {
   @FunctionalInterface
   public interface MenuConstructor {
      AbstractContainerMenu create(int id, Inventory inventory, Player player);
   }

   private final Component displayName;
   private final MenuConstructor menuConstructor;

   public SimpleMenuProvider(MenuConstructor menuConstructor, Component displayName) {
      this.menuConstructor = menuConstructor;
      this.displayName = displayName;
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
      return this.menuConstructor.create(id, inventory, player);
   }
}
