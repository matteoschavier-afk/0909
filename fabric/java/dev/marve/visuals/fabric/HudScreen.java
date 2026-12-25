package dev.marve.visuals.fabric;

import dev.marve.visuals.gui.HudEditor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class HudScreen extends Screen {
    private final HudEditor editor;
    HudScreen(HudEditor editor) { super(Component.literal("HUD")); this.editor = editor; }

    @Override public void render(GuiGraphics g, int mx, int my, float d) { editor.render(new GuiCanvas(g, false), mx, my); }
    @Override public boolean mouseClicked(double x, double y, int b) { editor.mouseDown((int) x, (int) y, b); return true; }
    @Override public boolean mouseReleased(double x, double y, int b) { editor.mouseUp(); return true; }
    @Override public void removed() { editor.close(); }
    @Override public boolean isPauseScreen() { return false; }
}
