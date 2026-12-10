package com.brisaclient;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModMenuScreen extends GuiScreen {

    private static final int COLS = 4;
    private static final int GAP = 6;
    private static final int CARD_H = 52;
    private static final int HEADER = 30;

    private GuiTextField search;
    private int px, py, pw, ph;

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        search = new GuiTextField(0, fontRendererObj, 0, 0, 110, 16);
        search.setMaxStringLength(20);
        search.setFocused(false);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        Config.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private List<Module> visible() {
        List<Module> list = new ArrayList<Module>();
        String q = search == null ? "" : search.getText().toLowerCase();
        for (Module m : BrisaClient.modules) {
            if (q.length() == 0 || m.name.toLowerCase().contains(q)) list.add(m);
        }
        return list;
    }

    private void layout(int count) {
        int rows = Math.max(1, (count + COLS - 1) / COLS);
        pw = Math.min(width - 20, 400);
        ph = HEADER + GAP + rows * (CARD_H + GAP) + 18;
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private int cardW() {
        return (pw - GAP * (COLS + 1)) / COLS;
    }

    private int cardX(int i) {
        return px + GAP + (i % COLS) * (cardW() + GAP);
    }

    private int cardY(int i) {
        return py + HEADER + GAP + (i / COLS) * (CARD_H + GAP);
    }

    private void border(int x1, int y1, int x2, int y2, int fill) {
        Gui.drawRect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFFFFFFFF);
        Gui.drawRect(x1, y1, x2, y2, fill);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        List<Module> mods = visible();
        layout(mods.size());

        border(px, py, px + pw, py + ph, 0xFF000000);

        drawString(fontRendererObj, "\u00A7lBrisa Client", px + 8, py + 10, 0xFFFFFF);
        Gui.drawRect(px + 84, py + 6, px + 85, py + 22, 0xFFFFFFFF);
        drawString(fontRendererObj, "Mods", px + 92, py + 10, 0xFFFFFF);

        search.xPosition = px + pw - 150;
        search.yPosition = py + 6;
        search.drawTextBox();
        if (search.getText().length() == 0 && !search.isFocused()) {
            drawString(fontRendererObj, "Pesquisar...", search.xPosition + 4, search.yPosition + 4, 0x888888);
        }

        int cx = px + pw - 32, cy = py + 6;
        border(cx, cy, cx + 16, cy + 16, 0xFF000000);
        drawCenteredString(fontRendererObj, "X", cx + 8, cy + 4, 0xFFFFFF);

        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = cardX(i), y = cardY(i), w = cardW();
            boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + CARD_H;
            border(x, y, x + w, y + CARD_H, hover ? 0xFF1A1A1A : 0xFF000000);

            drawCenteredString(fontRendererObj, m.name, x + w / 2, y + 5, 0xFFFFFF);

            // Icone de opcoes (3 barrinhas)
            if (!m.settings.isEmpty()) {
                int gx = x + w - 14, gy = y + 4;
                Gui.drawRect(gx, gy, gx + 10, gy + 1, 0xFFFFFFFF);
                Gui.drawRect(gx, gy + 3, gx + 10, gy + 4, 0xFFFFFFFF);
                Gui.drawRect(gx, gy + 6, gx + 10, gy + 7, 0xFFFFFFFF);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(x + w / 2, y + 20, 0);
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            drawCenteredString(fontRendererObj, m.icon, 0, 0, 0xFFFFFF);
            GlStateManager.popMatrix();

            int tw = 26, th = 10;
            int tx = x + w / 2 - tw / 2, ty = y + CARD_H - 14;
            Gui.drawRect(tx, ty, tx + tw, ty + th, m.enabled ? 0xFFFFFFFF : 0xFF444444);
            int kx = m.enabled ? tx + tw - 9 : tx + 1;
            Gui.drawRect(kx, ty + 1, kx + 8, ty + th - 1, m.enabled ? 0xFF000000 : 0xFFFFFFFF);
        }

        String key = Keyboard.getKeyName(BrisaClient.openKey.getKeyCode());
        drawString(fontRendererObj, "Tecla do menu: " + key + " (mude em Controles)",
                px + 8, py + ph - 12, 0x888888);

        super.drawScreen(mx, my, pt);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        super.mouseClicked(mx, my, btn);
        search.mouseClicked(mx, my, btn);
        if (btn != 0) return;

        List<Module> mods = visible();
        layout(mods.size());

        int cx = px + pw - 32, cy = py + 6;
        if (mx >= cx && mx <= cx + 16 && my >= cy && my <= cy + 16) {
            mc.displayGuiScreen(null);
            return;
        }

        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = cardX(i), y = cardY(i), w = cardW();
            if (mx >= x && mx <= x + w && my >= y && my <= y + CARD_H) {
                int gx = x + w - 14, gy = y + 4;
                if (!m.settings.isEmpty() && mx >= gx - 3 && mx <= gx + 13 && my >= gy - 3 && my <= gy + 11) {
                    mc.displayGuiScreen(new ModSettingsScreen(m));
                } else {
                    m.enabled = !m.enabled;
                }
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (search.isFocused()) {
            if (key == Keyboard.KEY_ESCAPE) {
                search.setFocused(false);
            } else {
                search.textboxKeyTyped(c, key);
            }
            return;
        }
        if (key == BrisaClient.openKey.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(c, key);
    }

    @Override
    public void updateScreen() {
        search.updateCursorCounter();
    }
}