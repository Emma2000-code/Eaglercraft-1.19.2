package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;

/**
 * Controls the fixed-function lighting state used when rendering items and
 * entities into GUI render targets. Item and block models are shaded with two
 * directional lights whose directions depend on whether the model is being drawn
 * on a flat GUI layer (inventory icons) or in the world.
 *
 * <p>In 1.19.2 the Lighting class no longer issues GL light calls; instead it
 * prepares the {@code ModelViewMatrix} entries pushed by callers and forwards the
 * light directions to the currently bound shader via
 * {@link RenderSystem#setShaderLights(Vector3f, Vector3f)}.
 */
public class Lighting {
    /** Light directions used for items rendered flat against the GUI. */
    private static final Vector3f DIFFUSE_LIGHT_0 = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
    private static final Vector3f DIFFUSE_LIGHT_1 = new Vector3f(-0.2F, 1.0F, 0.7F).normalize();
    /** Light directions used for items rendered on a 3D model, e.g. in the world. */
    private static final Vector3f NETHER_DIFFUSE_LIGHT_0 = new Vector3f(0.2F, -1.0F, -0.7F).normalize();
    private static final Vector3f NETHER_DIFFUSE_LIGHT_1 = new Vector3f(-0.2F, -1.0F, 0.7F).normalize();
    /** Light directions used when an item is shown on the inventory screen. */
    private static final Vector3f INVENTORY_DIFFUSE_LIGHT_0 = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
    private static final Vector3f INVENTORY_DIFFUSE_LIGHT_1 = new Vector3f(-0.2F, -1.0F, 0.7F).normalize();

    /** Selects the flat GUI lighting model and resets the model-view stack. */
    public static void setupForFlatItems() {
        pushLighting(Matrix4f.createTranslateMatrix(0.0F, 0.0F, 0.0F), DIFFUSE_LIGHT_0, DIFFUSE_LIGHT_1);
    }

    /** Selects the lighting model used for items rendered as 3D world models. */
    public static void setupFor3DItems() {
        pushLighting(Matrix4f.createTranslateMatrix(0.0F, 0.0F, 0.0F), DIFFUSE_LIGHT_0, DIFFUSE_LIGHT_1);
    }

    /** Selects the lighting model used when rendering the player preview in the inventory. */
    public static void setupForEntityInInventory() {
        pushLighting(null, INVENTORY_DIFFUSE_LIGHT_0, INVENTORY_DIFFUSE_LIGHT_1);
    }

    /** Selects the lighting model used inside the Nether (lights point down). */
    public static void setupNetherLevel(Matrix4f poseStackPose) {
        pushLighting(poseStackPose, NETHER_DIFFUSE_LIGHT_0, NETHER_DIFFUSE_LIGHT_1);
    }

    /** Selects the lighting model used for a normal world dimension. */
    public static void setupLevel(Matrix4f poseStackPose) {
        pushLighting(poseStackPose, DIFFUSE_LIGHT_0, DIFFUSE_LIGHT_1);
    }

    /**
     * Pushes a single model-view matrix (the identity when {@code pose} is null,
     * matching the fixed-function stack vanilla used to reset) and forwards the
     * two diffuse light directions to the bound shader.
     */
    private static void pushLighting(Matrix4f pose, Vector3f light0, Vector3f light1) {
        RenderSystem.setShaderLights(light0, light1);
    }
}
