package com.george_vi.electroenergetics.compat;

import com.george_vi.electroenergetics.CEEBlocks;
import com.george_vi.electroenergetics.CEEItems;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLinkScreen;
import com.zurrtum.create.client.compat.jei.GhostIngredientHandler;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Интеграция с JEI (Fabric: entrypoint jei_mod_plugin). Подключается, только если JEI установлен. */
public class CEEJEI implements IModPlugin {

    public static final Identifier ID = CreateElectroEnergetics.rl("jei_plugin");

    @Override
    public @NotNull Identifier getPluginUid() {
        return ID;
    }

    @Override
    public void registerIngredientAliases(@NotNull IIngredientAliasRegistration registration) {
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.SF6_BREAKER.asStack(), "sf6");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.HV_SWITCH.asStack(), "hv switch");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.HV_CAPACITOR.asStack(), "hv capacitor");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.ALTERNATOR_ROTOR.asStack(), "generator");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.STATOR.asStack(), "generator");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.ALTERNATOR_BRUSHES.asStack(), "generator");
        registration.addAlias(VanillaTypes.ITEM_STACK, CEEBlocks.THREE_PHASE_ALTERNATOR_BRUSHES.asStack(), "generator");
    }

    /** Вкладка «Описание» у ключевых предметов: коротко, как этим пользоваться, плюс подсказка про 3D-гайд. */
    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        info(registration, CEEBlocks.CREATIVE_BATTERY.asStack(), "creative_battery");
        info(registration, CEEBlocks.BULB.asStack(), "bulb");
        info(registration, CEEBlocks.ACCUMULATOR.asStack(), "accumulator");
        info(registration, CEEBlocks.TRANSFORMER.asStack(), "transformer");
        info(registration, CEEBlocks.TRANSFORMER_CORE.asStack(), "transformer_core");
        info(registration, CEEBlocks.VOLTAGE_REGULATOR.asStack(), "voltage_regulator");
        info(registration, CEEBlocks.DIODE.asStack(), "diode");
        info(registration, CEEBlocks.RESISTOR.asStack(), "resistor");
        info(registration, CEEBlocks.VOLTMETER.asStack(), "voltmeter");
        info(registration, CEEBlocks.AMMETER.asStack(), "ammeter");
        info(registration, CEEBlocks.ENERGY_METER.asStack(), "energy_meter");
        info(registration, CEEBlocks.CURRENT_TRANSFORMER.asStack(), "current_transformer");
        info(registration, CEEBlocks.HV_SWITCH.asStack(), "hv_switch");
        info(registration, CEEBlocks.SF6_BREAKER.asStack(), "sf6_breaker");
        info(registration, CEEBlocks.ALTERNATOR_ROTOR.asStack(), "alternator_rotor");
        info(registration, CEEBlocks.STATOR.asStack(), "stator");
        info(registration, CEEBlocks.RAIL_CONTACT_SHOE.asStack(), "rail_contact_shoe");
        ItemStack spool = CEEItems.WIRE_SPOOL.asStack();
        registration.addItemStackInfo(spool, Component.translatable("electroenergetics.jei.info.wire_spool"), Component.translatable("electroenergetics.jei.info.ponder_hint"));
        ItemStack empty = CEEItems.EMPTY_SPOOL.asStack();
        registration.addItemStackInfo(empty, Component.translatable("electroenergetics.jei.info.empty_spool"), Component.translatable("electroenergetics.jei.info.ponder_hint"));
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String key) {
        registration.addItemStackInfo(stack,
                Component.translatable("electroenergetics.jei.info." + key),
                Component.translatable("electroenergetics.jei.info.ponder_hint"));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(ElectricalPanelLinkScreen.class, new GhostIngredientHandler());
    }
}
