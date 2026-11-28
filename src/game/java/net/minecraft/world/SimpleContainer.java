package net.minecraft.world;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class SimpleContainer implements Container {
   private final List<ItemStack> items;
   private final List<ContainerListener> listeners = new ArrayList<>();

   public SimpleContainer() {
      this(0);
   }

   public SimpleContainer(int size) {
      this.items = new ArrayList<>();
      for (int i = 0; i < size; i++) {
         this.items.add(ItemStack.EMPTY);
      }
   }

   public SimpleContainer(ItemStack... initialItems) {
      this.items = new ArrayList<>(initialItems.length);
      for (ItemStack stack : initialItems) {
         this.items.add(stack);
      }
   }

   @Override
   public int getContainerSize() {
      return this.items.size();
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack itemStack : this.items) {
         if (!itemStack.isEmpty()) {
            return false;
         }
      }
      return true;
   }

   @Override
   public ItemStack getItem(int index) {
      return index >= 0 && index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
   }

   @Override
   public ItemStack removeItem(int index, int count) {
      ItemStack stack = this.getItem(index);
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }
      ItemStack split = stack.copy();
      split.setCount(Math.min(count, stack.getCount()));
      stack.shrink(split.getCount());
      if (stack.isEmpty()) {
         this.items.set(index, ItemStack.EMPTY);
      }
      this.setChanged();
      return split;
   }

   @Override
   public ItemStack removeItemNoUpdate(int index) {
      ItemStack stack = this.getItem(index);
      this.items.set(index, ItemStack.EMPTY);
      return stack;
   }

   @Override
   public void setItem(int index, ItemStack stack) {
      if (index >= 0 && index < this.items.size()) {
         this.items.set(index, stack);
         this.setChanged();
      }
   }

   @Override
   public void setChanged() {
      for (ContainerListener listener : this.listeners) {
         listener.containerChanged(this);
      }
   }

   public void addListener(ContainerListener listener) {
      if (!this.listeners.contains(listener)) {
         this.listeners.add(listener);
      }
   }

   public void removeListener(ContainerListener listener) {
      this.listeners.remove(listener);
   }

   @Override
   public boolean stillValid(Player player) {
      return true;
   }

   @Override
   public void clearContent() {
      for (int i = 0; i < this.items.size(); ++i) {
         this.items.set(i, ItemStack.EMPTY);
      }
      this.setChanged();
   }

   @Override
   public int getMaxStackSize() {
      return 64;
   }

   public ItemStack addItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }
      for (int i = 0; i < this.items.size(); ++i) {
         ItemStack existing = this.items.get(i);
         if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, stack) && this.canPlaceItem(i, stack)) {
            int capacity = Math.min(this.getMaxStackSize(), existing.getMaxStackSize()) - existing.getCount();
            int moved = Math.min(stack.getCount(), capacity);
            if (moved > 0) {
               existing.grow(moved);
               stack.shrink(moved);
               this.setChanged();
               if (stack.isEmpty()) {
                  return ItemStack.EMPTY;
               }
            }
         }
      }
      for (int i = 0; i < this.items.size(); ++i) {
         if (this.items.get(i).isEmpty() && this.canPlaceItem(i, stack)) {
            int moved = Math.min(stack.getCount(), Math.min(this.getMaxStackSize(), stack.getMaxStackSize()));
            this.items.set(i, stack.split(moved));
            this.setChanged();
            return stack.isEmpty() ? ItemStack.EMPTY : stack;
         }
      }
      return stack;
   }

   public void removeItemType(Item item, int count) {
      for (int i = 0; i < this.items.size() && count > 0; ++i) {
         ItemStack stack = this.items.get(i);
         if (!stack.isEmpty() && stack.getItem() == item) {
            int removed = Math.min(count, stack.getCount());
            stack.shrink(removed);
            count -= removed;
            if (stack.isEmpty()) {
               this.items.set(i, ItemStack.EMPTY);
            }
         }
      }
      this.setChanged();
   }

   public ListTag createTag() {
      ListTag tagList = new ListTag();
      for (int i = 0; i < this.items.size(); ++i) {
         ItemStack stack = this.items.get(i);
         if (!stack.isEmpty()) {
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte)i);
            stack.save(itemTag);
            tagList.add(itemTag);
         }
      }
      return tagList;
   }

   public void fromTag(ListTag tagList) {
      for (int i = 0; i < this.items.size(); ++i) {
         this.items.set(i, ItemStack.EMPTY);
      }
      for (int i = 0; i < tagList.size(); ++i) {
         CompoundTag itemTag = tagList.getCompound(i);
         int slot = itemTag.getByte("Slot") & 255;
         if (slot < this.items.size()) {
            this.items.set(slot, ItemStack.of(itemTag));
         }
      }
   }

   public boolean canAddItem(ItemStack stack) {
      if (stack.isEmpty()) {
         return true;
      }
      for (int i = 0; i < this.items.size(); ++i) {
         ItemStack existing = this.items.get(i);
         if (this.canPlaceItem(i, stack) && (existing.isEmpty()
               || ItemStack.isSameItemSameTags(existing, stack)
               && existing.getCount() < Math.min(this.getMaxStackSize(), existing.getMaxStackSize()))) {
            return true;
         }
      }
      return false;
   }

   public List<ItemStack> removeAllItems() {
      List<ItemStack> removed = new ArrayList<>();
      for (int i = 0; i < this.items.size(); ++i) {
         ItemStack stack = this.removeItemNoUpdate(i);
         if (!stack.isEmpty()) {
            removed.add(stack);
         }
      }
      return removed;
   }

   public void addItem(Item item, int count) {
      this.items.add(new ItemStack(item, count));
   }
}
