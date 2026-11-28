package org.ceheki.dungeon.util;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

// Stolen from https://mcsrc.dev/2/26.4-pre-1/net/minecraft/client/gui/components/tabs/GridLayoutTab
// AKA net/minecraft/client/gui/components/tabs/GridLayoutTab class
public class ScrollableLayoutTab implements Tab {
    protected final ScrollableLayout layout;

    public ScrollableLayoutTab(
            final Minecraft minecraft, final Supplier<Layout> layout, int max_height) {
        this.layout = new ScrollableLayout(minecraft, layout.get(), max_height);
    }

    @Override
    public void visitChildren(final Consumer<AbstractWidget> childrenConsumer) {
        this.layout.visitWidgets(childrenConsumer);
    }

    @Override
    public void doLayout(ScreenRectangle screenRectangle) {
        this.layout.arrangeElements();
        FrameLayout.alignInRectangle(this.layout, screenRectangle, 0.5F, 0.16666667F);
    }

    @Override
    public Component getTabTitle() {
        return Component.empty();
    }

    @Override
    public Component getTabExtraNarration() {
        return Component.empty();
    }
}
