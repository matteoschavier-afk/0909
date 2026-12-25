package dev.marve.visuals.fabric;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.marve.visuals.api.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Zeichnet kamerarelative Geometrie; die Kameradrehung steckt in diesem Render-Abschnitt bereits in der ModelView-Matrix. */
final class WorldScene implements Scene3D {
    private static final String[] FONTS = {"default", "uniform", "alt", "illageralt"};

    static Component styled(String s, int font) {
        ResourceLocation id = ResourceLocation.withDefaultNamespace(FONTS[Math.floorMod(font, FONTS.length)]);
        return Component.literal(s).withStyle(st -> st.withFont(id));
    }

    @Override public void triangles(float[] xyz, int[] argb, int vertices, boolean additive) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < vertices; i++) b.addVertex(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]).setColor(argb[i]);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
            additive ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    @Override public void text(TextCmd t) {
        Font font = Minecraft.getInstance().font;
        Component text = styled(t.text(), t.font());
        PoseStack p = new PoseStack();
        p.translate(t.x(), t.y(), t.z());
        p.mulPose(Axis.YP.rotationDegrees(-t.yaw()));
        p.mulPose(Axis.XP.rotationDegrees(t.pitch()));
        p.scale(-t.scale(), -t.scale(), t.scale());
        p.translate(t.dx(), t.dy(), t.dz());
        p.mulPose(Axis.YP.rotationDegrees(t.rotY()));
        p.scale(t.wordScale(), t.wordScale(), t.wordScale());
        MultiBufferSource.BufferSource buf = Minecraft.getInstance().renderBuffers().bufferSource();
        font.drawInBatch(text, -font.width(text) / 2f, -4f, t.argb(), t.shadow(), p.last().pose(), buf,
            t.seeThrough() ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, 0, 0xF000F0);
        buf.endBatch();
    }
}
