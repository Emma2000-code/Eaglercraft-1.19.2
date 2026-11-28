package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class SimpleBlockConfiguration implements FeatureConfiguration {
   public static final Codec<SimpleBlockConfiguration> CODEC = RecordCodecBuilder.create((instance) ->
      instance.group(BlockStateProvider.CODEC.fieldOf("to_place").forGetter((config) -> config.toPlace)).apply(instance, SimpleBlockConfiguration::new)
   );

   public final BlockStateProvider toPlace;

   public SimpleBlockConfiguration(BlockStateProvider toPlace) {
      this.toPlace = toPlace;
   }
}
