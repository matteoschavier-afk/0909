package dev.marve.visuals.fabric;

import com.mojang.brigadier.arguments.StringArgumentType;
import dev.marve.visuals.api.*;
import dev.marve.visuals.core.Marve;
import dev.marve.visuals.gui.*;
import java.nio.file.Path;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import dev.marve.visuals.modules.KillEffectsModule;
import org.lwjgl.glfw.GLFW;

public final class MarveFabric implements ClientModInitializer, Platform {
    public static Marve marve;
    private final Minecraft mc = Minecraft.getInstance();
    private ClickGui gui;
    private LivingEntity target;
    private long targetAt;

    private void checkKill(Minecraft client) {
        if (target == null) return;
        if (client.level == null || target.level() != client.level || System.currentTimeMillis() - targetAt > 5000) target = null;
        else if (target.isDeadOrDying()) {
            KillEffectsModule k = marve.modules.get(KillEffectsModule.class);
            if (k.isEnabled()) k.burst(target.getX(), target.getY(), target.getZ());
            target = null;
        }
    }

    @Override public int[] targetBlock() {
        if (mc.level == null || !(mc.hitResult instanceof BlockHitResult h) || h.getType() != HitResult.Type.BLOCK) return null;
        var p = h.getBlockPos();
        return new int[]{p.getX(), p.getY(), p.getZ()};
    }

    public void log(String m) { System.out.println("[Marve] " + m); }
    public void chat(String m) { mc.execute(() -> { if (mc.player != null) mc.player.displayClientMessage(Component.literal(m), false); }); }
    public Path configDir() { return FabricLoader.getInstance().getConfigDir(); }
    public void openUrl(String url) { Util.getPlatform().openUri(url); }
    public int textWidth(String s, int font) { return mc.font.width(WorldScene.styled(s, font)); }
    public int fps() { return mc.getFps(); }
    public Input input() {
        var o = mc.options;
        return new Input() {
            public boolean forward() { return o.keyUp.isDown(); }
            public boolean left() { return o.keyLeft.isDown(); }
            public boolean back() { return o.keyDown.isDown(); }
            public boolean right() { return o.keyRight.isDown(); }
            public boolean attack() { return o.keyAttack.isDown(); }
            public boolean use() { return o.keyUse.isDown(); }
            public boolean jump() { return o.keyJump.isDown(); }
        };
    }

    private static PlayerView view(Player p, boolean self, float partial) {
        var v = p.getPosition(partial);
        return new PlayerView(self, p.isInvisible(), v.x, v.y, v.z, p.getBbHeight());
    }

    @Override public void onInitializeClient() {
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("Marve Menu", GLFW.GLFW_KEY_F6, "Marve"));
        KeyMapping hud = KeyBindingHelper.registerKeyBinding(new KeyMapping("Marve HUD Editor", GLFW.GLFW_KEY_H, "Marve"));

        // Erst nach dem Start: vorher sind Schriftarten noch nicht geladen
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> marve = new Marve(this));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { if (marve != null) marve.shutdown(); });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (marve == null) return;
            while (menu.consumeClick()) {
                if (gui == null) gui = new ClickGui(marve);
                client.setScreen(new MenuScreen(gui));
            }
            checkKill(client);
            while (hud.consumeClick()) client.setScreen(new HudScreen(new HudEditor(marve)));
            if (!client.isPaused()) marve.tick(new TickCtx(client.player == null ? null : view(client.player, true, 1f)));
        });
        HudRenderCallback.EVENT.register((g, delta) -> { if (marve != null && !mc.options.hideGui) marve.hud(new GuiCanvas(g, false)); });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
            if (marve == null || ctx.world() == null) return;
            float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
            var cam = ctx.camera();
            List<PlayerView> players = new ArrayList<>();
            for (Player p : ctx.world().players()) players.add(view(p, p == mc.player, partial));
            var pos = cam.getPosition();
            marve.world(new WorldScene(), new Frame(pos.x, pos.y, pos.z, cam.getYRot(), cam.getXRot(), partial, cam.isDetached(), players));
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide && entity instanceof LivingEntity living) { target = living; targetAt = System.currentTimeMillis(); }
            if (world.isClientSide && marve != null) marve.attack(entity.getX(), entity.getY(), entity.getZ(), entity.getBbHeight());
            return InteractionResult.PASS;
        });
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> d.register(
            ClientCommandManager.literal("marve")
                .executes(c -> { if (marve != null) marve.command(new String[0]); return 1; })
                .then(ClientCommandManager.argument("args", StringArgumentType.greedyString()).executes(c -> {
                    if (marve != null) marve.command(StringArgumentType.getString(c, "args").trim().split("\\s+"));
                    return 1;
                }))));
    }
}
