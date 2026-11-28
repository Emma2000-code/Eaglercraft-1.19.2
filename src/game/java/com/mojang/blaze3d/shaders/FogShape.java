package com.mojang.blaze3d.shaders;

/** Fog distance function encoded in Minecraft 1.19 shader uniforms. */
public enum FogShape {
    SPHERE(0),
    CYLINDER(1);

    private final int index;

    FogShape(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }
}
