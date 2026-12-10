package com.brisaclient;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public class ModSettingsScreen extends GuiScreen {

    private static final int ROW = 22;
    private static final int GAP = 4;
    private static final int HEADER = 30;
    private static final int TRACK_W = 90;

    private final Module mod;
    private Setting dragging;
    private int px, py, pw, ph;

    public ModSettingsScreen(Module mod) {
        this.mod = mod;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onGuiClosed() {
        Config.save();
    }

    private void layout() {
        int rows = mod.settings.size() + 1;
        pw = Math.min(width - 20, 300);
        ph = HEADER + 6 + rows * (ROW + GAP) + 6;
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private int rowY(int i) {
        return py + HEADER + 6 + i * (ROW + GAP);
    }

    private int trackX() {
        return px + pw - 6 - 140;
    }

    private void border(int x1, int y1, int x2, int y2, int fill) {
        Gui.drawRect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFFFFFFFF);
        Gui.drawRect(x1, y1, x2, y2, fill);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        layout();

        border(px, py, px + pw, py + ph, 0xFF000000);
        drawString(fontRendererObj, "\u00A7lBrisa Client", px + 8, py + 10, 0xFFFFFF);
        Gui.drawRect(px + 84, py + 6, px + 85, py + 22, 0xFFFFFFFF);
        drawString(fontRendererObj, mod.name, px + 92, py + 10, 0xFFFFFF);

        int cx = px + pw - 22, cy = py + 6;
        border(cx, cy, cx + 16, cy + 16, 0xFF000000);
        drawCenteredString(fontRendererObj, "X", cx + 8, cy + 4, 0xFFFFFF);

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int ry = rowY(i);
            border(px + 6, ry, px + pw - 6, ry + ROW, 0xFF000000);
            drawString(fontRendererObj, s.name, px + 14, ry + 7, 0xFFFFFF);

            if (s.slider) {
                int tx = trackX();
                float t = (s.value - s.min) / (s.max - s.min);
                Gui.drawRect(tx, ry + 10, tx + TRACK_W, ry + 12, 0xFF666666);
                int kx = tx + (int) (t * TRACK_W);
                Gui.drawRect(kx - 3, ry + 6, kx + 3, ry + 16, 0xFFFFFFFF);
                drawString(fontRendererObj, (int) s.value + "%", tx + TRACK_W + 8, ry + 7, 0xFFFFFF);
            } else {
                int tw = 26, th = 10;
                int tx = px + pw - 6 - 8 - tw, ty = ry + 6;
                Gui.drawRect(tx, ty, tx + tw, ty + th, s.bool ? 0xFFFFFFFF : 0xFF444444);
                int kx = s.bool ? tx + tw - 9 : tx + 1;
                Gui.drawRect(kx, ty + 1, kx + 8, ty + th - 1, s.bool ? 0xFF000000 : 0xFFFFFFFF);
            }
        }

        int by = rowY(mod.settings.size());
        border(px + 6, by, px + pw - 6, by + ROW, 0xFF000000);
        drawCenteredString(fontRendererObj, "Restaurar Padroes", px + pw / 2, by + 7, 0xFFFFFF);

        super.drawScreen(mx, my, pt);
    }

    private void updateSlider(Setting s, int mx) {
        float t = (mx - trackX()) / (float) TRACK_W;
        t = Math.max(0F, Math.min(1F, t));
        s.value = Math.round(s.min + t * (s.max - s.min));
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        super.mouseClicked(mx, my, btn);
        if (btn != 0) return;
        layout();

        int cx = px + pw - 22, cy = py + 6;
        if (mx >= cx && mx <= cx + 16 && my >= cy && my <= cy + 16) {
            mc.displayGuiScreen(new ModMenuScreen());
            return;
        }

        for (int i = 0; i < mod.settings.size(); i++) {
            Setting s = mod.settings.get(i);
            int ry = rowY(i);
            if (my < ry || my > ry + ROW) continue;
            if (s.slider) {
                if (mx >= trackX() - 6 && mx <= trackX() + TRACK_W + 6) {
                    dragging = s;
                    updateSlider(s, mx);
                }
            } else if (mx >= px + 6 && mx <= px + pw - 6) {
                s.bool = !s.bool;
            }
            return;
        }

        int by = rowY(mod.settings.size());
        if (mx >= px + 6 && mx <= px + pw - 6 && my >= by && my <= by + ROW) {
            for (Setting s : mod.settings) s.reset();
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long time) {
        if (dragging != null) updateSlider(dragging, mx);
    }

    @Override
    protected void mouseReleased(int mx, int my, int state) {
        super.mouseReleased(mx, my, state);
        dragging = null;
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(new ModMenuScreen());
            return;
        }
        if (key == BrisaClient.openKey.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(c, key);
    }
                  }
