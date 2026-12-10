package com.brisaclient;

import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class Config {

    private static File file() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/brisaclient.properties");
    }

    public static void load() {
        try {
            File f = file();
            if (!f.exists()) return;
            Properties p = new Properties();
            FileInputStream in = new FileInputStream(f);
            p.load(in);
            in.close();
            for (Module m : BrisaClient.modules) {
                String e = p.getProperty(m.name + ".enabled");
                if (e != null) m.enabled = Boolean.parseBoolean(e);
                for (Setting s : m.settings) {
                    String v = p.getProperty(m.name + "." + s.name);
                    if (v == null) continue;
                    if (s.slider) s.value = Float.parseFloat(v);
                    else s.bool = Boolean.parseBoolean(v);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void save() {
        try {
            Properties p = new Properties();
            for (Module m : BrisaClient.modules) {
                p.setProperty(m.name + ".enabled", String.valueOf(m.enabled));
                for (Setting s : m.settings) {
                    p.setProperty(m.name + "." + s.name,
                            s.slider ? String.valueOf(s.value) : String.valueOf(s.bool));
                }
            }
            File f = file();
            f.getParentFile().mkdirs();
            FileOutputStream out = new FileOutputStream(f);
            p.store(out, "BrisaClient");
            out.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
