package dev.su5ed.mffs.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public abstract class BaseButton extends AbstractButton {
    private final Runnable onPress;

    public BaseButton(int x, int y, int width, int height, Runnable onPress) {
        super(x, y, width, height, Component.empty());

        this.onPress = onPress;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        this.onPress.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();

        Identifier widgetsLocation = SPRITES.get(this.active, this.isHovered());
        guiGraphics.blitSprite(GuiPipeline.TEXTURED, widgetsLocation, getX(), getY(), this.width, this.height, ARGB.white(this.alpha));

        extractForeground(guiGraphics, minecraft);
    }

    protected abstract void extractForeground(GuiGraphicsExtractor guiGraphics, Minecraft minecraft);

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
