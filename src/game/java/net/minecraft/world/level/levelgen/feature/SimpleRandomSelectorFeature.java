package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;

public class SimpleRandomSelectorFeature extends Feature<SimpleRandomFeatureConfiguration> {
   public SimpleRandomSelectorFeature(Codec<SimpleRandomFeatureConfiguration> codec) {
      super(codec);
   }

   @Override
   public boolean place(FeaturePlaceContext<SimpleRandomFeatureConfiguration> context) {
      SimpleRandomFeatureConfiguration configuration = context.config();
      return configuration.features.getRandomElement(context.random())
         .map((feature) -> feature.value().place(context.level(), context.chunkGenerator(), context.random(), context.origin()))
         .orElse(false);
   }
}
