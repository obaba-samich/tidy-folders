//? if <1.21.9 {
/*package io.github.obabasamich.tidyfolders.compat;

import org.lwjgl.glfw.GLFW;

// Stands in for Minecraft's KeyEvent, which came in 1.21.9 (see MouseButtonEvent). Key codes before
// 26.1 are GLFW's.
public record KeyEvent(int key, int scancode, int modifiers) {
    public boolean hasShiftDown() {
        return (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
    }

    public boolean isEscape() {
        return key == GLFW.GLFW_KEY_ESCAPE;
    }

    public boolean isSelection() {
        return key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_KP_ENTER;
    }

    public boolean isConfirmation() {
        return key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
    }

    public boolean isUp() {
        return key == GLFW.GLFW_KEY_UP;
    }

    public boolean isDown() {
        return key == GLFW.GLFW_KEY_DOWN;
    }
}
*///?}
