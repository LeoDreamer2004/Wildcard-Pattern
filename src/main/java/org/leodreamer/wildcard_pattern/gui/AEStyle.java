package org.leodreamer.wildcard_pattern.gui;

import appeng.client.gui.Icon;
import appeng.client.gui.style.BackgroundGenerator;
import appeng.client.gui.style.Blitter;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class AEStyle {

    private static final ResourceLocation WIDGETS = new ResourceLocation("minecraft", "textures/gui/widgets.png");

    public static final int TEXT = 0xFF303044;
    public static final int TITLE = 0xFFE0E0E0;
    public static final IGuiTexture PANEL = (graphics, mouseX, mouseY, x, y, width, height) -> {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BackgroundGenerator.draw(width, height, graphics, (int) x, (int) y);
    };
    public static final IGuiTexture INSET = new ResourceBorderTexture("ae2:textures/guis/background.png", 256, 256, 4, 4);
    public static final IGuiTexture SLOT = (graphics, mouseX, mouseY, x, y, width, height) -> {
        Icon.SLOT_BACKGROUND.getBlitter().dest((int) x, (int) y, width, height).blit(graphics);
        drawBorder(graphics, (int) x, (int) y, width, height, 0xFF373748, 0xFFF0F0F3);
    };
    public static final IGuiTexture TAG_ROW = frame(0xFF55406C, 0xFF30263D, 0xFF806394);
    public static final IGuiTexture ITEM_ROW = frame(0xFF344E58, 0xFF20353D, 0xFF52737D);
    public static final IGuiTexture BUTTON = buttonBackground(66);
    public static final IGuiTexture HOVER = buttonBackground(86);
    public static final IGuiTexture DISABLED = buttonBackground(46);

    private AEStyle() {}

    public static ButtonWidget button(int x, int y, int width, String label, Runnable action) {
        return new ButtonWidget(x, y, width, 18, click -> action.run())
            .setButtonTexture(BUTTON, new TextTexture(label).setColor(0xFFFFFFFF))
            .setHoverTexture(HOVER, new TextTexture(label).setColor(0xFFFFFFFF));
    }

    public static ButtonWidget iconButton(int x, int y, Icon icon, Runnable action) {
        return new ButtonWidget(x, y, 18, 18, click -> action.run())
            .setButtonTexture(icon(Icon.TOOLBAR_BUTTON_BACKGROUND), icon(icon))
            .setHoverTexture(icon(Icon.TOOLBAR_BUTTON_BACKGROUND), icon(icon));
    }

    public static IGuiTexture icon(Icon icon) {
        return (graphics, mouseX, mouseY, x, y, width, height) -> {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            icon.getBlitter().dest((int) x, (int) y, width, height).blit(graphics);
        };
    }

    private static IGuiTexture buttonBackground(int sourceY) {
        return (graphics, mouseX, mouseY, x, y, width, height) -> {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            int left = width / 2;
            Blitter.texture(WIDGETS).src(0, sourceY, left, 20)
                .dest((int) x, (int) y, left, height).blit(graphics);
            Blitter.texture(WIDGETS).src(200 - width + left, sourceY, width - left, 20)
                .dest((int) x + left, (int) y, width - left, height).blit(graphics);
        };
    }

    private static IGuiTexture frame(int background, int dark, int light) {
        return (graphics, mouseX, mouseY, x, y, width, height) ->
            drawFrame(graphics, (int) x, (int) y, width, height, background, dark, light);
    }

    private static void drawFrame(GuiGraphics graphics, int x, int y, int width, int height,
                                  int background, int dark, int light) {
        graphics.fill(x, y, x + width, y + height, background);
        drawBorder(graphics, x, y, width, height, dark, light);
    }

    private static void drawBorder(GuiGraphics graphics, int x, int y, int width, int height, int dark, int light) {
        graphics.fill(x, y, x + width, y + 1, dark);
        graphics.fill(x, y, x + 1, y + height, dark);
        graphics.fill(x + 1, y + height - 1, x + width, y + height, light);
        graphics.fill(x + width - 1, y + 1, x + width, y + height, light);
    }
}
