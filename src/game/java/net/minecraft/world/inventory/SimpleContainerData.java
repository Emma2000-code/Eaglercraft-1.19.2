package net.minecraft.world.inventory;

/** Fixed-size integer data storage for menus and container synchronization. */
public class SimpleContainerData implements ContainerData {
   private final int[] values;

   public SimpleContainerData(int size) {
      if (size < 0) {
         throw new IllegalArgumentException("Container data size cannot be negative");
      }
      this.values = new int[size];
   }

   @Override
   public int get(int index) {
      return this.values[index];
   }

   @Override
   public void set(int index, int value) {
      this.values[index] = value;
   }

   @Override
   public int getCount() {
      return this.values.length;
   }
}
