package ru.kotigr.nearplayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.List;

public final class NearPlayerClient implements ClientModInitializer {
    private static final double DEFAULT_RADIUS = 128.0;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                net.minecraft.resources.Identifier.fromNamespaceAndPath("nearplayer", "nearby_players"),
                (graphics, deltaTracker) -> renderHud(graphics)
        );
    }

    private static void renderHud(net.minecraft.client.gui.GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;

        List<Player> nearby = client.level.players().stream()
                .filter(player -> player != client.player)
                .filter(player -> !player.isSpectator())
                .filter(player -> client.player.distanceTo(player) <= DEFAULT_RADIUS)
                .sorted(Comparator.comparingDouble(player -> client.player.distanceTo(player)))
                .limit(8)
                .toList();

        int x = 8;
        int y = 8;
        graphics.fill(x - 4, y - 4, x + 156, y + 14 + nearby.size() * 12, 0x90000000);
        graphics.text(client.font, "NearPlayer (" + nearby.size() + ")", x, y, 0xFFFFFFFF, true);
        y += 14;

        for (Player player : nearby) {
            int distance = (int) Math.round(client.player.distanceTo(player));
            graphics.text(client.font, player.getName().getString() + "  " + distance + "m",
                    x, y, 0xFFFFFFFF, true);
            y += 12;
        }
    }
}
