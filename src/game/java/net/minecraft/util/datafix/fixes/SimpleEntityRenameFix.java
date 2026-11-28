package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;

public abstract class SimpleEntityRenameFix extends EntityRenameFix {
   public SimpleEntityRenameFix(String name, Schema schema, boolean changesType) {
      super(name, schema, changesType);
   }

   protected Pair<String, Typed<?>> fix(String oldName, Typed<?> entity) {
      Dynamic<?> tag = entity.get(DSL.remainderFinder());
      Pair<String, Dynamic<?>> renamed = this.getNewNameAndTag(oldName, tag);
      Typed<?> updated = entity.update(DSL.remainderFinder(), ignored -> renamed.getSecond());
      return Pair.of(renamed.getFirst(), updated);
   }

   protected abstract Pair<String, Dynamic<?>> getNewNameAndTag(String entityName, Dynamic<?> tag);
}
