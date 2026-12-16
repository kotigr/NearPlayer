package ru.kotigr.nearplayer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;

public final class NearPlayerClient implements ClientModInitializer {
    private static final int PANEL = 0xD91B1B32;
    private static final int PANEL_INNER = 0xA5262945;
    private static final int BORDER = 0x887D75D8;
    private static final int ACCENT = 0xFFAA91FF;
    private static final int MUTED = 0xFFB8B5D0;
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nearplayer", "general"));

    private static boolean listOpen = true;
    private static boolean settingsOpen;
    private static boolean arrowsEnabled = true;
    private static double radius = 128.0;
    private static KeyMapping toggleList;
    private static KeyMapping toggleSettings;
    private static KeyMapping radiusDown;
    private static KeyMapping radiusUp;
    private static KeyMapping toggleArrows;

    @Override
    public void onInitializeClient() {
        toggleList = key("key.nearplayer.toggle_list", GLFW.GLFW_KEY_M);
        toggleSettings = key("key.nearplayer.settings", GLFW.GLFW_KEY_H);
        radiusDown = key("key.nearplayer.radius_down", GLFW.GLFW_KEY_LEFT_BRACKET);
        radiusUp = key("key.nearplayer.radius_up", GLFW.GLFW_KEY_RIGHT_BRACKET);
        toggleArrows = key("key.nearplayer.toggle_arrows", GLFW.GLFW_KEY_N);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleList.consumeClick()) listOpen = !listOpen;
            while (toggleSettings.consumeClick()) settingsOpen = !settingsOpen;
            while (radiusDown.consumeClick()) radius = Math.max(16, radius - 16);
            while (radiusUp.consumeClick()) radius = Math.min(256, radius + 16);
            while (toggleArrows.consumeClick()) arrowsEnabled = !arrowsEnabled;
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nearplayer", "nearby_players"),
                NearPlayerClient::renderHud
        );
    }

    private static KeyMapping key(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(
                translationKey, InputConstants.Type.KEYSYM, keyCode, CATEGORY));
    }

    private static void renderHud(GuiGraphics g, net.minecraft.client.DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        List<AbstractClientPlayer> players = mc.level.players().stream()
                .filter(p -> p != mc.player && !p.isSpectator() && p.isAlive())
                .filter(p -> mc.player.distanceTo(p) <= radius)
                .sorted(Comparator.comparingDouble(p -> mc.player.distanceTo(p)))
                .limit(8).toList();

        if (listOpen) drawPlayerPanel(g, mc, players);
        if (settingsOpen) drawSettingsPanel(g, mc);
        if (arrowsEnabled) drawPlayerMarkers(g, mc, delta, players);
    }

    private static void drawPlayerPanel(GuiGraphics g, Minecraft mc, List<AbstractClientPlayer> players) {
        int x = 14, y = 16, w = 220;
        int h = 43 + players.size() * 27;
        drawPanel(g, x, y, w, h);
        g.drawString(mc.font, "✦  NEAR PLAYER", x + 13, y + 10, 0xFFF7F2FF, false);
        g.drawString(mc.font, players.size() + " рядом", x + w - 61, y + 11, ACCENT, false);
        g.fill(x + 12, y + 29, x + w - 12, y + 30, 0x557E78A8);

        int rowY = y + 37;
        if (players.isEmpty()) {
            g.drawString(mc.font, "Поблизости никого нет", x + 13, rowY + 5, MUTED, false);
            return;
        }

        for (int i = 0; i < players.size(); i++) {
            AbstractClientPlayer p = players.get(i);
            int rowTop = rowY + i * 27;
            g.fill(x + 8, rowTop, x + w - 8, rowTop + 23,
                    i == 0 ? 0x8B514777 : PANEL_INNER);
            if (i == 0) g.fill(x + 8, rowTop + 3, x + 10, rowTop + 20, ACCENT);
            g.drawString(mc.font, trim(mc, p.getName().getString(), 132),
                    x + 16, rowTop + 7, 0xFFF2EEFF, false);
            String dist = String.format(java.util.Locale.ROOT, "%.0fm", mc.player.distanceTo(p));
            g.drawString(mc.font, dist, x + w - 43, rowTop + 7, MUTED, false);
        }
    }

    private static void drawSettingsPanel(GuiGraphics g, Minecraft mc) {
        int x = 246, y = 16, w = 190, h = 126;
        drawPanel(g, x, y, w, h);
        g.drawString(mc.font, "НАСТРОЙКИ", x + 13, y + 11, 0xFFF7F2FF, false);
        g.fill(x + 12, y + 29, x + w - 12, y + 30, 0x557E78A8);

        g.drawString(mc.font, "Радиус", x + 13, y + 41, MUTED, false);
        g.drawString(mc.font, (int) radius + " блоков", x + w - 75, y + 41, ACCENT, false);
        int bx = x + 13, by = y + 62, bw = w - 26;
        g.fill(bx, by, bx + bw, by + 4, 0xFF48445F);
        g.fill(bx, by, bx + (int) (bw * (radius / 256.0)), by + 4, ACCENT);
        g.drawString(mc.font, "[  уменьшить", x + 13, y + 77, MUTED, false);
        g.drawString(mc.font, "увеличить  ]", x + 99, y + 77, MUTED, false);
        g.drawString(mc.font, "Стрелки", x + 13, y + 101, MUTED, false);
        g.drawString(mc.font, arrowsEnabled ? "ВКЛ  N" : "ВЫКЛ  N",
                x + w - 63, y + 101, arrowsEnabled ? 0xFF79E0BE : 0xFFFF9AAB, false);
    }

    private static void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        // Layered square-corner fills keep the HUD compatible with GuiGraphics on 1.21.11.
        g.fill(x - 3, y - 3, x + w + 3, y + h + 3, 0x303D2F70);
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, BORDER);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0x665B5687);
        g.fill(x, y + 3, x + 1, y + h - 3, BORDER);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, BORDER);
    }

    private static void drawPlayerMarkers(GuiGraphics g, Minecraft mc,
                                          net.minecraft.client.DeltaTracker delta,
                                          List<AbstractClientPlayer> players) {
        Camera camera = mc.gameRenderer.getMainCamera();
        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        Quaternionf viewRotation = camera.rotation().conjugate(new Quaternionf());
        int screenW = g.guiWidth();
        int screenH = g.guiHeight();
        int centerX = screenW / 2;
        int centerY = screenH / 2;

        for (AbstractClientPlayer player : players) {
            var pos = player.getPosition(partialTick).add(0, player.getBbHeight() + 0.35, 0);
            var relative = pos.subtract(camera.position());
            Vector4f clip = new Vector4f((float) relative.x, (float) relative.y,
                    (float) relative.z, 1.0f);
            viewRotation.transform(clip);
            float depth = -clip.z;
            boolean inFront = depth > 0.05f;
            float tanHalfFov = (float) Math.tan(Math.toRadians(70.0) * 0.5);
            float aspect = (float) screenW / Math.max(1, screenH);
            float nx = inFront ? clip.x / (depth * tanHalfFov * aspect) : 0.0f;
            float ny = inFront ? clip.y / (depth * tanHalfFov) : 0.0f;

            if (inFront && clip.w > 0.0f && Math.abs(nx) < 0.94f && Math.abs(ny) < 0.92f) {
                int sx = (int) ((nx * 0.5f + 0.5f) * screenW);
                int sy = (int) ((1.0f - (ny * 0.5f + 0.5f)) * screenH);
                drawMarker(g, mc, sx, sy, player.getName().getString(), false);
            } else {
                float dx = inFront ? nx : -nx;
                float dy = inFront ? -ny : ny;
                if (!Float.isFinite(dx) || !Float.isFinite(dy) || (Math.abs(dx) + Math.abs(dy) < 0.001f)) {
                    dx = (float) (player.getX() - mc.player.getX());
                    dy = (float) (player.getZ() - mc.player.getZ());
                }
                float scale = Math.min((screenW * 0.43f) / Math.max(1f, Math.abs(dx)),
                        (screenH * 0.38f) / Math.max(1f, Math.abs(dy)));
                int sx = Math.round(centerX + dx * scale);
                int sy = Math.round(centerY - dy * scale);
                sx = Math.max(18, Math.min(screenW - 18, sx));
                sy = Math.max(22, Math.min(screenH - 22, sy));
                drawMarker(g, mc, sx, sy, player.getName().getString(), true);
            }
        }
    }

    private static void drawMarker(GuiGraphics g, Minecraft mc, int x, int y,
                                   String name, boolean edge) {
        int width = Math.min(116, mc.font.width(name) + 18);
        int left = Math.max(2, Math.min(g.guiWidth() - width - 2, x - width / 2));
        int top = Math.max(2, Math.min(g.guiHeight() - 24, y - 9));
        g.fill(left, top, left + width, top + 18, 0xC91B1930);
        g.fill(left, top, left + width, top + 1, BORDER);
        g.fill(left, top + 17, left + width, top + 18, BORDER);
        g.drawString(mc.font, edge ? "‹" : "▼", left + 5, top + 5, ACCENT, false);
        g.drawString(mc.font, trim(mc, name, width - 22), left + 15, top + 5, 0xFFF7F2FF, false);
    }

    private static String trim(Minecraft mc, String value, int maxWidth) {
        return mc.font.plainSubstrByWidth(value, maxWidth);
    }
}
