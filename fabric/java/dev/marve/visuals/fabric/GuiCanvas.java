package dev.marve.visuals.fabric;

import dev.marve.visuals.api.Canvas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

record GuiCanvas(GuiGraphics g, boolean menu) implements Canvas {
    private Component styled(String s, String font) {
        ResourceLocation id = menu ? ResourceLocation.fromNamespaceAndPath("marve", font) : ResourceLocation.withDefaultNamespace("default");
        return Component.literal(s).withStyle(st -> st.withFont(id));
    }
    private void draw(String s, String font, int x, int y, int argb) {
        if ((argb >>> 24) >= 4) g.drawString(Minecraft.getInstance().font, styled(s, font), x, y, argb, false);
    }
    public int width() { return g.guiWidth(); }
    public int height() { return g.guiHeight(); }
    public int textWidth(String s) { return Minecraft.getInstance().font.width(styled(s, "ui")); }
    public void text(String s, int x, int y, int argb) { draw(s, "ui", x, y, argb); }
    @Override public void bold(String s, int x, int y, int argb) { draw(s, "bold", x, y, argb); }
    @Override public void small(String s, int x, int y, int argb) { draw(s, "small", x, y, argb); }
    @Override public int smallWidth(String s) { return Minecraft.getInstance().font.width(styled(s, "small")); }
    @Override public void clip(int x1, int y1, int x2, int y2) { g.enableScissor(x1, y1, x2, y2); }
    @Override public void unclip() { g.disableScissor(); }
    public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
}
