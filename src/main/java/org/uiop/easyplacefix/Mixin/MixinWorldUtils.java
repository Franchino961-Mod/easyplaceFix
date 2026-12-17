package org.uiop.easyplacefix.Mixin;

import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.litematica.util.RayTraceUtils;
import fi.dy.masa.litematica.util.WorldUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.uiop.easyplacefix.config.easyPlacefixConfig;

import static org.uiop.easyplacefix.until.doEasyPlace.doEasyPlace2;

@Mixin(value = WorldUtils.class, remap = false)
public abstract class MixinWorldUtils {
    @Inject(method = "doEasyPlaceAction", at = @At(value = "INVOKE", target = "Lfi/dy/masa/litematica/util/RayTraceUtils$RayTraceWrapper;getHitType()Lfi/dy/masa/litematica/util/RayTraceUtils$RayTraceWrapper$HitType;", ordinal = 0), cancellable = true, remap = false)
    private static void easyPlaceFix$handlePlacement(
            MinecraftClient mc,
            CallbackInfoReturnable<ActionResult> cir,
            @Local RayTraceUtils.RayTraceWrapper traceWrapper
    ) {
        if (easyPlacefixConfig.ENABLE_FIX.getBooleanValue()) {
            cir.setReturnValue(doEasyPlace2(mc, traceWrapper));
        }
    }
}
