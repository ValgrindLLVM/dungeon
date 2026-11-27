package org.ceheki.dungeon.client.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.ceheki.dungeon.client.DungeonClient;
import org.ceheki.dungeon.client.PunishmentSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// NOTES: this class disabled in mixins
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin(ClientLevel level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Unique public float lastKnownHealth = 0;

    @Inject(method = "tick", at = @At("TAIL"))
    public void tick(CallbackInfo ci) {
        this.lastKnownHealth = this.getHealth();
    }

    @Inject(method = "hurtTo(F)V", at = @At("HEAD"))
    public void onHurt(float newHealth, CallbackInfo ci) {
        double damage = this.lastKnownHealth - newHealth;
        if (damage > 0.8 && damage < 1000.0) {
            DungeonClient.wfManager.punish(
                    PunishmentSource.Damage, Math.min(damage / 20.0, 1.0), 500);
            DungeonClient.wfManager.commit();
        }
    }
}
