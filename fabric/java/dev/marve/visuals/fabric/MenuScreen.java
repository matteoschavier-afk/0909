package dev.marve.visuals.fabric;

import dev.marve.visuals.gui.ClickGui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
    private final ClickGui gui;
    MenuScreen(ClickGui gui) { super(Component.literal("Marve")); this.gui = gui; gui.open(); }

    @Override public void render(GuiGraphics g, int mx, int my, float d) {
        gui.render(new GuiCanvas(g, true), mx, my);
        if (gui.isClosed()) minecraft.setScreen(null);
    }
    @Override public boolean mouseClicked(double x, double y, int b) { gui.mouseDown((int) x, (int) y, b); return true; }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { gui.mouseDrag((int) x); return true; }
    @Override public boolean mouseReleased(double x, double y, int b) { gui.mouseUp(); return true; }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { gui.scroll(v); return true; }
    @Override public boolean charTyped(char c, int mods) { gui.charTyped(c); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) { gui.keyPressed(key); return true; }
    @Override public boolean isPauseScreen() { return false; }
}
