package com.codingisfun2831t.omegavoxel.options;

import java.util.function.Consumer;

public abstract class Option<T> {
    protected T value;
    protected T defaultValue;
    protected String saveKey;
    protected Consumer<T> changed;

    public Option(T defaultValue, String saveKey) {
        this.value = defaultValue;
        this.defaultValue = defaultValue;
        this.saveKey = saveKey;
    }

    public T getValue() {
        return value;
    }
    public void setValue(T val) {
        this.value = val;
        if (this.changed != null) this.changed.accept(val);
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public String getSaveKey() {
        return saveKey;
    }

    public String getTranslationKey() {
        return "options." + saveKey;
    }

    public abstract String formatValue();
    public abstract void deserialize(String source);
    public abstract String serialize();

    public void onChanged(Consumer<T> changed) {
        this.changed = changed;
    }

}
