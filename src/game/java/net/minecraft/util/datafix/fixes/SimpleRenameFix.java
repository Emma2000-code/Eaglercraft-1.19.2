package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

/** Renames values in a namespaced identifier type while preserving unmapped ids. */
public final class SimpleRenameFix extends DataFix {
    private final DSL.TypeReference typeReference;
    private final Map<String, String> renames;

    public SimpleRenameFix(Schema schema, DSL.TypeReference typeReference, Map<String, String> renames) {
        super(schema, false);
        this.typeReference = typeReference;
        this.renames = Map.copyOf(renames);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<Pair<String, String>> type = DSL.named(this.typeReference.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(this.getInputSchema().getType(this.typeReference), type)) {
            throw new IllegalStateException("Namespaced identifier type is not what was expected: " + this.typeReference.typeName());
        }
        return this.fixTypeEverywhere("SimpleRenameFix", type, ops -> pair -> pair.mapSecond(id -> this.renames.getOrDefault(id, id)));
    }
}
