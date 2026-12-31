package com.example.infoboard;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class InfoBoardClient implements ClientModInitializer {
    public static final String MOD_ID = "infoboard";

    private static long sessionStart = 0;
    private static int ticks = 0;

    @Override
    public void onInitializeClient() {
        BoardConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping moveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.infoboard.move", InputConstants.KEY_H, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "board"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            // Hidden with F1 and while the move screen draws its own copy
            if (mc.player == null || mc.gui.hud.isHidden()
                    || mc.gui.screen() instanceof PositionScreen) {
                return;
            }
            BoardRenderer.draw(graphics, mc);
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            sessionStart = System.currentTimeMillis();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            sessionStart = 0;
            BoardConfig.save();
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (moveKey.consumeClick()) {
                mc.gui.setScreen(new PositionScreen());
            }
            // Count one second of total playtime every 20 ticks in a world
            if (mc.level != null && !mc.isPaused() && ++ticks >= 20) {
                ticks = 0;
                BoardConfig.get().totalSeconds++;
                if (BoardConfig.get().totalSeconds % 60 == 0) {
                    BoardConfig.save();
                }
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> BoardConfig.save());
    }

    public static long sessionSeconds() {
        return sessionStart == 0 ? 0 : (System.currentTimeMillis() - sessionStart) / 1000;
    }
}
