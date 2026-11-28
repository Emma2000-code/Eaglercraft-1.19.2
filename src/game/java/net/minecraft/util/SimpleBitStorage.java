package net.minecraft.util;

import java.util.function.IntConsumer;

public class SimpleBitStorage implements BitStorage {
   private final int bits;
   private final int size;
   private final long[] data;
   private final int valuesPerLong;
   private final long mask;

   public SimpleBitStorage(int bits, int size) {
      this(bits, size, new long[requiredLongs(bits, size)]);
   }

   public SimpleBitStorage(int bits, int size, long[] data) {
      if (bits < 1 || bits > 32) {
         throw new InitializationException("Invalid bit width: " + bits);
      }
      int valuesPerLong = 64 / bits;
      int expectedLength = requiredLongs(bits, size);
      if (data.length != expectedLength) {
         throw new InitializationException("Invalid data length " + data.length + ", expected " + expectedLength);
      }
      this.bits = bits;
      this.size = size;
      this.data = data;
      this.valuesPerLong = valuesPerLong;
      this.mask = (1L << bits) - 1L;
   }

   public SimpleBitStorage(int bits, int size, int[] values) {
      this(bits, size);
      if (values.length != size) {
         throw new InitializationException("Invalid value count " + values.length + ", expected " + size);
      }
      this.unpack(values);
   }

   private static int requiredLongs(int bits, int size) {
      if (bits < 1 || bits > 32 || size < 0) {
         throw new InitializationException("Invalid storage dimensions: " + bits + " bits, " + size + " values");
      }
      return (size + 64 / bits - 1) / (64 / bits);
   }

   @Override
   public int getAndSet(int index, int value) {
      int old = this.get(index);
      this.set(index, value);
      return old;
   }

   @Override
   public void set(int index, int value) {
      int wordIndex = index / this.valuesPerLong;
      int shift = (index % this.valuesPerLong) * this.bits;
      long shiftedMask = this.mask << shift;
      this.data[wordIndex] = (this.data[wordIndex] & ~shiftedMask) | (((long)value & this.mask) << shift);
   }

   @Override
   public int get(int index) {
      int wordIndex = index / this.valuesPerLong;
      int shift = (index % this.valuesPerLong) * this.bits;
      return (int)((this.data[wordIndex] >>> shift) & this.mask);
   }

   @Override
   public long[] getRaw() {
      return this.data;
   }

   @Override
   public int getSize() {
      return this.size;
   }

   @Override
   public int getBits() {
      return this.bits;
   }

   @Override
   public void getAll(IntConsumer consumer) {
      for (int i = 0; i < this.size; i++) {
         consumer.accept(this.get(i));
      }
   }

   @Override
   public void unpack(int[] values) {
      for (int i = 0; i < values.length; i++) {
         this.set(i, values[i]);
      }
   }

   @Override
   public BitStorage copy() {
      return new SimpleBitStorage(this.bits, this.size, this.data.clone());
   }

   public static class InitializationException extends RuntimeException {
      public InitializationException(String message) {
         super(message);
      }
   }
}
