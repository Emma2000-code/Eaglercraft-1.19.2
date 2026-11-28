package com.mojang.blaze3d.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import javax.annotation.Nullable;

public interface GlyphProvider extends AutoCloseable {
   @Nullable
   GlyphInfo getGlyph(int codepoint);

   IntSet getSupportedGlyphs();

   @Override
   default void close() {
   }
}
