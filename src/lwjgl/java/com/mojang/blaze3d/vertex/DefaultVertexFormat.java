package com.mojang.blaze3d.vertex;

import java.util.Arrays;

public final class DefaultVertexFormat {
    private static VertexFormatElement element(int id, VertexFormatElement.Type type, VertexFormatElement.Usage usage, int count) {
        return new VertexFormatElement(id, type, usage, count);
    }

    private static VertexFormat format(VertexFormatElement... elements) {
        return new VertexFormat(Arrays.asList(elements));
    }

    private static final VertexFormatElement ELEMENT_POSITION = element(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.POSITION, 3);
    private static final VertexFormatElement ELEMENT_COLOR = element(1, VertexFormatElement.Type.UBYTE, VertexFormatElement.Usage.COLOR, 4);
    private static final VertexFormatElement ELEMENT_UV0 = element(2, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.UV, 2);
    private static final VertexFormatElement ELEMENT_UV1 = element(3, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2);
    private static final VertexFormatElement ELEMENT_UV2 = element(4, VertexFormatElement.Type.SHORT, VertexFormatElement.Usage.UV, 2);
    private static final VertexFormatElement ELEMENT_NORMAL = element(5, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.NORMAL, 3);
    private static final VertexFormatElement ELEMENT_PADDING = element(6, VertexFormatElement.Type.BYTE, VertexFormatElement.Usage.PADDING, 1);

    public static final VertexFormat BLOCK = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_UV0, ELEMENT_UV2, ELEMENT_NORMAL, ELEMENT_PADDING);
    public static final VertexFormat NEW_ENTITY = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_UV0, ELEMENT_UV1, ELEMENT_UV2, ELEMENT_NORMAL, ELEMENT_PADDING);
    public static final VertexFormat PARTICLE = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_COLOR, ELEMENT_UV2);
    public static final VertexFormat POSITION = format(ELEMENT_POSITION);
    public static final VertexFormat POSITION_NORMAL = format(ELEMENT_POSITION, ELEMENT_NORMAL);
    public static final VertexFormat POSITION_COLOR = format(ELEMENT_POSITION, ELEMENT_COLOR);
    public static final VertexFormat POSITION_COLOR_LIGHTMAP = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_UV1);
    public static final VertexFormat POSITION_COLOR_NORMAL = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_NORMAL, ELEMENT_PADDING);
    public static final VertexFormat POSITION_COLOR_TEX = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_UV0);
    public static final VertexFormat POSITION_COLOR_TEX_LIGHTMAP = format(ELEMENT_POSITION, ELEMENT_COLOR, ELEMENT_UV0, ELEMENT_UV1);
    public static final VertexFormat POSITION_TEX = format(ELEMENT_POSITION, ELEMENT_UV0);
    public static final VertexFormat POSITION_TEX_COLOR = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_COLOR);
    public static final VertexFormat POSITION_TEX_LIGHTMAP = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_UV1);
    public static final VertexFormat POSITION_TEX_LIGHTMAP_COLOR = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_UV1, ELEMENT_COLOR);
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_COLOR, ELEMENT_NORMAL, ELEMENT_PADDING);
    public static final VertexFormat POSITION_TEX_NORMAL = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_NORMAL, ELEMENT_PADDING);
    public static final VertexFormat BLIT_SCREEN = format(ELEMENT_POSITION, ELEMENT_UV0, ELEMENT_COLOR);

    private DefaultVertexFormat() {
    }
}
