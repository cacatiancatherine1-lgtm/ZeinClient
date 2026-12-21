package com.zein.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.*;
public class ZeinConfigScreen extends Screen {
    private final Screen parent;
    public ZeinConfigScreen(Screen parent) { super(Component.literal("ZeinClient Settings")); this.parent = parent; }
    @Override protected void init() {
        int cx = this.width / 2, sy = 44;
        addT(cx - 155, sy, "HUD", () -> ZeinConfig.showHud, v -> ZeinConfig.showHud = v);
        addT(cx + 5, sy, "Toggle Sprint", () -> ZeinConfig.toggleSprint, v -> ZeinConfig.toggleSprint = v);
        addT(cx - 155, sy + 24, "FPS", () -> ZeinConfig.showFps, v -> ZeinConfig.showFps = v);
        addT(cx + 5, sy + 24, "Fullbright", () -> ZeinConfig.fullbright, v -> ZeinConfig.fullbright = v);
        addT(cx - 155, sy + 48, "Ping", () -> ZeinConfig.showPing, v -> ZeinConfig.showPing = v);
        addT(cx + 5, sy + 48, "Zoom (C)", () -> ZeinConfig.zoom, v -> ZeinConfig.zoom = v);
        addT(cx - 155, sy + 72, "Coords", () -> ZeinConfig.showCoords, v -> ZeinConfig.showCoords = v);
        addT(cx + 5, sy + 72, "No Hurt Cam", () -> ZeinConfig.noHurtCam, v -> ZeinConfig.noHurtCam = v);
        addT(cx - 155, sy + 96, "CPS", () -> ZeinConfig.showCps, v -> ZeinConfig.showCps = v);
        addT(cx + 5, sy + 96, "Armor HUD", () -> ZeinConfig.showArmor, v -> ZeinConfig.showArmor = v);
        addT(cx - 155, sy + 120, "Keystrokes", () -> ZeinConfig.showKeystrokes, v -> ZeinConfig.showKeystrokes = v);
        addT(cx + 5, sy + 120, "Potion HUD", () -> ZeinConfig.showPotions, v -> ZeinConfig.showPotions = v);
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(cx - 60, sy + 152, 120, 20).build());
    }
    private void addT(int x, int y, String lbl, BooleanSupplier get, Consumer<Boolean> set) {
        this.addRenderableWidget(Button.builder(Component.literal(lbl + ": " + (get.getAsBoolean() ? "ON" : "OFF")), b -> {
            boolean nv = !get.getAsBoolean(); set.accept(nv); ZeinConfig.save();
            b.setMessage(Component.literal(lbl + ": " + (nv ? "ON" : "OFF")));
        }).bounds(x, y, 150, 20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
        g.fill(0, 0, this.width, this.height, 0xAA07111F);
        super.extractRenderState(g, mx, my, d);
        Minecraft mc = Minecraft.getInstance();
        String t = "ZeinClient Settings";
        g.text(mc.font, t, (this.width - mc.font.width(t)) / 2, 18, 0xFF00E5FF);
    }
    @Override public void onClose() { Minecraft mc = Minecraft.getInstance(); mc.gui.setScreen(parent); }
}
