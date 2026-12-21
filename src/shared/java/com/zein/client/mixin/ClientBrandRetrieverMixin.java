package com.zein.client.mixin;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ClientBrandRetriever.class)
public class ClientBrandRetrieverMixin {
    @Inject(method="getClientModName",at=@At("HEAD"),cancellable=true,remap=false)
    private static void zc$brand(CallbackInfoReturnable<String> cir) { cir.setReturnValue("zeinclient"); }
}
