package com.zein.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
public class ZeinClientMod implements ClientModInitializer {
    public static KeyMapping menuKey, zoomKey;
    @Override public void onInitializeClient() {
        ZeinConfig.load();
        ZeinState.bridge = new ZeinCompat();
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.zeinclient.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC)); zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.zeinclient.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, KeyMapping.Category.MISC));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("zeinclient","hud"), (g, tc) -> ZeinHud.render(g));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ZeinState.tick(mc);
            ZeinState.zooming = zoomKey.isDown();
            while (menuKey.consumeClick()) mc.gui.setScreen(new ZeinScreenHost(new ZeinModMenuScreen(null)));
        });
        ScreenEvents.AFTER_INIT.register((mc, scr, sw, sh) -> {
            if (scr instanceof TitleScreen) {
                if (ZeinConfig.titleUi && !ZeinState.bypassTitleOnce) {
                    mc.execute(() -> mc.gui.setScreen(new ZeinScreenHost(new ZeinTitleScreen())));
                    return;
                }
                ZeinState.bypassTitleOnce = false;
                Screens.getWidgets(scr).add(Button.builder(Component.literal("ZeinClient"), b -> mc.gui.setScreen(new ZeinScreenHost(new ZeinModMenuScreen(null), scr))).bounds(6, 6, 84, 20).build());
            } else if (scr instanceof PauseScreen) {
                Screens.getWidgets(scr).add(Button.builder(Component.literal("ZeinClient"), b -> mc.gui.setScreen(new ZeinScreenHost(new ZeinModMenuScreen(null), scr))).bounds(6, 6, 84, 20).build());
            }
        });
    }
}
