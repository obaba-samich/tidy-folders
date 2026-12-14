plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.minecraftforge.gradle") version "7.0.17" apply false
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    // //? if fabric, //? if neoforge, //? if forge
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")

    // The source is written for 26.3; these turn names back for older versions and forward for newer ones
    replacements.string(current.parsed >= "26.1") {
        // Overlapping renames don't combine, so the screen render signatures are spelled out whole
        replace("void render(GuiGraphics graphics", "void extractRenderState(GuiGraphicsExtractor graphics")
        replace("void render(GuiGraphics context", "void extractRenderState(GuiGraphicsExtractor context")
        replace("GuiGraphics;", "GuiGraphicsExtractor;")
        replace("GuiGraphics graphics", "GuiGraphicsExtractor graphics")
        replace("GuiGraphics context", "GuiGraphicsExtractor context")
        replace("graphics.drawString(", "graphics.text(")
        replace("graphics.drawCenteredString(", "graphics.centeredText(")
        replace(".renderOutline(", ".outline(")
        replace("context.drawString(", "context.text(")
        replace("context.drawCenteredString(", "context.centeredText(")
        replace(".render(context", ".extractRenderState(context")
        replace(".render(graphics", ".extractRenderState(graphics")
        replace("void renderContent(", "void extractContent(")
        replace("\"renderContent\"", "\"extractContent\"")
    }
    replacements.string(current.parsed >= "26.2") {
        replace("minecraft.setScreen(", "minecraft.gui.setScreen(")
        replace("getInstance().setScreen(", "getInstance().gui.setScreen(")
        replace("minecraft.screen;", "minecraft.gui.screen();")
        replace("getInstance().screen", "getInstance().gui.screen()")
        replace("minecraft.getToastManager()", "minecraft.gui.toastManager()")
        replace("getInstance().getToastManager()", "getInstance().gui.toastManager()")
    }
    replacements.string(current.parsed >= "26.4") {
        replace("forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F)", "forUI(SoundEvents.UI_BUTTON_CLICK)")
        replace("import net.minecraft.client.renderer.RenderPipelines;", "import net.minecraft.client.gui.GuiPipeline;")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
}
