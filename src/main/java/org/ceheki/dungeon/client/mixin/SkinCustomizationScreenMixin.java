package org.ceheki.dungeon.client.mixin;

import java.util.Collections;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.ceheki.dungeon.client.DgSettingsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net/minecraft/client/gui/screens/options/SkinCustomizationScreen")
public abstract class SkinCustomizationScreenMixin extends OptionsSubScreen {
    private SkinCustomizationScreenMixin(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    protected void addOptionsDungeon(CallbackInfo ci) {
        if (this.list == null) return;

        this.list.addSmall(
                Collections.singletonList(
                        Button.builder(
                                        Component.literal("Dungeon"),
                                        btn ->
                                                this.minecraft.setScreenAndShow(
                                                        new DgSettingsScreen(this)))
                                .build()));
    }
}
