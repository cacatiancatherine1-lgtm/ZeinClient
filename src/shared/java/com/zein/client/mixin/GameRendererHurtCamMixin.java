package com.zein.client.mixin;
import com.zein.client.ZeinConfig;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GameRenderer.class)
public class GameRendererHurtCamMixin {
    @Inject(method="bobHurt",at=@At("HEAD"),cancellable=true)
    private void zc$nhc(CallbackInfo ci) { if (ZeinConfig.noHurtCam) ci.cancel(); }
}
