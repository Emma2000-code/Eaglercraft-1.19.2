package net.minecraft.client.resources.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
   public SimpleSoundInstance(SoundEvent sound, SoundSource source, float volume, float pitch,
                              RandomSource random, double x, double y, double z) {
      this(sound, source, volume, pitch, random, false, 0, Attenuation.LINEAR, x, y, z, false);
   }

   public SimpleSoundInstance(SoundEvent sound, SoundSource source, float volume, float pitch,
                              RandomSource random, BlockPos position) {
      this(sound, source, volume, pitch, random, position.getX(), position.getY(), position.getZ());
   }

   public SimpleSoundInstance(SoundEvent sound, SoundSource source, float volume, float pitch,
                              RandomSource random, boolean looping, int delay, SoundInstance.Attenuation attenuation,
                              double x, double y, double z, boolean relative) {
      super(sound, source, random);
      this.volume = volume;
      this.pitch = pitch;
      this.looping = looping;
      this.delay = delay;
      this.attenuation = attenuation;
      this.x = x;
      this.y = y;
      this.z = z;
      this.relative = relative;
   }

   public SimpleSoundInstance(ResourceLocation sound, SoundSource source, float volume, float pitch,
                              RandomSource random, boolean looping, int delay, SoundInstance.Attenuation attenuation,
                              double x, double y, double z, boolean relative) {
      super(sound, source, random);
      this.volume = volume;
      this.pitch = pitch;
      this.looping = looping;
      this.delay = delay;
      this.attenuation = attenuation;
      this.x = x;
      this.y = y;
      this.z = z;
      this.relative = relative;
   }

   public static SimpleSoundInstance forUI(SoundEvent sound, float volume) {
      return forUI(sound, volume, 1.0F);
   }

   public static SimpleSoundInstance forUI(SoundEvent sound, float volume, float pitch) {
      return new SimpleSoundInstance(sound, SoundSource.MASTER, volume, pitch, SoundInstance.createUnseededRandom(),
            false, 0, SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true);
   }

   public static SimpleSoundInstance forMusic(SoundEvent sound) {
      return new SimpleSoundInstance(sound, SoundSource.MUSIC, 1.0F, 1.0F, SoundInstance.createUnseededRandom(),
            true, 0, SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true);
   }

   public static SimpleSoundInstance forRecord(SoundEvent sound, double x, double y, double z) {
      return new SimpleSoundInstance(sound, SoundSource.RECORDS, 4.0F, 1.0F,
            SoundInstance.createUnseededRandom(), x, y, z);
   }

   public static SimpleSoundInstance forLocalAmbience(SoundEvent sound, float volume, float pitch) {
      return new SimpleSoundInstance(sound, SoundSource.AMBIENT, volume, pitch,
            SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true);
   }

   public static SimpleSoundInstance forAmbientAddition(SoundEvent sound) {
      return new SimpleSoundInstance(sound, SoundSource.AMBIENT, 1.0F, 1.0F,
            SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0.0D, 0.0D, 0.0D, true);
   }

   public static SimpleSoundInstance forAmbientMood(SoundEvent sound, RandomSource random,
                                                     double x, double y, double z) {
      return new SimpleSoundInstance(sound, SoundSource.AMBIENT, 1.0F, 1.0F, random, x, y, z);
   }
}
