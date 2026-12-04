package com.george_vi.electroenergetics.content.electrical_panel.link;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.zurrtum.create.client.foundation.gui.menu.AbstractSimiContainerScreen;
import com.zurrtum.create.foundation.gui.menu.GhostItemMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.List;

public abstract class AbstractLinkScreen<T extends AbstractLinkMenu> extends AbstractSimiContainerScreen<T> {

    public AbstractLinkScreen(T container, Inventory inv, Component title, int width, int height) {
        super(container, inv, title, width, height);
    }

    @Override
    protected void extractTooltip(@NotNull GuiGraphicsExtractor graphics, int x, int y) {
        if (!menu.getCarried()
                .isEmpty() || this.hoveredSlot == null || hoveredSlot.container == menu.playerInventory) {
            super.extractTooltip(graphics, x, y);
            return;
        }

        List<Component> list = new LinkedList<>();
        if (hoveredSlot.hasItem())
            list = getTooltipFromContainerItem(hoveredSlot.getItem());

        graphics.setComponentTooltipForNextFrame(font, addToTooltip(list, hoveredSlot.getContainerSlot()), x, y);
    }

    private List<Component> addToTooltip(List<Component> list, int slot) {
        if (slot >= 0 && slot < slots())
            list.add(CEELang.translateDirect("electrical_panel_linking.frequency_slot_" + slot % 2)
                    .withStyle(ChatFormatting.GOLD));
        return list;
    }

    public abstract int slots();
}
