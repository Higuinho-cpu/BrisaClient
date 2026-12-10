package com.brisaclient;

public class Setting {
    public final String name;
    public final boolean slider;
    public final float min, max;
    public boolean bool;
    public float value;
    private final boolean defBool;
    private final float defValue;

    public Setting(String name, boolean def) {
        this.name = name;
        this.slider = false;
        this.min = 0;
        this.max = 0;
        this.bool = def;
        this.defBool = def;
        this.defValue = 0;
    }

    public Setting(String name, float min, float max, float def) {
        this.name = name;
        this.slider = true;
        this.min = min;
        this.max = max;
        this.value = def;
        this.defValue = def;
        this.defBool = false;
    }

    public void reset() {
        bool = defBool;
        value = defValue;
    }
}
