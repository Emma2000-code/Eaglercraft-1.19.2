package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

public class SimpleBlockFeature extends Feature<SimpleBlockConfiguration> {
   public SimpleBlockFeature(Codec<SimpleBlockConfiguration> codec) {
      super(codec);
   }

   @Override
   public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
      BlockPos pos = context.origin();
      if (!context.level().isEmptyBlock(pos)) {
         return false;
      }

      BlockState state = context.config().toPlace.getState(context.random(), pos);
      if (!state.canSurvive(context.level(), pos)) {
         return false;
      }

      context.level().setBlock(pos, state, 2);
      return true;
   }
}
