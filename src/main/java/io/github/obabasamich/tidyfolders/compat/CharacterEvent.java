//? if <1.21.9 {
/*package io.github.obabasamich.tidyfolders.compat;

// Stands in for Minecraft's CharacterEvent, which came in 1.21.9 (see MouseButtonEvent).
public record CharacterEvent(int codepoint, int modifiers) {
    public String codepointAsString() {
        return Character.toString(codepoint);
    }
}
*///?}
