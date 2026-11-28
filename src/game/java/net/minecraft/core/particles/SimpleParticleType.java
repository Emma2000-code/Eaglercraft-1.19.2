package net.minecraft.core.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;

public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions {
   public static final ParticleOptions.Deserializer<SimpleParticleType> DESERIALIZER = new ParticleOptions.Deserializer<SimpleParticleType>() {
      public SimpleParticleType fromCommand(ParticleType<SimpleParticleType> type, StringReader reader) throws CommandSyntaxException {
         return (SimpleParticleType)type;
      }

      public SimpleParticleType fromNetwork(ParticleType<SimpleParticleType> type, FriendlyByteBuf buffer) {
         return (SimpleParticleType)type;
      }
   };

   protected SimpleParticleType(boolean overrideLimiter) {
      super(overrideLimiter, DESERIALIZER);
   }

   public ParticleType<?> getType() {
      return this;
   }

   public void writeToNetwork(FriendlyByteBuf buffer) {
   }

   public String writeToString() {
      return Registry.PARTICLE_TYPE.getKey(this).toString();
   }

   public Codec<SimpleParticleType> codec() {
      return Codec.unit(this);
   }
}
