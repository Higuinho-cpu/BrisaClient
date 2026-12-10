package com.brisaclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod(modid = "brisaclient", name = "BrisaClient", version = "1.0",
     acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public class BrisaClient {

    public static final KeyBinding openKey =
            new KeyBinding("Abrir Mod Menu", Keyboard.KEY_RSHIFT, "BrisaClient");

    public static final List<Module> modules = new ArrayList<Module>();
    public static final Module fps = add(new Module("FPS", "FPS", true, true));
    public static final Module cps = add(new Module("CPS", "CPS", true, true));
    public static final Module coords = add(new Module("Coordenadas", "XYZ", true, true));
    public static final Module direction = add(new Module("Direcao", "DIR", true, true));
    public static final Module armor = add(new Module("Armor Status", "ARM", true, false));
    public static final Module fullbright = add(new Module("Fullbright", "LUZ", false, false));

    private static Module add(Module m) {
        modules.add(m);
        return m;
    }

    private final List<Long> clicks = new ArrayList<Long>();
    private float oldGamma = 1.0F;
    private boolean gammaApplied = false;
    private int y;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(openKey);
        MinecraftForge.EVENT_BUS.register(this);
        Config.load();
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (openKey.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new ModMenuScreen());
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) {
            clicks.add(System.currentTimeMillis());
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;

        if (fullbright.enabled) {
            if (!gammaApplied) {
                oldGamma = mc.gameSettings.gammaSetting;
                gammaApplied = true;
            }
            mc.gameSettings.gammaSetting = 100.0F;
        } else if (gammaApplied) {
            mc.gameSettings.gammaSetting = oldGamma;
            gammaApplied = false;
        }
    }

    private int getCps() {
        long now = System.currentTimeMillis();
        Iterator<Long> it = clicks.iterator();
        while (it.hasNext()) {
            if (now - it.next() > 1000) it.remove();
        }
        return clicks.size();
    }

    private void text(Minecraft mc, Module m, String t) {
        float s = m.size.value / 100F;
        GlStateManager.pushMatrix();
        GlStateManager.translate(4, y, 0);
        GlStateManager.scale(s, s, 1F);
        mc.fontRendererObj.drawString(t, 0, 0, 0xFFFFFF, m.shadow.bool);
        GlStateManager.popMatrix();
        y += (int) (12 * s);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;

        y = 4;
        if (fps.enabled) {
            text(mc, fps, "FPS: " + Minecraft.getDebugFPS());
        }
        if (cps.enabled) {
            text(mc, cps, "CPS: " + getCps());
        }
        if (coords.enabled) {
            text(mc, coords, String.format("XYZ: %.0f %.0f %.0f",
                    mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ));
        }
        if (direction.enabled) {
            EnumFacing f = EnumFacing.getHorizontal(
                    MathHelper.floor_double((double) (mc.thePlayer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3);
            text(mc, direction, "Direcao: " + f.getName());
        }
        if (armor.enabled) {
            float s = armor.size.value / 100F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(4, y, 0);
            GlStateManager.scale(s, s, 1F);
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = 0; i < 4; i++) {
                ItemStack st = mc.thePlayer.inventory.armorItemInSlot(3 - i);
                if (st != null) {
                    mc.getRenderItem().renderItemAndEffectIntoGUI(st, 0, i * 18);
                    mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, st, 0, i * 18, null);
                }
            }
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popMatrix();
            y += (int) (72 * s);
        }
    }
}