package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class SimpleCookingSerializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T> {
   @FunctionalInterface
   public interface Factory<T> {
      T create(ResourceLocation id, String group, Ingredient ingredient, ItemStack result, float experience, int cookingTime);
   }

   private final Factory<T> factory;
   private final int cookingTime;

   public SimpleCookingSerializer(Factory<T> factory, int cookingTime) {
      this.factory = factory;
      this.cookingTime = cookingTime;
   }

   @Override
   public T fromJson(ResourceLocation id, JsonObject json) {
      String group = GsonHelper.getAsString(json, "group", "");
      Ingredient ingredient = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "ingredient"));
      ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
      float experience = GsonHelper.getAsFloat(json, "experience", 0.0F);
      int time = GsonHelper.getAsInt(json, "cookingtime", this.cookingTime);
      return this.factory.create(id, group, ingredient, result, experience, time);
   }

   @Override
   public T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
      String group = buf.readUtf();
      Ingredient ingredient = Ingredient.fromNetwork(buf);
      ItemStack result = buf.readItem();
      float experience = buf.readFloat();
      int time = buf.readVarInt();
      return this.factory.create(id, group, ingredient, result, experience, time);
   }

   @Override
   public void toNetwork(FriendlyByteBuf buf, T recipe) {
      buf.writeUtf(recipe.getGroup());
      recipe.getIngredients().get(0).toNetwork(buf);
      buf.writeItem(recipe.getResultItem());
      buf.writeFloat(recipe.getExperience());
      buf.writeVarInt(recipe.getCookingTime());
   }

   public int getCookingTime() {
      return this.cookingTime;
   }
}
