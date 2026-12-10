package com.brisaclient;

public class Module {
    public final String name;
    public final String icon;
    public boolean enabled = true;

    public Module(String name, String icon) {
        this.name = name;
        this.icon = icon;
    }
}
