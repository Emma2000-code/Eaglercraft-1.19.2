package com.mojang.blaze3d.platform;

import java.util.HashMap;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

/**
 * Owns one {@link Monitor} instance per native GLFW monitor handle and keeps the
 * mode lists up to date when the display configuration changes. Created once by
 * {@code VirtualScreen} and shut down when the game exits.
 */
public final class ScreenManager implements AutoCloseable {
    /** Factory used to wrap a native monitor handle in a {@link Monitor}. */
    @FunctionalInterface
    public interface MonitorFactory {
        Monitor create(long handle);
    }

    private final MonitorFactory monitorFactory;
    private final Map<Long, Monitor> monitors = new HashMap<>();

    public ScreenManager(MonitorFactory monitorFactory) {
        this.monitorFactory = monitorFactory;
        this.refreshMonitorList();
    }

    /**
     * Re-queries GLFW for the connected monitors, creating entries for new ones and
     * refreshing the mode list of existing ones. Called on init and whenever the
     * display configuration changes.
     */
    public void refreshMonitorList() {
        org.lwjgl.PointerBuffer pointerbuffer = GLFW.glfwGetMonitors();
        if (pointerbuffer != null) {
            for (int i = 0; i < pointerbuffer.limit(); ++i) {
                long handle = pointerbuffer.get(i);
                Monitor monitor = this.monitors.get(handle);
                if (monitor == null) {
                    monitor = this.monitorFactory.create(handle);
                    this.monitors.put(handle, monitor);
                } else {
                    monitor.refreshVideoModes();
                }
            }
        }

        java.util.Set<Long> handles = new java.util.HashSet<>();
        if (pointerbuffer != null) {
            for (int i = 0; i < pointerbuffer.limit(); ++i) {
                handles.add(pointerbuffer.get(i));
            }
        }
        this.monitors.keySet().retainAll(handles);
    }

    /** @return the {@link Monitor} wrapping the supplied native handle, or null. */
    public Monitor getMonitor(long handle) {
        return this.monitors.get(handle);
    }

    /** @return the {@link Monitor} for one of the currently connected displays. */
    public Monitor getMonitor(int index) {
        for (Monitor monitor : this.monitors.values()) {
            if (index-- == 0) {
                return monitor;
            }
        }
        return null;
    }

    public int getMonitorCount() {
        return this.monitors.size();
    }

    @Override
    public void close() {
        this.monitors.clear();
    }

    public void shutdown() {
        this.close();
    }
}
