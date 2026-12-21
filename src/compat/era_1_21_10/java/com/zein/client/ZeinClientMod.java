package com.zein.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.minecraft.resources.ResourceLocation;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
public class ZeinClientMod implements ClientModInitializer {
    public static KeyMapping menuKey, zoomKey;
    @Override public void onInitializeClient() {
        ZeinConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.zeinclient.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.zeinclient.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, KeyMapping.Category.MISC));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ResourceLocation.fromNamespaceAndPath("zeinclient","hud"), (g, tc) -> ZeinHud.render(g));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ZeinState.tick(mc);
            ZeinState.zooming = zoomKey.isDown();
            while (menuKey.consumeClick()) mc.setScreen(new ZeinConfigScreen(null));
        });
        ScreenEvents.AFTER_INIT.register((mc, scr, sw, sh) -> {
            if (scr instanceof PauseScreen || scr instanceof TitleScreen) {
                Screens.getButtons(scr).add(Button.builder(Component.literal("ZeinClient"), b -> mc.setScreen(new ZeinConfigScreen(scr))).bounds(6, 6, 84, 20).build());
            }
        });
    }
}
