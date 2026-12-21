package com.zein.client.mixin;
import com.zein.client.*;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public class GameRendererZoomDoubleMixin {
    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void zc$zoom(CallbackInfoReturnable<Double> cir) { if (ZeinConfig.zoom && ZeinState.zooming) cir.setReturnValue(cir.getReturnValue()*0.28D); }
}
