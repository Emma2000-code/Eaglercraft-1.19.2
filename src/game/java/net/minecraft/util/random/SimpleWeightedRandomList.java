package net.minecraft.util.random;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.RandomSource;

public class SimpleWeightedRandomList<E> {
   private final List<WeightedEntry.Wrapper<E>> entries;

   private SimpleWeightedRandomList(List<WeightedEntry.Wrapper<E>> entries) {
      this.entries = new ArrayList<>(entries);
   }

   public static <E> Codec<SimpleWeightedRandomList<E>> wrappedCodec(Codec<E> codec) {
      return WeightedEntry.Wrapper.codec(codec).listOf().xmap(SimpleWeightedRandomList::new, SimpleWeightedRandomList::unwrap);
   }

   public static <E> Codec<SimpleWeightedRandomList<E>> wrappedCodecAllowingEmpty(Codec<E> codec) {
      return wrappedCodec(codec);
   }

   public static <E> Builder<E> builder() {
      return new Builder<>();
   }

   public static <E> SimpleWeightedRandomList<E> empty() {
      return new SimpleWeightedRandomList<>(List.of());
   }

   public static <E> SimpleWeightedRandomList<E> single(E value) {
      return SimpleWeightedRandomList.<E>builder().add(value, 1).build();
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public Optional<E> getRandomValue(RandomSource random) {
      return this.getRandom(random).map(WeightedEntry.Wrapper::getData);
   }

   public Optional<WeightedEntry.Wrapper<E>> getRandom(RandomSource random) {
      if (this.entries.isEmpty()) {
         return Optional.empty();
      }
      int totalWeight = 0;
      for (WeightedEntry.Wrapper<E> entry : this.entries) {
         totalWeight += entry.getWeight().asInt();
      }
      if (totalWeight == 0) {
         return Optional.empty();
      }
      int choice = random.nextInt(totalWeight);
      for (WeightedEntry.Wrapper<E> entry : this.entries) {
         choice -= entry.getWeight().asInt();
         if (choice < 0) {
            return Optional.of(entry);
         }
      }
      return Optional.empty();
   }

   public List<WeightedEntry.Wrapper<E>> unwrap() {
      return this.entries;
   }

   public static class Builder<E> {
      private final List<WeightedEntry.Wrapper<E>> entries = new ArrayList<>();

      public Builder<E> add(E data, int weight) {
         this.entries.add(WeightedEntry.wrap(data, weight));
         return this;
      }

      public Builder<E> add(E data, Weight weight) {
         this.entries.add(new WeightedEntry.Wrapper<>(data, weight));
         return this;
      }

      public Builder<E> addAll(SimpleWeightedRandomList<E> list) {
         this.entries.addAll(list.entries);
         return this;
      }

      public SimpleWeightedRandomList<E> build() {
         return new SimpleWeightedRandomList<>(this.entries);
      }

      public SimpleWeightedRandomList<E> build(Codec<E> codec) {
         return build();
      }

      public <T> Builder<T> map(Function<E, T> mapper) {
         Builder<T> result = new Builder<>();
         for (WeightedEntry.Wrapper<E> entry : this.entries) {
            result.add(mapper.apply(entry.getData()), entry.getWeight());
         }
         return result;
      }
   }
}
