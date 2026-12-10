package com.brisaclient;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod(modid = "brisaclient", name = "BrisaClient", version = "1.0",
     acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true)
public class BrisaClient {

    private final List<Long> clicks = new ArrayList<Long>();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (e.button == 0 && e.buttonstate) {
            clicks.add(System.currentTimeMillis());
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

    @SubscribeEvent
    public void onRender(RenderGameOverlayEvent.Text e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) return;

        int x = 4, y = 4;
        mc.fontRendererObj.drawStringWithShadow("BrisaClient", x, y, 0x55FFFF);
        mc.fontRendererObj.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), x, y + 12, 0xFFFFFF);
        mc.fontRendererObj.drawStringWithShadow("CPS: " + getCps(), x, y + 24, 0xFFFFFF);
        mc.fontRendererObj.drawStringWithShadow(String.format("XYZ: %.0f %.0f %.0f",
                mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ), x, y + 36, 0xFFFFFF);
    }
          }
