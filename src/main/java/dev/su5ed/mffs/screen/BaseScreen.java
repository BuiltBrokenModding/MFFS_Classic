package dev.su5ed.mffs.screen;

import dev.su5ed.mffs.util.ModUtil;
import dev.su5ed.mffs.util.TooltipSlot;
import dev.su5ed.mffs.util.inventory.ColoredSlot;
import dev.su5ed.mffs.util.inventory.SlotActive;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import one.util.streamex.StreamEx;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class BaseScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final Identifier background;
    private final List<TooltipCoordinate> tooltips = new ArrayList<>();

    public BaseScreen(T menu, Inventory playerInventory, Component title, Identifier background) {
        super(menu, playerInventory, title, 176, 217);

        this.background = background;
        this.height = 217;
    }

    @Override
    protected void init() {
        super.init();

        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : this.menu.slots) {
            widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)) {
                @Override
                public boolean isActive() {
                    return super.isActive() && (!(slot instanceof SlotActive slotActive) || !slotActive.isDisabled());
                }
            });
        }
        setSlotWidgets(widgets);
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double x, double y) {
        List<? extends GuiEventListener> children = this.children();
        for (int i = children.size() - 1; i >= 0; i--) {
            GuiEventListener child = children.get(i);
            if (child instanceof SlotGroup group) {
                for (SlotWidget slot : group.children()) {
                    if (slot.isMouseOver(x, y)) {
                        return Optional.of(group);
                    }
                }
            } else if (child.isMouseOver(x, y)) {
                return Optional.of(child);
            }
        }
        return Optional.empty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.extractTooltip(graphics);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);
        guiGraphics.blit(GuiPipeline.TEXTURED, this.background, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    protected void extractTooltip(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        Slot hoveredSlot = this.getRawHoveredSlot();
        if (this.menu.getCarried().isEmpty() && hoveredSlot instanceof TooltipSlot tooltipSlot && !hoveredSlot.hasItem()) {
            List<ClientTooltipComponent> clientTooltips = tooltipSlot.getTooltips().stream()
                .map(t -> ClientTooltipComponent.create(t.getVisualOrderText()))
                .toList();
            if (!clientTooltips.isEmpty()) {
                guiGraphics.tooltip(this.font, clientTooltips, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, 0);
            }
        } else if (!this.tooltips.isEmpty()) {
            StreamEx.of(this.tooltips)
                .filter(coord -> isHovering(coord.x, coord.y, coord.width, coord.height, mouseX, mouseY))
                .forEach(coord -> {
                    ClientTooltipComponent tooltip = ClientTooltipComponent.create(coord.tooltip.getVisualOrderText());
                    guiGraphics.tooltip(this.font, List.of(tooltip), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, 0);
                });
        }

        this.tooltips.clear();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {
        guiGraphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, GuiColors.DARK_GREY, false);
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor graphics) {
        super.extractSlots(graphics);

        for (Slot slot : this.menu.slots) {
            if (slot.isActive() && slot instanceof ColoredSlot colored && colored.shouldTint()) {
                int x = this.leftPos + slot.x;
                int y = this.topPos + slot.y;
                graphics.fill(x - 1, y - 1, x + 17, y + 17, colored.getTintColor());
            }
        }
    }

    protected void drawWithTooltip(GuiGraphicsExtractor guiGraphics, float x, float y, int color, String name, Object... args) {
        drawWithTooltip(guiGraphics, x, y, color, ModUtil.translate("screen", name, args), ModUtil.translate("screen", name + ".tooltip"));
    }

    protected void drawWithTooltip(GuiGraphicsExtractor guiGraphics, float x, float y, int color, Component message, Component tooltip) {
        String text = message.getString();
        int width = this.font.width(text);
        int height = this.font.lineHeight;

        guiGraphics.text(this.font, text, (int) x, (int) y, color, false);
        this.tooltips.add(new TooltipCoordinate((int) x, (int) y, width, height, tooltip));
    }

    public record TooltipCoordinate(int x, int y, int width, int height, Component tooltip) {
    }
}
