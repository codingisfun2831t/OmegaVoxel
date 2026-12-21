package com.codingisfun2831t.omegavoxel.options;

public class BoolOption extends Option<Boolean> {
    public BoolOption(Boolean defaultValue, String saveKey) {
        super(defaultValue, saveKey);
    }

    @Override
    public String formatValue() {
        return serialize();
    }

    @Override
    public void deserialize(String source) {
        try {
            value = source.equalsIgnoreCase("true") ? true : false;
        } catch (NumberFormatException e) {
            System.out.println("Integer option \"" + saveKey + "\" has invalid value: " + source);
        }
    }

    @Override
    public String serialize() {
        return value ? "true" : "false";
    }

    public void toggle() {
        setValue(!value);
    }
}
