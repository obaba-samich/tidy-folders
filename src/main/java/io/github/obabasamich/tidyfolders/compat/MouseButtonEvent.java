//? if <1.21.9 {
/*package io.github.obabasamich.tidyfolders.compat;

// Stands in for Minecraft's MouseButtonEvent, which came in 1.21.9. Only used when building for older
// versions, where Stonecutter points the imports here and turns the handlers back into their old signatures.
public record MouseButtonEvent(double x, double y, int button) {
    public boolean hasShiftDown() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }
}
*///?}
