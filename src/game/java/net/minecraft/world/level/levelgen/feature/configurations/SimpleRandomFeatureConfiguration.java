package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class SimpleRandomFeatureConfiguration implements FeatureConfiguration {
   public static final Codec<SimpleRandomFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) ->
      instance.group(PlacedFeature.LIST_CODEC.fieldOf("features").forGetter((config) -> config.features)).apply(instance, SimpleRandomFeatureConfiguration::new)
   );

   public final HolderSet<PlacedFeature> features;

   public SimpleRandomFeatureConfiguration(HolderSet<PlacedFeature> features) {
      this.features = features;
   }
}
