package org.uiop.easyplacefix.Mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.uiop.easyplacefix.IClientPlayerInteractionManager;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class MixinClientPlayerInteractionManager implements IClientPlayerInteractionManager {
    @Shadow
    private void syncSelectedSlot() {
        throw new AssertionError();
    }

    @Shadow
    private ActionResult interactBlockInternal(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult) {
        throw new AssertionError();
    }

    @Override
    public void syn2(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult) {
        this.interactBlockInternal(player, hand, hitResult);
    }

    @Override
    public void syn() {
        this.syncSelectedSlot();
    }
}
