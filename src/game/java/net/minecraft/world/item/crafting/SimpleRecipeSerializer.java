package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import java.util.function.Function;

public class SimpleRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
   private final Function<ResourceLocation, T> factory;

   public SimpleRecipeSerializer(Function<ResourceLocation, T> factory) {
      this.factory = factory;
   }

   @Override
   public T fromJson(ResourceLocation id, JsonObject json) {
      return this.factory.apply(id);
   }

   @Override
   public T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
      return this.factory.apply(id);
   }

   @Override
   public void toNetwork(FriendlyByteBuf buf, T recipe) {
   }
}
