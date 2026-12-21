package com.zein.client;
import net.minecraft.client.Minecraft;
public interface ZeinBridge {
    void openScreen(ZeinScreenLogic logic);
    void openVanillaTitle();
    void openSingleplayer(Object parentScreen);
    void openMultiplayer(Object parentScreen);
    void openRealms(Object parentScreen);
    void openOptions(Object parentScreen);
    void closeScreen(Object screen);
    boolean isHudHidden(Minecraft mc);
    boolean hasOpenScreen(Minecraft mc);
    String getBiomeName(Minecraft mc);
    String getMcVersion();
    void setParticlesMinimal(Minecraft mc, boolean minimal);
    void setCloudsOff(Minecraft mc, boolean off);
}
