package org.ceheki.dungeon.client.mixin;

import org.ceheki.dungeon.client.DungeonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net/minecraft/client/gui/Gui")
public abstract class GuiMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    protected void tick(CallbackInfo ci) {
        DungeonClient.onPeriod();
    }
}
