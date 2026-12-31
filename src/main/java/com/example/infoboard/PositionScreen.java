package com.example.infoboard;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag the board with the mouse, or nudge it with the arrow keys. */
public class PositionScreen extends Screen {
    private boolean dragging = false;
    private double grabX;
    private double grabY;

    public PositionScreen() {
        super(Component.literal("Move Info Board"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        BoardRenderer.draw(graphics, minecraft);
        graphics.centeredText(font, "Drag the board  |  Arrows: nudge (Shift = faster)  |  R: reset  |  Esc: save",
                width / 2, height / 2, 0xFFFFFFFF);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x40000000); // light dim, no blur
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        BoardRenderer.Bounds b = BoardRenderer.bounds(minecraft);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && b.contains(event.x(), event.y())) {
            dragging = true;
            grabX = event.x() - b.x();
            grabY = event.y() - b.y();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging) {
            moveTo(event.x() - grabX, event.y() - grabY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        BoardRenderer.Bounds b = BoardRenderer.bounds(minecraft);
        int step = event.hasShiftDown() ? 10 : 1;
        switch (event.key()) {
            case InputConstants.KEY_LEFT -> moveTo(b.x() - step, b.y());
            case InputConstants.KEY_RIGHT -> moveTo(b.x() + step, b.y());
            case InputConstants.KEY_UP -> moveTo(b.x(), b.y() - step);
            case InputConstants.KEY_DOWN -> moveTo(b.x(), b.y() + step);
            case InputConstants.KEY_R -> {
                BoardConfig.get().x = 0.01;
                BoardConfig.get().y = 0.02;
            }
            default -> {
                return super.keyPressed(event);
            }
        }
        return true;
    }

    private void moveTo(double px, double py) {
        BoardRenderer.Bounds b = BoardRenderer.bounds(minecraft);
        int freeX = Math.max(1, width - b.width());
        int freeY = Math.max(1, height - b.height());
        BoardConfig.get().x = Math.clamp(px / freeX, 0.0, 1.0);
        BoardConfig.get().y = Math.clamp(py / freeY, 0.0, 1.0);
    }

    @Override
    public void removed() {
        BoardConfig.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
