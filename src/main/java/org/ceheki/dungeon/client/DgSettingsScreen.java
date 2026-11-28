package org.ceheki.dungeon.client;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.ceheki.dungeon.client.config.DgChannelOptions;
import org.ceheki.dungeon.util.QRCodeWidget;
import org.ceheki.dungeon.util.ScrollableLayoutTab;

public class DgSettingsScreen extends Screen {
    private Screen previous_screen = null;
    private HeaderAndFooterLayout layout;

    private final TabManager tabManager =
            new TabManager(this::addRenderableWidget, this::removeWidget);
    private TabNavigationBar tabNavigationBar;

    public DgSettingsScreen(Screen previous_screen) {
        super(Component.literal("DG-Lab Settings"));
        this.previous_screen = previous_screen;
    }

    @Override
    protected void init() {
        super.init();

        this.layout = new HeaderAndFooterLayout(this);
        var generalSettingsTab = new DgSettingsScreen.GeneralSettingsTab(this.minecraft, 1);
        this.tabNavigationBar =
                TabNavigationBar.builder(this.tabManager, this.width)
                        .addTabs(generalSettingsTab, new ConnectionTab(this), new DevicesTab(this))
                        .build();
        this.addRenderableWidget(this.tabNavigationBar);
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal());
        footer.addChild(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .width(200)
                        .build());
        this.layout.visitWidgets(
                button -> {
                    button.setTabOrderGroup(1);
                    this.addRenderableWidget(button);
                });
        this.tabNavigationBar.selectTab(0, false);

        this.tabNavigationBar.arrangeElements();
        int tabAreaTop = this.tabNavigationBar.getRectangle().bottom();
        ScreenRectangle tabArea =
                new ScreenRectangle(
                        0,
                        tabAreaTop,
                        this.width,
                        this.height - this.layout.getFooterHeight() - tabAreaTop);
        this.tabManager.setTabArea(tabArea);
        generalSettingsTab.setMaxHeight(this.height - this.layout.getFooterHeight() - tabAreaTop);
        this.layout.setHeaderHeight(tabAreaTop);
        this.layout.arrangeElements();
    }

    @Override
    public void removed() {
        DungeonClient.options.save();
    }

    @Override
    public void onClose() {
        DungeonClient.options.save();
        if (this.previous_screen != null) this.minecraft.setScreenAndShow(this.previous_screen);
    }

    private static class GeneralSettingsTab extends ScrollableLayoutTab {
        public GeneralSettingsTab(Minecraft minecraft, int max_height) {
            super(
                    minecraft,
                    () -> {
                        var grid = new GridLayout(0, 0).spacing(3);
                        // sorry
                        grid.addChild(new StringWidget(Component.empty(), minecraft.font), 0, 0);
                        int rows = 1;
                        grid.addChild(
                                new StringWidget(
                                        Component.literal("Channel A")
                                                .withStyle(ChatFormatting.UNDERLINE),
                                        minecraft.font),
                                rows++,
                                0,
                                1,
                                2,
                                grid.newCellSettings().alignHorizontallyCenter());
                        DungeonClient.options.channelA().addToGridLayout(grid, rows);
                        rows += 1 + DgChannelOptions.ROWS_COUNT;
                        grid.addChild(
                                new StringWidget(
                                        Component.literal("Channel B")
                                                .withStyle(ChatFormatting.UNDERLINE),
                                        minecraft.font),
                                rows++,
                                0,
                                1,
                                2,
                                grid.newCellSettings().alignHorizontallyCenter());
                        DungeonClient.options.channelB().addToGridLayout(grid, rows);
                        rows += 1 + DgChannelOptions.ROWS_COUNT;
                        grid.addChild(
                                new StringWidget(
                                        Component.literal("Other options")
                                                .withStyle(ChatFormatting.UNDERLINE),
                                        minecraft.font),
                                rows++,
                                0,
                                1,
                                2,
                                grid.newCellSettings().alignHorizontallyCenter());
                        DungeonClient.options.other().addToGridLayout(grid, rows);
                        return grid;
                    },
                    max_height);
        }

        public void setMaxHeight(int maxHeight) {
            this.layout.setMaxHeight(maxHeight);
            this.layout.arrangeElements();
        }

        @Override
        public Component getTabTitle() {
            return Component.literal("Gameplay");
        }
    }

    private static class ConnectionTab extends GridLayoutTab {
        private QRCodeWidget qrCodeWidget;
        private EditBox ipEdit;

        private static String getQrContentByIpAddress(String ip) {
            return "https://dungeon-lab.cn/s/?v=1&action=socket&url="
                    + "ws%3A%2F%2F"
                    + ip
                    + ":"
                    + DungeonClient.getCurrentPort()
                    + "%2Fv4%2F%3Ftid%3D"
                    + "12345";
        }

        private static String getQrClipboardContentByIpAddress(String ip) {
            return "ws://" + ip + ":" + DungeonClient.getCurrentPort() + "/v4?tid=12345";
        }

        public ConnectionTab(DgSettingsScreen dg) {
            super(Component.literal("Server"));
            var helper = this.layout.spacing(8).createRowHelper(1);
            helper.addChild(new StringWidget(Component.literal("Server IP:"), dg.minecraft.font));

            var ipAddr =
                    Optional.ofNullable(DungeonClient.options.other().initialServerIp)
                            .orElse("127.0.0.1");

            this.ipEdit = new EditBox(dg.minecraft.font, 100, 22, Component.empty());
            this.ipEdit.setValue(ipAddr);
            var applyButton =
                    Button.builder(Component.literal("Apply"), this::applyIpAddressValue).build();
            var ipLayout = LinearLayout.horizontal().spacing(3);
            ipLayout.addChild(this.ipEdit);
            ipLayout.addChild(applyButton);
            helper.addChild(ipLayout);

            this.qrCodeWidget = new QRCodeWidget(0, 0, 150, getQrContentByIpAddress(ipAddr));
            this.qrCodeWidget.clipboardContent =
                    getQrClipboardContentByIpAddress(ipEdit.getValue());
            helper.addChild(this.qrCodeWidget, helper.newCellSettings().alignHorizontallyCenter());

            this.layout.arrangeElements();
        }

        private void applyIpAddressValue(Button _b) {
            DungeonClient.options.other().initialServerIp = ipEdit.getValue();
            this.qrCodeWidget.setText(getQrContentByIpAddress(ipEdit.getValue()));
            this.qrCodeWidget.clipboardContent =
                    getQrClipboardContentByIpAddress(ipEdit.getValue());
        }
    }

    private static class DevicesTab extends GridLayoutTab {
        private final Font font;

        public DevicesTab(DgSettingsScreen dg) {
            super(Component.literal("Devices"));
            this.font = dg.getFont();
            updateSlots();
        }

        private void updateSlots() {
            var helper = this.layout.createRowHelper(1);

            if (DungeonClient.isConnected()) {
                for (var d : DungeonClient.getDevices()) {
                    String slotId = d.slotId();
                    var checkbox =
                            Checkbox.builder(d.toComponent(), this.font)
                                    .selected(DungeonClient.enabledDevices.contains(slotId))
                                    .onValueChange(
                                            (_e, val) -> {
                                                if (val) DungeonClient.enabledDevices.add(slotId);
                                                else DungeonClient.enabledDevices.remove(slotId);
                                            })
                                    .build();
                    helper.addChild(checkbox);
                }
            } else {
                helper.addChild(
                        new LoadingDotsWidget(
                                this.font, Component.literal("Waiting for connection...")),
                        helper.newCellSettings().alignHorizontallyCenter());
            }
        }
    }
}
