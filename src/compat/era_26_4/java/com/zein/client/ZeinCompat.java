package com.zein.client;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.client.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
public class ZeinCompat implements ZeinBridge {
    @Override public void openScreen(ZeinScreenLogic l) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new ZeinScreenHost(l)); }
    @Override public void openVanillaTitle() { ZeinState.bypassTitleOnce = true; Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new TitleScreen()); }
    @Override public void openSingleplayer(Object p) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new SelectWorldScreen((Screen) p)); }
    @Override public void openMultiplayer(Object p) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new JoinMultiplayerScreen((Screen) p)); }
    @Override public void openRealms(Object p) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new RealmsMainScreen((Screen) p)); }
    @Override public void openOptions(Object p) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(new OptionsScreen((Screen) p, mc.options, false)); }
    @Override public void closeScreen(Object s) { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen((s instanceof ZeinScreenHost h) ? h.vanillaParent : null); }
    @Override public boolean isHudHidden(Minecraft mc) { return mc.gui.hud.isHidden(); }
    @Override public boolean hasOpenScreen(Minecraft mc) { return mc.gui.screen() != null; }
    @Override public String getBiomeName(Minecraft mc) {
        if (mc.level == null || mc.player == null) return "plains";
        return mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> {
            String s = k.toString(); int p = Math.max(s.lastIndexOf('/'), s.lastIndexOf(':'));
            return p >= 0 && p + 1 < s.length() - 1 ? s.substring(p + 1, s.length() - 1).trim() : s;
        }).orElse("plains");
    }
    @Override public String getMcVersion() { return "26.4.1"; }
    @Override @SuppressWarnings({"unchecked","rawtypes"}) public void setParticlesMinimal(Minecraft mc, boolean m) {
        try { Enum e = mc.options.particles().get(); ((OptionInstance) mc.options.particles()).set(Enum.valueOf(e.getDeclaringClass(), "MINIMAL")); } catch (Throwable ignored) {}
    }
    @Override @SuppressWarnings({"unchecked","rawtypes"}) public void setCloudsOff(Minecraft mc, boolean o) {
        try { Enum e = mc.options.cloudStatus().get(); ((OptionInstance) mc.options.cloudStatus()).set(Enum.valueOf(e.getDeclaringClass(), "OFF")); } catch (Throwable ignored) {}
    }
}
