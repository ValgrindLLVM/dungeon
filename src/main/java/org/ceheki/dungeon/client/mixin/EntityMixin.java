package org.ceheki.dungeon.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.ceheki.dungeon.client.DungeonClient;
import org.ceheki.dungeon.client.PunishmentSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)V", at = @At("HEAD"))
    void onHurt(DamageSource source, float damage, CallbackInfo ci) {
        if ((Object) this != Minecraft.getInstance().player) return;
        if (damage < 0.0 || damage > 1000.0) return;
        var profiler = Profiler.get();
        profiler.push("dungeon_damage_commit");
        int duration = 500;
        if (damage > 15) duration += Math.max(300, (int) (damage - 15) * 10);
        DungeonClient.wfManager.punish(
                PunishmentSource.Damage, Math.min(damage / 20.0, 1.0), duration);
        DungeonClient.wfManager.commit();
        profiler.pop();
    }
}
