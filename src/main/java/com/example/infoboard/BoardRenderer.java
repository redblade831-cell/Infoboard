package com.example.infoboard;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

public class BoardRenderer {
    private static final int PADDING = 5;
    private static final int LINE = 11;
    private static final int LABEL = 0xFFAAAAAA;
    private static final int VALUE = 0xFFFFFFFF;
    private static final int ACCENT = 0xFF55FFFF;

    /** Position and size of the board on screen. */
    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private static String[][] rows(Minecraft mc) {
        ClientPacketListener connection = mc.getConnection();
        ServerData server = mc.getCurrentServer();

        String ping = "-";
        String players = "-";
        if (connection != null && mc.player != null) {
            PlayerInfo info = connection.getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency() + " ms";
            players = String.valueOf(connection.getOnlinePlayers().size());
        }

        String ip = mc.hasSingleplayerServer() ? "Singleplayer"
                : server != null ? server.ip : "-";

        return new String[][] {
                {"User: ", mc.getUser().getName()},
                {"Ping: ", ping},
                {"Session: ", time(InfoBoardClient.sessionSeconds())},
                {"Total: ", time(BoardConfig.get().totalSeconds)},
                {"Server: ", ip},
                {"Players: ", players}
        };
    }

    private static String time(long seconds) {
        return String.format("%dh %02dm %02ds", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    public static Bounds bounds(Minecraft mc) {
        Font font = mc.font;
        String[][] rows = rows(mc);
        int width = 100;
        for (String[] row : rows) {
            width = Math.max(width, font.width(row[0] + row[1]));
        }
        width += PADDING * 2;
        int height = (rows.length + 1) * LINE + PADDING * 2;

        int freeX = Math.max(0, mc.getWindow().getGuiScaledWidth() - width);
        int freeY = Math.max(0, mc.getWindow().getGuiScaledHeight() - height);
        BoardConfig config = BoardConfig.get();
        return new Bounds((int) Math.round(config.x * freeX), (int) Math.round(config.y * freeY), width, height);
    }

    public static void draw(GuiGraphicsExtractor graphics, Minecraft mc) {
        Font font = mc.font;
        Bounds b = bounds(mc);

        graphics.fill(b.x(), b.y(), b.x() + b.width(), b.y() + b.height(), 0x90000000);
        graphics.fill(b.x(), b.y(), b.x() + b.width(), b.y() + 1, ACCENT);

        int textX = b.x() + PADDING;
        int textY = b.y() + PADDING;
        graphics.text(font, "Info Board", textX, textY, ACCENT, true);

        for (String[] row : rows(mc)) {
            textY += LINE;
            graphics.text(font, row[0], textX, textY, LABEL, true);
            graphics.text(font, row[1], textX + font.width(row[0]), textY, VALUE, true);
        }
    }
}
