package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;

public abstract class SimplestEntityRenameFix extends DataFix {
   private final String name;

   public SimplestEntityRenameFix(String name, Schema schema, boolean changesType) {
      super(schema, changesType);
      this.name = name;
   }

   public TypeRewriteRule makeRule() {
      TaggedChoice.TaggedChoiceType<String> input = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
      TaggedChoice.TaggedChoiceType<String> output = (TaggedChoice.TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
      return this.fixTypeEverywhere(this.name, input, output, ops -> pair -> {
         String newName = this.rename(pair.getFirst());
         if (newName.equals(pair.getFirst())) {
            return pair;
         }

         return Pair.of(newName, pair.getSecond());
      });
   }

   protected abstract String rename(String entityName);
}
