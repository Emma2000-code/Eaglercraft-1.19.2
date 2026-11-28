package com.mojang.blaze3d.font;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.function.Function;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.providers.GlyphProviderBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Font provider for explicitly configured advance-only glyphs. */
@OnlyIn(Dist.CLIENT)
public final class SpaceProvider implements GlyphProvider {
    private final Int2FloatOpenHashMap advances;
    private final IntSet supported;
    private final NativeImage transparentPixel = new NativeImage(NativeImage.Format.ALPHA, 1, 1, false);

    private SpaceProvider(Int2FloatOpenHashMap advances) {
        this.advances = advances;
        this.supported = new IntOpenHashSet(advances.keySet());
    }

    public static GlyphProviderBuilder builderFromJson(JsonObject json) {
        JsonObject definitions = GsonHelper.getAsJsonObject(json, "advances");
        Int2FloatOpenHashMap advances = new Int2FloatOpenHashMap();
        for (String key : definitions.keySet()) {
            try {
                int codepoint = Integer.parseInt(key);
                float advance = GsonHelper.convertToFloat(definitions.get(key), "advances." + key);
                if (!Character.isValidCodePoint(codepoint) || !Float.isFinite(advance) || advance < 0.0F) {
                    throw new JsonParseException("Invalid space glyph definition: " + key + "=" + advance);
                }
                advances.put(codepoint, advance);
            } catch (NumberFormatException exception) {
                throw new JsonParseException("Invalid codepoint in space glyph definition: " + key, exception);
            }
        }
        return (ResourceManager ignored) -> new SpaceProvider(advances);
    }

    @Override
    public GlyphInfo getGlyph(int codepoint) {
        if (!this.advances.containsKey(codepoint)) return null;
        float advance = this.advances.get(codepoint);
        return new GlyphInfo() {
            @Override public float getAdvance() { return advance; }
            @Override
            public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> stitch) {
                return stitch.apply(new SheetGlyphInfo() {
                    @Override public int getPixelWidth() { return 1; }
                    @Override public int getPixelHeight() { return 1; }
                    @Override public void upload(int x, int y) { SpaceProvider.this.transparentPixel.upload(0, x, y, false); }
                    @Override public boolean isColored() { return false; }
                    @Override public float getOversample() { return 1.0F; }
                    @Override public float getRight() { return 0.0F; }
                    @Override public float getDown() { return 0.0F; }
                });
            }
        };
    }

    @Override public IntSet getSupportedGlyphs() { return this.supported; }

    @Override public void close() { this.transparentPixel.close(); }
}
