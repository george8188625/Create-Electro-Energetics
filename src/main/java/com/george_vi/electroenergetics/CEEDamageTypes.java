package com.george_vi.electroenergetics;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class CEEDamageTypes {
    public static final ResourceKey<DamageType>
            ELECTROCUTION = key("electrocution"),
            HV_ELECTROCUTION = key("hv_electrocution");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, CreateElectroEnergetics.rl(name));
    }

}
