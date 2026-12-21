package com.zein.client;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*; import java.nio.file.*; import java.util.Properties;
public class ZeinConfig {
    public static boolean showHud=true, showFps=true, showPing=true, showCoords=true, showCps=true, showKeystrokes=true, showArmor=true, showPotions=true;
    public static boolean toggleSprint=true, fullbright=false, zoom=true, noHurtCam=true;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zeinclient.properties");
    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            showHud=b(p,"showHud",true); showFps=b(p,"showFps",true); showPing=b(p,"showPing",true); showCoords=b(p,"showCoords",true);
            showCps=b(p,"showCps",true); showKeystrokes=b(p,"showKeystrokes",true); showArmor=b(p,"showArmor",true); showPotions=b(p,"showPotions",true);
            toggleSprint=b(p,"toggleSprint",true); fullbright=b(p,"fullbright",false); zoom=b(p,"zoom",true); noHurtCam=b(p,"noHurtCam",true);
        } catch (IOException ignored) {}
    }
    private static boolean b(Properties p, String k, boolean d) { return Boolean.parseBoolean(p.getProperty(k, Boolean.toString(d))); }
    public static void save() {
        Properties p = new Properties();
        p.setProperty("showHud",""+showHud); p.setProperty("showFps",""+showFps); p.setProperty("showPing",""+showPing); p.setProperty("showCoords",""+showCoords);
        p.setProperty("showCps",""+showCps); p.setProperty("showKeystrokes",""+showKeystrokes); p.setProperty("showArmor",""+showArmor); p.setProperty("showPotions",""+showPotions);
        p.setProperty("toggleSprint",""+toggleSprint); p.setProperty("fullbright",""+fullbright); p.setProperty("zoom",""+zoom); p.setProperty("noHurtCam",""+noHurtCam);
        try { Files.createDirectories(FILE.getParent()); try (OutputStream o = Files.newOutputStream(FILE)) { p.store(o, "ZeinClient Config"); } } catch (IOException ignored) {}
    }
}
