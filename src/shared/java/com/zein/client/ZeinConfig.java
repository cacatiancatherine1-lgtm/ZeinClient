package com.zein.client;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*; import java.nio.file.*; import java.util.*;
public class ZeinConfig {
    public static boolean showHud=true, showFps=true, showPing=true, showCoords=true, showNetherCoords=false, showBiome=false, showClock=false, showCompass=false, showSpeedometer=false, showMemory=false, showServerIp=true, showCps=true, showKeystrokes=true, showArmor=true, showDurabilityPct=true, showPotions=true, showSession=false, showCrosshair=false;
    public static boolean showHealthHud=false, toggleSprint=true, toggleSneak=false, lowFire=true, lowShield=false, noHurtCam=true, noPumpkin=true, showReach=false, showCombo=false, showTotem=false, showArrows=false, showPearlGap=false, zoom=true, freelook=false;
    public static boolean zeinBoost=true, dynamicFps=true, fullbright=false, lowParticles=false, noFog=false, clearWeather=false, noClouds=false, cleanOverlays=true, ramCleaner=true, noViewBob=false;
    public static boolean tabNameText=true, customBg=true, guiTheme=true, invTheme=true, titleUi=true, hudSnap=true, showOthersCosmetics=true;
    public static String featuredServer="play.zeinclient.net", equippedCape="Cyber Cyan Cape", equippedWings="None", equippedPet="None", equippedHat="Frost Crown", equippedAura="Cyan Pulse", equippedTag="[ZEIN]";
    private static final Map<String, float[]> HUD = new HashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zeinclient.properties");
    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            for (var f : ZeinConfig.class.getFields()) {
                if (f.getType() == boolean.class) f.setBoolean(null, Boolean.parseBoolean(p.getProperty(f.getName(), Boolean.toString(f.getBoolean(null)))));
                else if (f.getType() == String.class) f.set(null, p.getProperty(f.getName(), (String) f.get(null)));
            }
            HUD.clear();
            for (String k : p.stringPropertyNames()) if (k.startsWith("hud.")) {
                String[] a = p.getProperty(k, "").split(",");
                if (a.length == 3) try { HUD.put(k.substring(4), new float[]{Float.parseFloat(a[0]), Float.parseFloat(a[1]), Float.parseFloat(a[2])}); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }
    public static void save() {
        Properties p = new Properties();
        try {
            for (var f : ZeinConfig.class.getFields()) {
                if (f.getType() == boolean.class) p.setProperty(f.getName(), Boolean.toString(f.getBoolean(null)));
                else if (f.getType() == String.class) p.setProperty(f.getName(), (String) f.get(null));
            }
        } catch (Exception ignored) {}
        for (var e : HUD.entrySet()) p.setProperty("hud." + e.getKey(), String.format(Locale.US, "%.1f,%.1f,%.2f", e.getValue()[0], e.getValue()[1], e.getValue()[2]));
        try { Files.createDirectories(FILE.getParent()); try (OutputStream o = Files.newOutputStream(FILE)) { p.store(o, "ZeinClient Config"); } } catch (IOException ignored) {}
    }
    public static int getHudX(String id, int d) { float[] v = HUD.get(id); return v != null ? Math.round(v[0]) : d; }
    public static int getHudY(String id, int d) { float[] v = HUD.get(id); return v != null ? Math.round(v[1]) : d; }
    public static float getHudScale(String id) { float[] v = HUD.get(id); return v != null ? v[2] : 1.0f; }
    public static void setHud(String id, float x, float y, float s) { HUD.put(id, new float[]{Math.max(2, x), Math.max(2, y), Math.max(0.6f, Math.min(2.0f, s))}); }
    public static void resetHud() { HUD.clear(); save(); }
    public static void resetDefaults() {
        showHud=true; showFps=true; showPing=true; showCoords=true; showNetherCoords=false; showBiome=false; showClock=false; showCompass=false; showSpeedometer=false; showMemory=false; showServerIp=true; showCps=true; showKeystrokes=true; showArmor=true; showDurabilityPct=true; showPotions=true; showSession=false; showCrosshair=false;
        showHealthHud=false; toggleSprint=true; toggleSneak=false; lowFire=true; lowShield=false; noHurtCam=true; noPumpkin=true; showReach=false; showCombo=false; showTotem=false; showArrows=false; showPearlGap=false; zoom=true; freelook=false;
        zeinBoost=true; dynamicFps=true; fullbright=false; lowParticles=false; noFog=false; clearWeather=false; noClouds=false; cleanOverlays=true; ramCleaner=true; noViewBob=false;
        tabNameText=true; customBg=true; guiTheme=true; invTheme=true; titleUi=true; hudSnap=true; showOthersCosmetics=true;
        resetHud();
    }
}
