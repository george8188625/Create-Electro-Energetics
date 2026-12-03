package com.george_vi.electroenergetics.content.electrical_panel.link;

import net.minecraft.world.inventory.Slot;

import com.george_vi.electroenergetics.CEEMenuTypes;
import com.zurrtum.create.foundation.gui.menu.GhostItemMenu;
import net.minecraft.world.entity.player.Inventory;
import com.zurrtum.create.infrastructure.items.ItemStackHandler;

public class ElectricalPanelLinkMenu extends AbstractLinkMenu {

    public ElectricalPanelLinkMenu(int id, Inventory inv, ElectricalPanelLink contentHolder) {
        super(CEEMenuTypes.ELECTRICAL_PANEL_LINK_MENU, id, inv, contentHolder);
    }

    public static ElectricalPanelLinkMenu create(int id, Inventory inv, ElectricalPanelLink contentHolder) {
        return new ElectricalPanelLinkMenu(id, inv, contentHolder);
    }

    @Override
    protected void addSlots() {
        addPlayerSlots(-45, 131);

        addSlot(new Slot(ghostInventory, 0, 24, 34));
        addSlot(new Slot(ghostInventory, 1, 24, 52));
    }

    @Override
    public int slots() {
        return 2;
    }
}
