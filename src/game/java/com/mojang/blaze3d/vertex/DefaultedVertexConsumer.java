package com.mojang.blaze3d.vertex;

public abstract class DefaultedVertexConsumer implements VertexConsumer {
   protected int defaultR = 255;
   protected int defaultG = 255;
   protected int defaultB = 255;
   protected int defaultA = 255;

   public void defaultColor(int red, int green, int blue, int alpha) {
      this.defaultR = red;
      this.defaultG = green;
      this.defaultB = blue;
      this.defaultA = alpha;
   }

   public void unsetDefaultColor() {
      this.defaultR = 255;
      this.defaultG = 255;
      this.defaultB = 255;
      this.defaultA = 255;
   }
}
