package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;

public class SimplexNoise {
   private static final double SQRT_3 = Math.sqrt(3.0D);
   private static final double F2 = 0.5D * (SQRT_3 - 1.0D);
   private static final double G2 = (3.0D - SQRT_3) / 6.0D;
   protected static final int[][] GRADIENT = new int[][] {
      {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0},
      {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1},
      {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1},
      {1, 1, 0}, {-1, 1, 0}, {0, -1, 1}, {0, -1, -1}
   };
   private final int[] p = new int[256];
   public final double xo;
   public final double yo;
   public final double zo;

   public SimplexNoise(RandomSource random) {
      this.xo = random.nextDouble() * 256.0D;
      this.yo = random.nextDouble() * 256.0D;
      this.zo = random.nextDouble() * 256.0D;
      for (int i = 0; i < this.p.length; ++i) {
         this.p[i] = i;
      }
      for (int i = 0; i < this.p.length; ++i) {
         int j = random.nextInt(256 - i);
         int value = this.p[i];
         this.p[i] = this.p[i + j];
         this.p[i + j] = value;
      }
   }

   public double noise2(double x, double y) {
      return this.getValue(x, y);
   }

   public double noise3(double x, double y, double z) {
      return this.getValue(x, y, z);
   }

   private int p(int index) {
      return this.p[index & 255];
   }

   protected static double dot(int[] gradient, double x, double y, double z) {
      return gradient[0] * x + gradient[1] * y + gradient[2] * z;
   }

   public double getValue(double x, double y) {
      x += this.xo;
      y += this.yo;
      double skew = (x + y) * F2;
      int i = Mth.floor(x + skew);
      int j = Mth.floor(y + skew);
      double unskew = (i + j) * G2;
      double x0 = x - (i - unskew);
      double y0 = y - (j - unskew);
      int i1 = x0 > y0 ? 1 : 0;
      int j1 = x0 > y0 ? 0 : 1;
      double x1 = x0 - i1 + G2;
      double y1 = y0 - j1 + G2;
      double x2 = x0 - 1.0D + 2.0D * G2;
      double y2 = y0 - 1.0D + 2.0D * G2;
      int ii = i & 255;
      int jj = j & 255;
      double n0 = corner2D(this.p(ii + this.p(jj)) & 15, x0, y0);
      double n1 = corner2D(this.p(ii + i1 + this.p(jj + j1)) & 15, x1, y1);
      double n2 = corner2D(this.p(ii + 1 + this.p(jj + 1)) & 15, x2, y2);
      return 70.0D * (n0 + n1 + n2);
   }

   private static double corner2D(int gradient, double x, double y) {
      double attenuation = 0.5D - x * x - y * y;
      if (attenuation < 0.0D) return 0.0D;
      attenuation *= attenuation;
      return attenuation * attenuation * dot(GRADIENT[gradient], x, y, 0.0D);
   }

   public double getValue(double x, double y, double z) {
      x += this.xo;
      y += this.yo;
      z += this.zo;
      double skew = (x + y + z) / 3.0D;
      int i = Mth.floor(x + skew);
      int j = Mth.floor(y + skew);
      int k = Mth.floor(z + skew);
      double unskew = (i + j + k) / 6.0D;
      double x0 = x - (i - unskew);
      double y0 = y - (j - unskew);
      double z0 = z - (k - unskew);
      int i1, j1, k1, i2, j2, k2;
      if (x0 >= y0) {
         if (y0 >= z0) { i1=1; j1=0; k1=0; i2=1; j2=1; k2=0; }
         else if (x0 >= z0) { i1=1; j1=0; k1=0; i2=1; j2=0; k2=1; }
         else { i1=0; j1=0; k1=1; i2=1; j2=0; k2=1; }
      } else {
         if (y0 < z0) { i1=0; j1=0; k1=1; i2=0; j2=1; k2=1; }
         else if (x0 < z0) { i1=0; j1=1; k1=0; i2=0; j2=1; k2=1; }
         else { i1=0; j1=1; k1=0; i2=1; j2=1; k2=0; }
      }
      double x1 = x0 - i1 + 1.0D / 6.0D;
      double y1 = y0 - j1 + 1.0D / 6.0D;
      double z1 = z0 - k1 + 1.0D / 6.0D;
      double x2 = x0 - i2 + 1.0D / 3.0D;
      double y2 = y0 - j2 + 1.0D / 3.0D;
      double z2 = z0 - k2 + 1.0D / 3.0D;
      double x3 = x0 - 0.5D;
      double y3 = y0 - 0.5D;
      double z3 = z0 - 0.5D;
      int ii = i & 255, jj = j & 255, kk = k & 255;
      int g0 = this.p(ii + this.p(jj + this.p(kk))) & 15;
      int g1 = this.p(ii + i1 + this.p(jj + j1 + this.p(kk + k1))) & 15;
      int g2 = this.p(ii + i2 + this.p(jj + j2 + this.p(kk + k2))) & 15;
      int g3 = this.p(ii + 1 + this.p(jj + 1 + this.p(kk + 1))) & 15;
      return 32.0D * (corner3D(g0, x0, y0, z0) + corner3D(g1, x1, y1, z1)
            + corner3D(g2, x2, y2, z2) + corner3D(g3, x3, y3, z3));
   }

   private static double corner3D(int gradient, double x, double y, double z) {
      double attenuation = 0.6D - x * x - y * y - z * z;
      if (attenuation < 0.0D) return 0.0D;
      attenuation *= attenuation;
      return attenuation * attenuation * dot(GRADIENT[gradient], x, y, z);
   }

   public static SimplexNoise create(RandomSource random) {
      return new SimplexNoise(random);
   }
}
