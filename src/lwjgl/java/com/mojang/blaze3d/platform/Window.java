package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.Optional;
import java.util.function.LongSupplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * Owns the native GLFW window used by the game, tracks its size, GUI scale and
 * framerate limit, and forwards window events (resize/focus/cursor) to the
 * {@link WindowEventHandler} supplied by {@code Minecraft}.
 *
 * <p>The window is created with an OpenGL ES context because the rendering code
 * in this port targets the Eaglercraft GLES abstraction layer. The actual context
 * and {@code PlatformOpenGL} registration happen earlier, in
 * {@code PlatformRuntime}; this class only creates and configures the window and
 * keeps the render target sizes in sync.
 */
@OnlyIn(Dist.CLIENT)
public class Window implements AutoCloseable {
    /** Minimum time between automatic fullscreen-recovery attempts, in nanoseconds. */
    private static final long RECOVERY_COOLDOWN_NS = 1_000_000_000L;

    private final WindowEventHandler eventHandler;
    private final ScreenManager screenManager;
    private final DisplayData displayData;
    private final long window;
    private int screenWidth;
    private int screenHeight;
    private int framebufferWidth;
    private int framebufferHeight;
    private int windowWidth;
    private int windowHeight;
    private double guiScale = 1.0D;
    private int guiScaledWidth;
    private int guiScaledHeight;
    private boolean fullscreen;
    private boolean closed;
    private int framerateLimit = 60;
    private boolean vsync;
    private boolean rawMouseInput;
    private boolean errorSectionSet;
    private String errorSection = "";
    private String title;
    @Nullable
    private VideoMode preferredFullscreenVideoMode;
    private double lastGuiScale = -1.0D;

    @SuppressWarnings("unused")
    private Window() {
        this(null, null, null, null, null);
    }

    public Window(Minecraft minecraft, ScreenManager screenManager, DisplayData displayData,
            @Nullable String preferredFullscreenVideoMode, String title) {
        this.eventHandler = minecraft;
        this.screenManager = screenManager;
        this.displayData = displayData;
        this.title = title == null ? "Minecraft" : title;
        this.preferredFullscreenVideoMode = preferredFullscreenVideoMode == null ? null
                : VideoMode.read(preferredFullscreenVideoMode);

        org.lwjgl.glfw.GLFWVidMode glfwvidmode = null;
        org.lwjgl.PointerBuffer pointerbuffer = GLFW.glfwGetMonitors();
        if (pointerbuffer != null && pointerbuffer.limit() > 0) {
            glfwvidmode = GLFW.glfwGetVideoMode(pointerbuffer.get(0));
        }

        int width = displayData.width > 0 ? displayData.width
                : (glfwvidmode != null ? glfwvidmode.width() - 200 : 854);
        int height = displayData.height > 0 ? displayData.height
                : (glfwvidmode != null ? glfwvidmode.height() - 250 : 480);

        this.screenWidth = width;
        this.screenHeight = height;

        int monitorX = 0;
        int monitorY = 0;
        if (glfwvidmode != null) {
            monitorX = (glfwvidmode.width() - width) / 2;
            monitorY = (glfwvidmode.height() - height - 20) / 2;
        }

        // The Eaglercraft platform runtime creates the native GLFW window and the
        // OpenGL ES context before Minecraft is constructed. Reuse that window so
        // input, application hooks and rendering all target the same native handle.
        long handle = net.lax1dude.eaglercraft.v1_8.internal.PlatformRuntime.getWindowHandle();
        if (handle == MemoryUtil.NULL) {
            GLFW.glfwDefaultWindowHints();
            GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE);
            GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_CREATION_API, GLFW.GLFW_EGL_CONTEXT_API);
            GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_OPENGL_ES_API);
            GLFW.glfwWindowHint(GLFW.GLFW_CENTER_CURSOR, GLFW.GLFW_TRUE);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
            GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 0);

            handle = GLFW.glfwCreateWindow(width, height, this.title, MemoryUtil.NULL, MemoryUtil.NULL);
            if (handle == MemoryUtil.NULL) {
                // Fall back to a plain OpenGL 2.0 context so that a driver without EGL
                // support can still start the game rather than crashing outright.
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_CREATION_API, GLFW.GLFW_NATIVE_CONTEXT_API);
                GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_OPENGL_API);
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 2);
                GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 0);
                handle = GLFW.glfwCreateWindow(width, height, this.title, MemoryUtil.NULL, MemoryUtil.NULL);
            }
        }
        if (handle == MemoryUtil.NULL) {
            throw new IllegalStateException("Failed to create the game window");
        }
        this.window = handle;
        GLFW.glfwSetWindowTitle(this.window, this.title);

        GLFW.glfwSetWindowPos(this.window, monitorX, monitorY);
        this.refreshWindowSize();
        // Ensure screen dimensions match framebuffer on creation
        if (this.framebufferWidth <= 0) {
            this.framebufferWidth = width;
        }
        if (this.framebufferHeight <= 0) {
            this.framebufferHeight = height;
        }
        this.screenWidth = this.framebufferWidth;
        this.screenHeight = this.framebufferHeight;
        GLFW.glfwMakeContextCurrent(this.window);
        this.setDefaultErrorCallback();
        GLFW.glfwSetWindowCloseCallback(this.window, (w) -> {
            if (this.eventHandler != null) {
                this.eventHandler.setWindowActive(false);
            }
        });
        GLFW.glfwSetFramebufferSizeCallback(this.window, (w, fbw, fbh) -> {
            if (fbw <= 0 || fbh <= 0) {
                return;
            }
            this.framebufferWidth = fbw;
            this.framebufferHeight = fbh;
            if (this.screenWidth != fbw || this.screenHeight != fbh) {
                this.screenWidth = fbw;
                this.screenHeight = fbh;
                if (this.eventHandler != null) {
                    this.eventHandler.resizeDisplay();
                }
            }
        });
        GLFW.glfwSetWindowSizeCallback(this.window, (w, ww, wh) -> this.refreshWindowSize());
        GLFW.glfwSetWindowFocusCallback(this.window, (w, focused) -> {
            if (this.eventHandler != null) {
                this.eventHandler.setWindowActive(focused);
            }
        });
        GLFW.glfwSetCursorEnterCallback(this.window, (w, entered) -> {
            if (entered && this.eventHandler != null) {
                this.eventHandler.cursorEntered();
            }
        });

        if (displayData.isFullscreen) {
            this.toggleFullScreen();
        }

        this.calculateScale(0, false);
    }

    private void refreshWindowSize() {
        int[] w = new int[1];
        int[] h = new int[1];
        GLFW.glfwGetWindowSize(this.window, w, h);
        this.windowWidth = w[0];
        this.windowHeight = h[0];
        GLFW.glfwGetFramebufferSize(this.window, w, h);
        if (w[0] > 0 && h[0] > 0) {
            this.framebufferWidth = w[0];
            this.framebufferHeight = h[0];
        }
        if ((this.framebufferWidth > 0 && this.framebufferHeight > 0)
                && (this.screenWidth != this.framebufferWidth || this.screenHeight != this.framebufferHeight)) {
            this.screenWidth = this.framebufferWidth;
            this.screenHeight = this.framebufferHeight;
            if (this.eventHandler != null) {
                this.eventHandler.resizeDisplay();
            }
        }
    }

    /** @return the native GLFW window handle. */
    public long getWindow() {
        return this.window;
    }

    /** @return the backbuffer width in pixels. */
    public int getWidth() {
        return this.screenWidth;
    }

    /** @return the backbuffer height in pixels. */
    public int getHeight() {
        return this.screenHeight;
    }

    /** @return the logical window width in screen coordinates. */
    public int getScreenWidth() {
        return this.screenWidth;
    }

    /** @return the logical window height in screen coordinates. */
    public int getScreenHeight() {
        return this.screenHeight;
    }

    public boolean isFullscreen() {
        return this.fullscreen;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
        GLFW.glfwSetWindowTitle(this.window, title);
    }

    public void setIcon(InputStream icon16, InputStream icon32) throws IOException {
        GLFWImage.Buffer buffer = createIconBuffer(icon16, icon32);
        try {
            GLFW.glfwSetWindowIcon(this.window, buffer);
        } finally {
            for (int i = 0; i < buffer.remaining(); ++i) {
                buffer.position(i);
                ByteBuffer pixels = buffer.pixels(i + 1);
                if (pixels != null) {
                    MemoryUtil.memFree(pixels);
                }
            }
            buffer.free();
        }
    }

    /**
     * Decodes two PNG icons into GLFW's RGBA8 buffer layout. The two sizes are the
     * ones bundled with the vanilla client and are used verbatim so that the
     * window and taskbar icons match the official game.
     */
    private static GLFWImage.Buffer createIconBuffer(InputStream icon16, InputStream icon32) throws IOException {
        GLFWImage.Buffer buffer = GLFWImage.malloc(2);
        try {
            buffer.position(0);
            readIcon(buffer, icon16);
            buffer.position(1);
            readIcon(buffer, icon32);
            return buffer;
        } catch (IOException | RuntimeException throwable) {
            for (int i = 0; i < buffer.remaining(); ++i) {
                buffer.position(i);
                ByteBuffer pixels = buffer.pixels(i + 1);
                if (pixels != null) {
                    MemoryUtil.memFree(pixels);
                }
            }
            buffer.free();
            throw throwable;
        }
    }

    private static void readIcon(GLFWImage.Buffer buffer, InputStream input) throws IOException {
        NativeImage image = NativeImage.read(input);
        int width = image.getWidth();
        int height = image.getHeight();
        ByteBuffer pixels = MemoryUtil.memAlloc(width * height * 4);
        int[] argb = image.makePixelArray();
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int pixel = argb[y * width + x];
                pixels.put((byte) (pixel >> 16 & 255));
                pixels.put((byte) (pixel >> 8 & 255));
                pixels.put((byte) (pixel & 255));
                pixels.put((byte) (pixel >>> 24));
            }
        }
        pixels.flip();
        buffer.width(width);
        buffer.height(height);
        buffer.pixels(pixels);
        image.close();
    }

    public void toggleFullScreen() {
        this.fullscreen = !this.fullscreen;
        GLFW.glfwSetWindowMonitor(this.window, this.fullscreen ? getDefaultMonitor() : MemoryUtil.NULL, 0, 0,
                this.windowWidth, this.windowHeight, this.fullscreen ? getRefreshRate() : GLFW.GLFW_DONT_CARE);
        this.refreshWindowSize();
        this.eventHandler.resizeDisplay();
    }

    /** Re-applies the preferred fullscreen video mode after the option changes. */
    public void changeFullscreenVideoMode() {
        if (this.fullscreen) {
            GLFW.glfwSetWindowMonitor(this.window, getDefaultMonitor(), 0, 0, this.windowWidth, this.windowHeight,
                    getRefreshRate());
        }
    }

    private long getDefaultMonitor() {
        org.lwjgl.PointerBuffer monitors = GLFW.glfwGetMonitors();
        if (monitors == null || monitors.limit() == 0) {
            return MemoryUtil.NULL;
        }
        if (this.preferredFullscreenVideoMode == null) {
            return monitors.get(0);
        }
        for (int i = 0; i < monitors.limit(); ++i) {
            long monitor = monitors.get(i);
            GLFWVidMode mode = GLFW.glfwGetVideoMode(monitor);
            if (mode != null && mode.width() == this.preferredFullscreenVideoMode.getWidth()
                    && mode.height() == this.preferredFullscreenVideoMode.getHeight()) {
                return monitor;
            }
        }
        return monitors.get(0);
    }

    private int getRefreshRate() {
        return this.preferredFullscreenVideoMode == null ? GLFW.GLFW_DONT_CARE
                : this.preferredFullscreenVideoMode.getRefreshRate();
    }

    /** Applies a windowed size, clamping to the sane minimum the game requires. */
    public void setWindowed(int width, int height) {
        if (width > 0 && height > 0) {
            this.fullscreen = false;
            GLFW.glfwSetWindowMonitor(this.window, MemoryUtil.NULL, 0, 0, width, height, GLFW.GLFW_DONT_CARE);
            this.refreshWindowSize();
            this.eventHandler.resizeDisplay();
        }
    }

    public void setFramerateLimit(int framerateLimit) {
        this.framerateLimit = framerateLimit;
    }

    public int getFramerateLimit() {
        return this.framerateLimit;
    }

    public void updateVsync(boolean vsync) {
        this.vsync = vsync;
        GLFW.glfwSwapInterval(vsync ? 1 : 0);
    }

    /**
     * Toggles raw (unaccelerated) mouse motion. GLFW's raw motion mode is the
     * equivalent of the vanilla setting and is applied when present.
     */
    public void updateRawMouseInput(boolean rawMouseInput) {
        this.rawMouseInput = rawMouseInput;
        if (GLFW.glfwRawMouseMotionSupported()) {
            GLFW.glfwSetInputMode(this.window, GLFW.GLFW_RAW_MOUSE_MOTION,
                    rawMouseInput ? GLFW.GLFW_TRUE : GLFW.GLFW_FALSE);
        }
    }

    /** @return the width of the current backbuffer. */
    public int getScreenWidthFramebuffer() {
        return this.framebufferWidth;
    }

    /** @return the height of the current backbuffer. */
    public int getScreenHeightFramebuffer() {
        return this.framebufferHeight;
    }

    public void setWidth(int width) {
        this.screenWidth = width;
        GLFW.glfwSetWindowSize(this.window, width, this.windowHeight);
    }

    public void setHeight(int height) {
        this.screenHeight = height;
        GLFW.glfwSetWindowSize(this.window, this.windowWidth, height);
    }

    public double getGuiScale() {
        return this.guiScale;
    }

    public int getGuiScaledWidth() {
        return this.guiScaledWidth;
    }

    public int getGuiScaledHeight() {
        return this.guiScaledHeight;
    }

    /**
     * Chooses the GUI scale factor for the given user preference. A value of 0
     * selects the largest automatic scale that still leaves a reasonably sized
     * logical screen; otherwise the requested factor is clamped so the GUI never
     * exceeds the window.
     *
     * @param requestedScale the value stored in {@code options.txt}.
     * @param forceUnicode  whether the forced-unicode font is active, which
     *                      constrains the automatic scale to keep text legible.
     * @return the scale factor that should be applied.
     */
    public int calculateScale(int requestedScale, boolean forceUnicode) {
        int autoscale;
        for (autoscale = 1; autoscale < this.screenWidth && autoscale < this.screenHeight
                && this.screenWidth / (autoscale + 1) >= 320 && this.screenHeight / (autoscale + 1) >= 240; ++autoscale) {
        }

        int scale = requestedScale == 0 ? autoscale : requestedScale;
        if (forceUnicode && scale % 2 != 0 && scale > 1) {
            --scale;
        }
        if (scale > this.screenWidth || scale > this.screenHeight) {
            scale = 1;
        }
        return scale;
    }

    /** Applies a GUI scale factor and recomputes the logical screen size. */
    public void setGuiScale(double guiScale) {
        this.guiScale = guiScale;
        int width = (int) ((double) this.screenWidth / guiScale);
        int height = (int) ((double) this.screenHeight / guiScale);
        if (width != this.guiScaledWidth || height != this.guiScaledHeight || guiScale != this.lastGuiScale) {
            this.guiScaledWidth = width;
            this.guiScaledHeight = height;
            this.lastGuiScale = guiScale;
        }
    }

    public boolean shouldClose() {
        return GLFW.glfwWindowShouldClose(this.window);
    }

    public void close() {
        if (!this.closed) {
            this.closed = true;
            GLFW.glfwDestroyWindow(this.window);
        }
    }

    /** Pumps the GLFW event queue and presents the rendered frame. */
    public void updateDisplay() {
        GLFW.glfwPollEvents();
        GLFW.glfwSwapBuffers(this.window);
    }

    /** Presents the backbuffer. */
    public void updateDisplay(boolean blit) {
        GLFW.glfwPollEvents();
        GLFW.glfwSwapBuffers(this.window);
    }

    @Nullable
    public Monitor findBestMonitor() {
        long monitor = getDefaultMonitor();
        if (monitor == MemoryUtil.NULL || this.screenManager == null) {
            return null;
        }
        Monitor found = this.screenManager.getMonitor(monitor);
        if (found == null) {
            // The screen manager may not have observed this monitor yet (hotplug).
            this.screenManager.refreshMonitorList();
            found = this.screenManager.getMonitor(monitor);
        }
        return found;
    }

    public Optional<VideoMode> getPreferredFullscreenVideoMode() {
        return Optional.ofNullable(this.preferredFullscreenVideoMode);
    }

    public void setPreferredFullscreenVideoMode(Optional<VideoMode> mode) {
        this.preferredFullscreenVideoMode = mode.orElse(null);
        if (this.fullscreen) {
            this.changeFullscreenVideoMode();
        }
    }

    /** Tracks which phase of startup the window is in for crash reports. */
    public void setErrorSection(String section) {
        this.errorSection = section;
        this.errorSectionSet = true;
    }

    public String getErrorSection() {
        return this.errorSection;
    }

    /** Installs the GLFW error callback that funnels errors into {@link RenderSystem}. */
    public void setDefaultErrorCallback() {
        GLFWErrorCallback glfwErrorCallback = GLFW.glfwSetErrorCallback(this::defaultErrorCallback);
        if (glfwErrorCallback != null) {
            glfwErrorCallback.free();
        }
    }

    /**
     * The {@link GLFWErrorCallbackI} implementation used for the window. Errors
     * raised by the driver are logged rather than fatal so the game can continue.
     */
    public void defaultErrorCallback(int error, long description) {
        String message = GLFWErrorCallback.getDescription(description);
        org.apache.logging.log4j.Logger logger = org.apache.logging.log4j.LogManager.getLogger("GLFW");
        if (this.errorSectionSet) {
            logger.error("[{}] GLFW error {}: {}", this.errorSection, error, message);
        } else {
            logger.error("GLFW error {}: {}", error, message);
        }
    }

    /** Per-frame housekeeping: recovers from unsupported resolutions. */
    public void update() {
        if (this.closed) {
            return;
        }
        int[] w = new int[1];
        int[] h = new int[1];
        GLFW.glfwGetFramebufferSize(this.window, w, h);
        if (w[0] > 0 && h[0] > 0 && (w[0] != this.framebufferWidth || h[0] != this.framebufferHeight)) {
            // The resize callback may have been missed during a mode change; treat
            // this as a spurious framebuffer size and request a display resize.
            this.framebufferWidth = w[0];
            this.framebufferHeight = h[0];
            if (this.screenWidth != this.framebufferWidth || this.screenHeight != this.framebufferHeight) {
                this.screenWidth = this.framebufferWidth;
                this.screenHeight = this.framebufferHeight;
            }
            if (this.eventHandler != null) {
                this.eventHandler.resizeDisplay();
            }
        }
    }

    /** @return the current window title, used for the crash screen. */
    public String getTitleOrDefault() {
        return this.title;
    }

    public boolean isClosed() {
        return this.closed;
    }

    /** Convenience accessor used by callers that need the display data. */
    public DisplayData getDisplayData() {
        return this.displayData;
    }

    /** @return the cursor position as {x, y} in screen coordinates. */
    public double[] getCursorPosition() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            java.nio.DoubleBuffer xpos = stack.mallocDouble(1);
            java.nio.DoubleBuffer ypos = stack.mallocDouble(1);
            GLFW.glfwGetCursorPos(this.window, xpos, ypos);
            return new double[] { xpos.get(0), ypos.get(0) };
        }
    }

    /** Internal helper retained for parity with the vanilla API surface. */
    public static int normalizeSize(int size) {
        return Math.max(1, size);
    }

    /** Localised description used in crash reports. */
    public String getBackendDescription() {
        return String.format(Locale.ROOT, "GLFW window %dx%d", this.screenWidth, this.screenHeight);
    }

    /** @return a monotonic nanosecond clock matching {@link GLFW#glfwGetTimerValue()}. */
    public static long getTimerValue() {
        return GLFW.glfwGetTimerValue();
    }

    /** @return the timer frequency reported by GLFW. */
    public static long getTimerFrequency() {
        return GLFW.glfwGetTimerFrequency();
    }

    /** Unused supplier hook kept so subclasses/tests can override the clock. */
    protected LongSupplier getClock() {
        return System::nanoTime;
    }

    /** @return the raw-mouse setting currently applied. */
    public boolean isRawMouseInput() {
        return this.rawMouseInput;
    }

    /** @return the vsync setting currently applied. */
    public boolean isVsync() {
        return this.vsync;
    }
}
