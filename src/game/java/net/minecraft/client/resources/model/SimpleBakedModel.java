package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Immutable baked block model with separate directional and unculled faces. */
public final class SimpleBakedModel implements BakedModel {
    private final List<BakedQuad> unculledFaces;
    private final Map<Direction, List<BakedQuad>> culledFaces;
    private final TextureAtlasSprite particle;
    private final boolean ambientOcclusion;
    private final boolean usesBlockLight;
    private final ItemTransforms transforms;
    private final ItemOverrides overrides;

    private SimpleBakedModel(List<BakedQuad> unculled, Map<Direction, List<BakedQuad>> culled,
            TextureAtlasSprite particle, boolean ambientOcclusion, boolean usesBlockLight,
            ItemTransforms transforms, ItemOverrides overrides) {
        this.unculledFaces = unculled;
        this.culledFaces = culled;
        this.particle = particle;
        this.ambientOcclusion = ambientOcclusion;
        this.usesBlockLight = usesBlockLight;
        this.transforms = transforms;
        this.overrides = overrides;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, RandomSource random) {
        return direction == null ? this.unculledFaces : this.culledFaces.getOrDefault(direction, Collections.emptyList());
    }

    @Override public boolean useAmbientOcclusion() { return this.ambientOcclusion; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean usesBlockLight() { return this.usesBlockLight; }
    @Override public boolean isCustomRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return this.particle; }
    @Override public ItemTransforms getTransforms() { return this.transforms; }
    @Override public ItemOverrides getOverrides() { return this.overrides; }

    public static final class Builder {
        private final BlockModel model;
        private final ItemOverrides overrides;
        private final boolean ambientOcclusion;
        private final List<BakedQuad> unculled = Lists.newArrayList();
        private final Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
        private TextureAtlasSprite particle;

        public Builder(BlockModel model, ItemOverrides overrides, boolean ambientOcclusion) {
            this.model = model;
            this.overrides = overrides;
            this.ambientOcclusion = ambientOcclusion && model.hasAmbientOcclusion();
        }

        public Builder addUnculledFace(BakedQuad quad) {
            this.unculled.add(quad);
            return this;
        }

        public Builder addCulledFace(Direction direction, BakedQuad quad) {
            this.culled.computeIfAbsent(direction, ignored -> Lists.newArrayList()).add(quad);
            return this;
        }

        public Builder particle(TextureAtlasSprite particle) {
            this.particle = particle;
            return this;
        }

        public SimpleBakedModel build() {
            Map<Direction, List<BakedQuad>> faceMap = new EnumMap<>(Direction.class);
            this.culled.forEach((direction, faces) -> faceMap.put(direction, List.copyOf(faces)));
            return new SimpleBakedModel(List.copyOf(this.unculled), ImmutableMap.copyOf(faceMap), this.particle,
                    this.ambientOcclusion, this.model.getGuiLight().lightLikeBlock(),
                    this.model.getTransforms(), this.overrides);
        }
    }
}
