package com.brisaclient;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String name;
    public final String icon;
    public boolean enabled = true;
    public final List<Setting> settings = new ArrayList<Setting>();
    public Setting size;
    public Setting shadow;

    public Module(String name, String icon, boolean hasSize, boolean hasShadow) {
        this.name = name;
        this.icon = icon;
        if (hasSize) {
            size = new Setting("Tamanho (%)", 50, 200, 100);
            settings.add(size);
        }
        if (hasShadow) {
            shadow = new Setting("Sombra", true);
            settings.add(shadow);
        }
    }

    public void reset() {
        enabled = true;
        for (Setting s : settings) s.reset();
    }
}