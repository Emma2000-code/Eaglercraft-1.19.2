package net.minecraft.data.recipes;

import com.google.gson.JsonObject;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import net.minecraft.world.level.ItemLike;

public class SimpleCookingRecipeBuilder implements RecipeBuilder {
   private final Ingredient ingredient;
   private final Item result;
   private final float experience;
   private final int cookingTime;
   private final SimpleCookingSerializer<?> serializer;
   private final Advancement.Builder advancement = Advancement.Builder.advancement();
   @Nullable
   private String group;

   private SimpleCookingRecipeBuilder(Ingredient ingredient, ItemLike result, float experience, int cookingTime,
         SimpleCookingSerializer<?> serializer) {
      this.ingredient = ingredient;
      this.result = result.asItem();
      this.experience = experience;
      this.cookingTime = cookingTime;
      this.serializer = serializer;
   }

   public static SimpleCookingRecipeBuilder cooking(Ingredient ingredient, ItemLike result, float experience,
         int cookingTime, SimpleCookingSerializer<?> serializer) {
      return new SimpleCookingRecipeBuilder(ingredient, result, experience, cookingTime, serializer);
   }

   public static SimpleCookingRecipeBuilder smelting(Ingredient ingredient, ItemLike result, float experience,
         int cookingTime) {
      return cooking(ingredient, result, experience, cookingTime, RecipeSerializer.SMELTING_RECIPE);
   }

   public static SimpleCookingRecipeBuilder blasting(Ingredient ingredient, ItemLike result, float experience,
         int cookingTime) {
      return cooking(ingredient, result, experience, cookingTime, RecipeSerializer.BLASTING_RECIPE);
   }

   public SimpleCookingRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
      this.advancement.addCriterion(name, criterion);
      return this;
   }

   public SimpleCookingRecipeBuilder group(@Nullable String group) {
      this.group = group;
      return this;
   }

   public Item getResult() {
      return this.result;
   }

   public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
      if (this.advancement.getCriteria().isEmpty()) {
         throw new IllegalStateException("No way of obtaining recipe " + id);
      }

      this.advancement.parent(ROOT_RECIPE_ADVANCEMENT)
            .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
            .rewards(AdvancementRewards.Builder.recipe(id))
            .requirements(RequirementsStrategy.OR);
      ResourceLocation advancementId = new ResourceLocation(id.getNamespace(),
            "recipes/" + this.result.getItemCategory().getRecipeFolderName() + "/" + id.getPath());
      consumer.accept(new Result(id, this.serializer, this.group == null ? "" : this.group, this.ingredient,
            this.result, this.experience, this.cookingTime, this.advancement, advancementId));
   }

   private static final class Result implements FinishedRecipe {
      private final ResourceLocation id;
      private final SimpleCookingSerializer<?> serializer;
      private final String group;
      private final Ingredient ingredient;
      private final Item result;
      private final float experience;
      private final int cookingTime;
      private final Advancement.Builder advancement;
      private final ResourceLocation advancementId;

      private Result(ResourceLocation id, SimpleCookingSerializer<?> serializer, String group, Ingredient ingredient,
            Item result, float experience, int cookingTime, Advancement.Builder advancement,
            ResourceLocation advancementId) {
         this.id = id;
         this.serializer = serializer;
         this.group = group;
         this.ingredient = ingredient;
         this.result = result;
         this.experience = experience;
         this.cookingTime = cookingTime;
         this.advancement = advancement;
         this.advancementId = advancementId;
      }

      public void serializeRecipeData(JsonObject json) {
         if (!this.group.isEmpty()) {
            json.addProperty("group", this.group);
         }
         json.add("ingredient", this.ingredient.toJson());
         json.addProperty("result", Registry.ITEM.getKey(this.result).toString());
         json.addProperty("experience", this.experience);
         json.addProperty("cookingtime", this.cookingTime);
      }

      public ResourceLocation getId() {
         return this.id;
      }

      public RecipeSerializer<?> getType() {
         return this.serializer;
      }

      @Nullable
      public JsonObject serializeAdvancement() {
         return this.advancement.serializeToJson();
      }

      @Nullable
      public ResourceLocation getAdvancementId() {
         return this.advancementId;
      }
   }
}
