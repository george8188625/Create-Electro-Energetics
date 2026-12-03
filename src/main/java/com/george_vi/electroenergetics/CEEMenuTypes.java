package com.george_vi.electroenergetics;

import com.george_vi.electroenergetics.content.electrical_panel.link.BiDirectionalLinkMenu;
import com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLink;
import com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLinkMenu;
import com.zurrtum.create.api.registry.CreateRegistries;
import com.zurrtum.create.foundation.gui.menu.MenuType;
import net.minecraft.core.Registry;

public class CEEMenuTypes {
    public static final MenuType<ElectricalPanelLink> ELECTRICAL_PANEL_LINK_MENU = register("electrical_panel_link", ElectricalPanelLinkMenu::new);
    public static final MenuType<ElectricalPanelLink> BIDIRECTIONAL_LINK_MENU = register("bidirectional_link", BiDirectionalLinkMenu::new);

    public static <T> MenuType<T> register(String name, MenuType<T> type) {
        return Registry.register(CreateRegistries.MENU_TYPE, CreateElectroEnergetics.rl(name), type);
    }

    public static void register() {
    }
}
