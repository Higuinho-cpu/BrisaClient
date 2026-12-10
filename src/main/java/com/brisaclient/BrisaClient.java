package com.brisaclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.renderer.RenderHelper;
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
    public static final Module fps = add(new Module("FPS", "FPS"));
    public static final Module cps = add(new Module("CPS", "CPS"));
    public static final Module coords = add(new Module("Coordenadas", "XYZ"));
    public static final Module direction = add(new Module("Direcao", "DIR"));
    public static final Module armor = add(new Module("Armor Status", "ARM"));
    public static final Module fullbright = add(new Module("Fullbright", "LUZ"));

    private static Module add(Module m) {
        modules.add(m);
        return m;
    }

    private final List<Long> clicks = new ArrayList<Long>();
    private float oldGamma = 1.0F;
    private boolean gammaApplied = false;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(openKey);
        MinecraftForge.EVENT_BUS.register(this);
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

    private void line(Minecraft mc, String text, int y) {
        mc.fontRendererObj.drawStringWithShadow(text, 4, y, 0xFFFFFF);
    }

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;

        int y = 4;
        if (fps.enabled) {
            line(mc, "FPS: " + Minecraft.getDebugFPS(), y);
            y += 12;
        }
        if (cps.enabled) {
            line(mc, "CPS: " + getCps(), y);
            y += 12;
        }
        if (coords.enabled) {
            line(mc, String.format("XYZ: %.0f %.0f %.0f",
                    mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), y);
            y += 12;
        }
        if (direction.enabled) {
            EnumFacing f = EnumFacing.getHorizontal(
                    MathHelper.floor_double((double) (mc.thePlayer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3);
            line(mc, "Direcao: " + f.getName(), y);
            y += 12;
        }
        if (armor.enabled) {
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.thePlayer.inventory.armorItemInSlot(3 - i);
                if (s != null) {
                    int ay = y + i * 18;
                    mc.getRenderItem().renderItemAndEffectIntoGUI(s, 4, ay);
                    mc.getRenderItem().renderItemOverlayIntoGUI(mc.fontRendererObj, s, 4, ay, null);
                }
            }
            RenderHelper.disableStandardItemLighting();
        }
    }
}