package com.legacybridge.client;

import com.legacybridge.Logger;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

                                                                                                        
public final class LegacyGuiApiScreen extends Screen {
    private static final int PANEL_MAX = 370, ROW_H = 24;
    private static final int TEXT = 0xffe6eadf, MUTED = 0xff9aa99e, ACCENT = 0xffdecc94;
    private final List<Section> sections;
    private final Section current;
    private int page, pages, panel, left, serial;
    private List<Entry> active = new ArrayList<Entry>();

    public static boolean available() { return !sections().isEmpty(); }

    public static LegacyGuiApiScreen open(Screen parent) {
        return new LegacyGuiApiScreen(parent, sections(), null);
    }

    public static void display(Screen owner, Screen target) {
        try {
                                                                                                       
            Object client = owner.mc;
            client.getClass().getMethod("displayScreen", Screen.class).invoke(client, target);
        } catch (ReflectiveOperationException e) {
            Logger.warn("GuiAPI options editor could not open: " + e.getMessage());
        }
    }

    private LegacyGuiApiScreen(Screen parent, List<Section> sections, Section current) {
        super(parent);
        this.sections = sections;
        this.current = current;
    }

    @Override public void init() {
        super.init();
        buttons.clear();
        active.clear();
        serial = 100;
        panel = Math.max(100, Math.min(PANEL_MAX, width - 18));
        left = (width - panel) / 2;
        int rows = Math.max(1, (height - 83) / ROW_H);
        int count = current == null ? sections.size() : current.entries.size();
        pages = Math.max(1, (count + rows - 1) / rows);
        page = Math.max(0, Math.min(pages - 1, page));
        for (int i = page * rows; i < Math.min(count, (page + 1) * rows); i++) {
            int y = 44 + (i % rows) * ROW_H;
            if (current == null) {
                Section section = sections.get(i);
                button(left + 8, y, panel - 16, fit(section.name + " (" + section.entries.size() + ")", panel - 28),
                    () -> display(this, new LegacyGuiApiScreen(this, sections, section)));
                continue;
            }
            Entry entry = current.entries.get(i);
            active.add(entry);
            if (entry.numeric()) {
                int x = left + panel - 129;
                button(x, y, 23, "--", () -> change(entry, -10));
                button(x + 24, y, 19, "-", () -> change(entry, -1));
                button(x + 44, y, 19, "+", () -> change(entry, 1));
                button(x + 64, y, 23, "++", () -> change(entry, 10));
            } else {
                button(left + panel - 109, y, 67, fit(entry.display(), 62), () -> change(entry, 1));
            }
            button(left + panel - 41, y, 36, "Reset", () -> {
                entry.reset();
                init();
            });
        }
        int y = height - 27;
        button(left, y, 44, "<", () -> { page--; init(); }).enabled = page > 0;
        button(left + 46, y, 44, ">", () -> { page++; init(); }).enabled = page + 1 < pages;
        button(left + panel - 58, y, 58, "Back", () -> display(this, getParentScreen()));
    }

    private void change(Entry entry, int amount) {
        entry.change(amount);
        init();
    }

    private ButtonElement button(int x, int y, int w, String text, Runnable click) {
        return add(new ButtonElement(serial++, x, y, w, 20, text).setListener(ignored -> click.run()));
    }

    @Override public void render(int mouseX, int mouseY, float delta) {
        renderBackground();
        drawRect(left, 7, left + panel, height - 31, 0xee18231d);
        drawRect(left, 7, left + panel, 9, 0xffad945c);
        String title = current == null ? "Legacy Mod Settings" : current.name;
        drawStringCenteredShadow(fontRenderer, fit(title, panel - 16), width / 2, 15, ACCENT);
        drawStringCenteredNoShadow(fontRenderer,
            current == null ? "Choose a mod" : "Changes are saved to this game instance",
            width / 2, 29, MUTED);
        for (int row = 0; row < active.size(); row++) {
            Entry entry = active.get(row);
            int y = 44 + row * ROW_H;
            if ((row & 1) == 0) drawRect(left + 3, y - 2, left + panel - 2, y + 21, 0x552f4739);
            int valueWidth = entry.numeric() ? 52 : 0;
            drawStringNoShadow(fontRenderer, fit(entry.title, Math.max(40, panel - 145 - valueWidth)),
                left + 8, y + 6, TEXT);
            if (entry.numeric()) drawStringNoShadow(fontRenderer, fit(entry.display(), 48),
                left + panel - 181, y + 6, ACCENT);
        }
        drawStringCenteredShadow(fontRenderer, (page + 1) + " / " + pages, width / 2, height - 21, TEXT);
        super.render(mouseX, mouseY, delta);
    }

    private String fit(String value, int pixels) {
        if (fontRenderer == null || fontRenderer.stringWidth(value) <= pixels) return value;
        int n = value.length();
        while (n > 0 && fontRenderer.stringWidth(value.substring(0, n) + "...") > pixels) n--;
        return value.substring(0, n) + "...";
    }

    private static List<Section> sections() {
        List<Section> results = new ArrayList<Section>();
        try {
            Class<?> type = Class.forName("ModSettings", false, LegacyGuiApiScreen.class.getClassLoader());
            List<?> live = (List<?>) type.getField("all").get(null);
            List<?> copy;
            synchronized (live) { copy = new ArrayList<Object>(live); }
            for (Object bag : copy) {
                if (!type.getField("have_loaded").getBoolean(bag)) continue;
                String name = String.valueOf(type.getField("backendname").get(bag));
                List<Entry> entries = new ArrayList<Entry>();
                for (Object option : (Collection<?>) type.getField("Settings").get(bag)) {
                    String kind = option.getClass().getName();
                    if (Arrays.asList("SettingBoolean", "SettingInt", "SettingFloat", "SettingMulti").contains(kind))
                        entries.add(new Entry(option, kind));
                }
                if (!entries.isEmpty()) results.add(new Section(humanize(name), entries));
            }
        } catch (ReflectiveOperationException | ClassCastException e) {
            Logger.debug("GuiAPI options editor unavailable: " + e.getMessage());
        }
        return results;
    }

    private static String humanize(String text) {
        return text.replace('_', ' ').replaceAll("([a-z0-9])([A-Z])", "$1 $2");
    }

    private static final class Section {
        final String name;
        final List<Entry> entries;
        Section(String name, List<Entry> entries) { this.name = name; this.entries = entries; }
    }

    private static final class Entry {
        final Object option;
        final String kind, title;
        final Method read, write, reset, label, next;
        final Field step;

        Entry(Object option, String kind) throws ReflectiveOperationException {
            this.option = option;
            this.kind = kind;
            Class<?> type = option.getClass();
            String displayName = (String) type.getField("displayName").get(option);
            title = displayName != null ? displayName : humanize(String.valueOf(type.getField("backendname").get(option)));
            read = type.getMethod("get");
            write = type.getMethod("set", Object.class);
            reset = type.getMethod("reset");
            label = kind.equals("SettingMulti") ? type.getMethod("getLabel") : null;
            next = kind.equals("SettingMulti") ? type.getMethod("next") : null;
            step = numeric() ? type.getField("step") : null;
        }

        boolean numeric() { return kind.equals("SettingInt") || kind.equals("SettingFloat"); }

        String display() {
            try {
                Object value = label == null ? read.invoke(option) : label.invoke(option);
                if (value instanceof Boolean) {
                    String text = (String) option.getClass().getField((Boolean) value ? "trueLabel" : "falseLabel").get(option);
                    return text == null ? ((Boolean) value ? "On" : "Off") : text;
                }
                if (value instanceof Float) return new java.text.DecimalFormat("0.#####",
                    java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT)).format(value);
                return String.valueOf(value);
            } catch (ReflectiveOperationException e) { return "?"; }
        }

        void reset() {
            try { reset.invoke(option); }
            catch (ReflectiveOperationException e) { Logger.warn("GuiAPI could not reset " + title + ": " + e.getMessage()); }
        }

        void change(int amount) {
            try {
                if (next != null) { next.invoke(option); return; }
                Object value = read.invoke(option);
                if (value instanceof Boolean) write.invoke(option, !((Boolean) value));
                else if (value instanceof Integer) {
                    long next = (Integer) value + (long) Math.max(1, step.getInt(option)) * amount;
                    write.invoke(option, (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, next)));
                } else if (value instanceof Float) {
                    float increment = step.getFloat(option);
                    if (!Float.isFinite(increment) || increment <= 0f) increment = 0.1f;
                    write.invoke(option, (Float) value + increment * amount);
                }
            } catch (ReflectiveOperationException e) {
                Logger.warn("GuiAPI could not change " + title + ": " + e.getMessage());
            }
        }
    }
}
