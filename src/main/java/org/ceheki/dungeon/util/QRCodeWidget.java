package org.ceheki.dungeon.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.profiling.Profiler;

public class QRCodeWidget extends AbstractWidget {
    private BitMatrix qrCode;
    public String clipboardContent = null;

    public void setText(String text) {
        this.qrCode = generate(text);
    }

    public QRCodeWidget(int x, int y, int size, String content) {
        super(x, y, size, size, Component.empty());
        this.setText(content);
    }

    private static BitMatrix generate(String content) {

        HashMap<EncodeHintType, Object> hints = new HashMap<>();

        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);

        hints.put(EncodeHintType.MARGIN, 0);

        QRCodeWriter writer = new QRCodeWriter();

        try {
            return writer.encode(content, BarcodeFormat.QR_CODE, 1, 1, hints);
        } catch (WriterException e) {
            return null;
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (this.clipboardContent == null) return;
        var client = Minecraft.getInstance();
        var kb = client.keyboardHandler;
        kb.setClipboard(this.clipboardContent);
        SystemToast.add(
                client.gui.toastManager(),
                SystemToast.SystemToastId.NARRATOR_TOGGLE,
                Component.literal("Content copied to clipboard"),
                Component.literal("You can now paste it to DG-Lab 4"));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        var profiler = Profiler.get();
        profiler.push("qrcode");

        int scale = this.getHeight() / (2 + this.qrCode.getHeight());
        int scaledSize = Math.min((2 + this.qrCode.getHeight()) * scale, this.getHeight());

        graphics.fill(
                this.getX(),
                this.getY(),
                this.getX() + scaledSize,
                this.getY() + scaledSize,
                0xffffffff);

        // super fast and optimized drawing method (-14 fps)
        for (int y = 0; y < this.qrCode.getHeight(); y++) {
            for (int x = 0; x < this.qrCode.getWidth(); x++) {
                int actualX = this.getX() + (x + 1) * scale;
                int actualY = this.getY() + (y + 1) * scale;
                if (this.qrCode.get(x, y))
                    graphics.fill(actualX, actualY, actualX + scale, actualY + scale, 0xff000000);
            }
        }

        profiler.pop();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}
}
