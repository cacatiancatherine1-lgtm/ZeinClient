package com.zein.client;
import java.util.*;
import java.util.function.*;

public class ZeinModMenuScreen extends ZeinScreenLogic {
    private static class ModEntry {
        final String cat, name, desc; final BooleanSupplier get; final Consumer<Boolean> set;
        ModEntry(String cat, String name, String desc, BooleanSupplier g, Consumer<Boolean> s) {
            this.cat = cat; this.name = name; this.desc = desc; this.get = g; this.set = s;
        }
    }
    private final ZeinScreenLogic parent;
    private String activeTab = "All", search = "";
    private int scrollRow = 0;
    private ModEntry settingsTarget = null;
    private final List<ModEntry> allMods = new ArrayList<>();

    public ZeinModMenuScreen(ZeinScreenLogic parent) { this.parent = parent; registerMods(); }
    private void m(String c, String n, String d, BooleanSupplier g, Consumer<Boolean> s) { allMods.add(new ModEntry(c, n, d, g, s)); }

    private void registerMods() {
        m("HUD","Master HUD","Show/hide all HUD overlays",()->ZeinConfig.showHud,v->ZeinConfig.showHud=v);
        m("HUD","FPS","Live framerate counter",()->ZeinConfig.showFps,v->ZeinConfig.showFps=v);
        m("HUD","Ping","Server latency in ms",()->ZeinConfig.showPing,v->ZeinConfig.showPing=v);
        m("HUD","CPS","Left & Right click speed",()->ZeinConfig.showCps,v->ZeinConfig.showCps=v);
        m("HUD","Coordinates","XYZ position + facing",()->ZeinConfig.showCoords,v->ZeinConfig.showCoords=v);
        m("HUD","Nether Coords","Overworld/Nether /8 coords",()->ZeinConfig.showNetherCoords,v->ZeinConfig.showNetherCoords=v);
        m("HUD","Biome HUD","Current biome display",()->ZeinConfig.showBiome,v->ZeinConfig.showBiome=v);
        m("HUD","Clock HUD","Current real-world clock",()->ZeinConfig.showClock,v->ZeinConfig.showClock=v);
        m("HUD","Compass","Compact direction bar",()->ZeinConfig.showCompass,v->ZeinConfig.showCompass=v);
        m("HUD","Speedometer","Movement speed in b/s",()->ZeinConfig.showSpeedometer,v->ZeinConfig.showSpeedometer=v);
        m("HUD","Server IP","Current server address",()->ZeinConfig.showServerIp,v->ZeinConfig.showServerIp=v);
        m("HUD","Keystrokes","WASD + LMB/RMB overlay",()->ZeinConfig.showKeystrokes,v->ZeinConfig.showKeystrokes=v);
        m("HUD","Inv Armor","Equipped armor durability",()->ZeinConfig.showArmor,v->ZeinConfig.showArmor=v);
        m("HUD","Durability %","Show durability as %",()->ZeinConfig.showDurabilityPct,v->ZeinConfig.showDurabilityPct=v);
        m("HUD","Potions","Active potion timers",()->ZeinConfig.showPotions,v->ZeinConfig.showPotions=v);
        m("HUD","Session","Play session stopwatch",()->ZeinConfig.showSession,v->ZeinConfig.showSession=v);
        m("HUD","Crosshair","Cyan custom crosshair",()->ZeinConfig.showCrosshair,v->ZeinConfig.showCrosshair=v);
        m("HUD","Memory HUD","JVM RAM usage monitor",()->ZeinConfig.showMemory,v->ZeinConfig.showMemory=v);
        m("PvP","Health HUD","HP + absorption readout",()->ZeinConfig.showHealthHud,v->ZeinConfig.showHealthHud=v);
        m("PvP","Toggle Sprint","Auto-sprint when moving",()->ZeinConfig.toggleSprint,v->ZeinConfig.toggleSprint=v);
        m("PvP","Toggle Sneak","Hold sneak automatically",()->ZeinConfig.toggleSneak,v->ZeinConfig.toggleSneak=v);
        m("PvP","No Hurt Cam","Remove damage screen shake",()->ZeinConfig.noHurtCam,v->ZeinConfig.noHurtCam=v);
        m("PvP","Zoom (C)","Smooth optical zoom key",()->ZeinConfig.zoom,v->ZeinConfig.zoom=v);
        m("PvP","Reach Display","Last attack hit distance",()->ZeinConfig.showReach,v->ZeinConfig.showReach=v);
        m("PvP","Combo Counter","Consecutive hit counter",()->ZeinConfig.showCombo,v->ZeinConfig.showCombo=v);
        m("PvP","Totem Counter","Totems remaining in inv",()->ZeinConfig.showTotem,v->ZeinConfig.showTotem=v);
        m("PvP","Arrow Counter","Arrows remaining in inv",()->ZeinConfig.showArrows,v->ZeinConfig.showArrows=v);
        m("PvP","Pearl & Gap","Ender pearls & gapples",()->ZeinConfig.showPearlGap,v->ZeinConfig.showPearlGap=v);
        m("Optimize","Zein Boost","Auto low-end FPS presets",()->ZeinConfig.zeinBoost,v->ZeinConfig.zeinBoost=v);
        m("Optimize","Dynamic FPS","Cap FPS when unfocused",()->ZeinConfig.dynamicFps,v->ZeinConfig.dynamicFps=v);
        m("Optimize","Fullbright","Max gamma night vision",()->ZeinConfig.fullbright,v->ZeinConfig.fullbright=v);
        m("Optimize","Low Particles","Minimal particle effects",()->ZeinConfig.lowParticles,v->ZeinConfig.lowParticles=v);
        m("Optimize","Clear Weather","Disable client rain/storm",()->ZeinConfig.clearWeather,v->ZeinConfig.clearWeather=v);
        m("Optimize","No Clouds","Hide clouds for more FPS",()->ZeinConfig.noClouds,v->ZeinConfig.noClouds=v);
        m("Optimize","Clean Overlays","Reduce screen shake/glint",()->ZeinConfig.cleanOverlays,v->ZeinConfig.cleanOverlays=v);
        m("Optimize","RAM Cleaner","Auto GC on high heap",()->ZeinConfig.ramCleaner,v->ZeinConfig.ramCleaner=v);
        m("Optimize","No View Bob","Steady camera movement",()->ZeinConfig.noViewBob,v->ZeinConfig.noViewBob=v);
        m("Theme","Title UI","ZeinClient custom title",()->ZeinConfig.titleUi,v->ZeinConfig.titleUi=v);
        m("Theme","GUI Theme","Cyan + Dark Navy Glass",()->ZeinConfig.guiTheme,v->ZeinConfig.guiTheme=v);
        m("Theme","TAB Name Text","Show Zein badge in chat",()->ZeinConfig.tabNameText,v->ZeinConfig.tabNameText=v);
        m("Theme","Background","Glassmorphic backdrop",()->ZeinConfig.customBg,v->ZeinConfig.customBg=v);
        m("Theme","Inv Theme","Clean dark glass panels",()->ZeinConfig.invTheme,v->ZeinConfig.invTheme=v);
    }

    private List<ModEntry> filtered() {
        List<ModEntry> out = new ArrayList<>(); String q = search.trim().toLowerCase(Locale.ROOT);
        for (ModEntry e : allMods) {
            if (!"All".equals(activeTab) && !e.cat.equals(activeTab)) continue;
            if (!q.isEmpty() && !e.name.toLowerCase(Locale.ROOT).contains(q) && !e.desc.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(e);
        }
        return out;
    }

    @Override
    protected void onInit() {
        int mw = Math.min(640, width - 20), mh = Math.min(350, height - 20);
        int mx = (width - mw) / 2, my = (height - mh) / 2;
        host.setSearchBox(mx + mw - 160, my + 34, 144, 18, search, s -> { search = s; scrollRow = 0; rebuild(mx, my, mw, mh); });
        rebuild(mx, my, mw, mh);
    }

    private void rebuild(int mx, int my, int mw, int mh) {
        widgets.clear();
        widgets.add(new ZeinWidget(mx + mw - 56, my + 10, 20, 18, "^", () -> { if (scrollRow > 0) { scrollRow--; rebuild(mx, my, mw, mh); } }));
        widgets.add(new ZeinWidget(mx + mw - 32, my + 10, 20, 18, "v", () -> { scrollRow++; rebuild(mx, my, mw, mh); }));
        int tx = mx + 14;
        for (String t : new String[]{"All", "HUD", "PvP", "Optimize", "Theme"}) {
            int tw = Math.max(40, t.length() * 6 + 16);
            ZeinWidget tab = new ZeinWidget(tx, my + 34, tw, 18, t, () -> { activeTab = t; scrollRow = 0; rebuild(mx, my, mw, mh); });
            tab.active = activeTab.equals(t); widgets.add(tab); tx += tw + 5;
        }
        List<ModEntry> items = filtered();
        int cols = mw >= 460 ? 4 : 3, gap = 8, gridX = mx + 14, gridY = my + 60, gridW = mw - 28;
        int cardW = (gridW - gap * (cols - 1)) / cols, cardH = 48;
        int rowsVis = Math.max(2, (mh - 102) / (cardH + gap));
        int maxScroll = Math.max(0, ((items.size() + cols - 1) / cols) - rowsVis);
        if (scrollRow > maxScroll) scrollRow = maxScroll;
        int start = scrollRow * cols, end = Math.min(items.size(), start + rowsVis * cols);
        for (int i = start; i < end; i++) {
            ModEntry mod = items.get(i); int idx = i - start, col = idx % cols, row = idx / cols;
            int cx = gridX + col * (cardW + gap), cy = gridY + row * (cardH + gap);
            boolean on = mod.get.getAsBoolean();
            ZeinWidget card = new ZeinWidget(cx, cy, cardW, cardH, mod.name, () -> { mod.set.accept(!mod.get.getAsBoolean()); ZeinConfig.save(); rebuild(mx, my, mw, mh); });
            card.sub = mod.cat; card.badge = on ? "Enabled" : "Disabled"; card.active = on; card.tooltip = mod.desc;
            card.onSecondary = () -> settingsTarget = mod;
            widgets.add(card);
            ZeinWidget gear = new ZeinWidget(cx + 6, cy + cardH - 18, 16, 13, "=", () -> settingsTarget = (settingsTarget == mod) ? null : mod);
            gear.tooltip = "Module details"; widgets.add(gear);
        }
        int fy = my + mh - 30;
        widgets.add(new ZeinWidget(mx + 14, fy, 84, 20, "HUD Editor", () -> { if (ZeinState.bridge != null) ZeinState.bridge.openScreen(new ZeinHudEditorScreen(this)); }));
        widgets.add(new ZeinWidget(mx + 104, fy, 78, 20, "Wardrobe", () -> { if (ZeinState.bridge != null) ZeinState.bridge.openScreen(new ZeinWardrobeScreen(this)); }));
        widgets.add(new ZeinWidget(mx + mw / 2 - 20, fy, 92, 20, "Reset Defaults", () -> { ZeinConfig.resetDefaults(); rebuild(mx, my, mw, mh); }));
        ZeinWidget save = new ZeinWidget(mx + mw - 102, fy, 88, 20, "Save & Close", this::onClose);
        save.accent = true; widgets.add(save);
    }

    @Override
    public void render(ZeinGfx g, int mx, int my, float delta) {
        ZeinTheme.drawBackdrop(g, false);
        int mw = Math.min(640, width - 20), mh = Math.min(350, height - 20), x = (width - mw) / 2, y = (height - mh) / 2;
        ZeinTheme.drawGlassPanel(g, x, y, mw, mh, true);
        ZeinTheme.drawBadgeLogo(g, x + 14, y + 9, 18);
        g.text("ZeinClient Mod Menu", x + 38, y + 10, ZeinTheme.TEXT_WHITE);
        g.text("Tap card to toggle  •  [=] info  •  Scroll for more", x + 38, y + 20, ZeinTheme.TEXT_MUTED);
        renderWidgets(g, mx, my);
        if (settingsTarget != null) {
            int sw = 240, sh = 66, sx = (width - sw) / 2, sy = y + mh - sh - 36;
            ZeinTheme.drawGlassPanel(g, sx, sy, sw, sh, true);
            g.text(settingsTarget.name + " (" + settingsTarget.cat + ")", sx + 10, sy + 10, ZeinTheme.ACCENT_CYAN);
            g.text(settingsTarget.desc, sx + 10, sy + 24, ZeinTheme.TEXT_WHITE);
            g.text("Tap anywhere to dismiss", sx + 10, sy + 44, ZeinTheme.TEXT_MUTED);
        }
    }
    @Override public boolean mouseClicked(double mx, double my, int btn) { if (settingsTarget != null) { settingsTarget = null; return true; } return super.mouseClicked(mx, my, btn); }
    @Override public boolean mouseScrolled(double mx, double my, double dy) {
        int mw = Math.min(640, width - 20), mh = Math.min(350, height - 20);
        if (dy < 0) scrollRow++; else if (dy > 0 && scrollRow > 0) scrollRow--;
        rebuild((width - mw) / 2, (height - mh) / 2, mw, mh); return true;
    }
    @Override public void onClose() { ZeinConfig.save(); if (parent != null && ZeinState.bridge != null) ZeinState.bridge.openScreen(parent); else super.onClose(); }
}
