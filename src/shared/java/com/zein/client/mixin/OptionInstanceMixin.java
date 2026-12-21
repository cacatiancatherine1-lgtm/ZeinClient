package com.zein.client.mixin;
import com.zein.client.ZeinConfig;
import net.minecraft.client.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(OptionInstance.class)
public class OptionInstanceMixin {
    @Inject(method="get",at=@At("RETURN"),cancellable=true)
    private void zc$fb(CallbackInfoReturnable<Object> cir) {
        if (ZeinConfig.fullbright) { Minecraft mc = Minecraft.getInstance(); if (mc!=null && mc.options!=null && (Object)this==mc.options.gamma()) cir.setReturnValue(15.0); }
    }
}
