package ru.kotigr.nearplayer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;

public final class NearPlayerClient implements ClientModInitializer {
    private static final double DEFAULT_RADIUS = 128.0;
    private static final int GLASS = 0xB91A1D35;
    private static final int GLASS_DARK = 0xD916192B;
    private static final int BORDER = 0xA87972FF;
    private static final int ACCENT = 0xFF8C7BFF;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nearplayer", "general"));
    private static boolean expanded = true;
    private static boolean settingsOpen = false;
    private static KeyMapping toggleList;
    private static KeyMapping toggleSettings;

    @Override
    public void onInitializeClient() {
        toggleList = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nearplayer.toggle_list", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M,
                CATEGORY));
        toggleSettings = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nearplayer.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H,
                CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleList.consumeClick()) expanded = !expanded;
            while (toggleSettings.consumeClick()) settingsOpen = !settingsOpen;
        });
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nearplayer", "nearby_players"),
                NearPlayerClient::renderHud
        );
    }

    private static void renderHud(GuiGraphics g, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        List<AbstractClientPlayer> players = mc.level.players().stream()
                .filter(p -> p != mc.player && !p.isSpectator())
                .filter(p -> mc.player.distanceTo(p) <= DEFAULT_RADIUS)
                .sorted(Comparator.comparingDouble(p -> mc.player.distanceTo(p)))
                .limit(8).toList();

        int x = 14, y = 16, w = 224;
        panel(g, x, y, w, expanded ? 48 + players.size() *  thirty() : 38);
        g.drawString(mc.font, "◆  NearPlayer", x + 12, y + 11, 0xFFF4F1FF, true);
        g.drawString(mc.font, expanded ? "⌄" : "›", x + w - 22, y + 11, ACCENT, true);
        if (expanded) {
            g.drawString(mc.font, "БЛИЖАЙШИЕ ИГРОКИ  ·  " + players.size(),
                    x + 12, y + 30, 0xFFB9B7D5, false);
            int rowY = y + 46;
            for (int i = 0; i < players.size(); i++) {
                AbstractClientPlayer p = players.get(i);
                int distance = (int) Math.round(mc.player.distanceTo(p));
                int rowH = 25;
                g.fill(x + 7, rowY - 3, x + w - 7, rowY + rowH - 2,
                        i == 0 ? 0xA13C477C : 0x542B2E49);
                if (i == 0) g.fill(x + 7, rowY - 3, x + 9, rowY + rowH - 2, ACCENT);
                g.drawString(mc.font, p.getName().getString(), x + 15, rowY + 5, 0xFFF5F3FF, true);
                g.drawString(mc.font, distance + "m", x + w - 48, rowY + 5, 0xFFD8D5F5, true);
                g.drawString(mc.font, "▮▮▮", x + w - 25, rowY + 5, 0xFF67E6C0, true);
                rowY += rowH + 2;
            }
            g.fill(x + 7, rowY, x + w - 7, rowY + 1, 0x557F7B9E);
            g.drawString(mc.font, "➤  Смотреть всех  (M)", x + 14, rowY + 7, 0xFFC9C6E8, false);
        }
        if (settingsOpen) drawSettings(g, mc, x + w + 12, y, players.size());
        drawDirectionMarkers(g, mc, players);
    }

    private static int thirty() { return 27; }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0x303D35A8);
        g.fill(x, y, x + w, y + h, GLASS);
        g.fill(x, y, x + w, y + 2, BORDER);
        g.fill(x, y + h - 1, x + w, y + h, 0x665D5A9B);
        g.fill(x, y, x + 1, y + h, 0x665D5A9B);
        g.fill(x + w - 1, y, x + w, y + h, 0x665D5A9B);
    }

    private static void drawSettings(GuiGraphics g, Minecraft mc, int x, int y, int count) {
        int w = 206, h = 132;
        panel(g, x, y, w, h);
        g.drawString(mc.font, "⚙  Настройки", x + 12, y + 11, 0xFFF4F1FF, true);
        g.drawString(mc.font, "⌃", x + w - 18, y + 11, ACCENT, true);
        g.drawString(mc.font, "Радиус обнаружения", x + 12, y + 34, 0xFFE0DDF4, false);
        g.fill(x + 12, y + 53, x + w - 12, y + 57, 0x664D4B69);
        g.fill(x + 12, y + 53, x + 82, y + 57, ACCENT);
        g.fill(x + 78, y + 49, x + 86, y + 61, 0xFF8F9DFF);
        g.drawString(mc.font, "128 блоков", x + w - 77, y + 66, 0xFFBDB9D9, false);
        g.drawString(mc.font, "Показывать броню      ●", x + 12, y + 82, 0xFFE0DDF4, false);
        g.drawString(mc.font, "Стрелки у игроков      ●", x + 12, y + 101, 0xFFE0DDF4, false);
        g.drawString(mc.font, "Игнор-лист друзей     ›", x + 12, y + 119, 0xFFE0DDF4, false);
    }

    private static void drawDirectionMarkers(GuiGraphics g, Minecraft mc, List<AbstractClientPlayer> players) {
        if (players.isEmpty()) return;
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        float yaw = mc.player.getYRot();
        for (AbstractClientPlayer p : players) {
            double dx = p.getX() - mc.player.getX();
            double dz = p.getZ() - mc.player.getZ();
            double target = Math.toDegrees(Math.atan2(-dx, dz));
            double relative = Math.toRadians(wrapDegrees((float) target - yaw));
            int px = cx + (int) (Math.sin(relative) * 92);
            int py = cy - 54;
            g.drawString(mc.font, "▼", px - 3, py, ACCENT, true);
            g.drawString(mc.font, p.getName().getString(), px - 24, py - 12, 0xFFF4F1FF, true);
        }
    }

    private static float wrapDegrees(float value) {
        value %= 360.0F;
        if (value >= 180.0F) value -= 360.0F;
        if (value < -180.0F) value += 360.0F;
        return value;
    }
}
