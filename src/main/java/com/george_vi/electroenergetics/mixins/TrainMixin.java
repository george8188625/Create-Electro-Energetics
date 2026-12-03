package com.george_vi.electroenergetics.mixins;

import com.george_vi.electroenergetics.CEEElectricTrainSoundTypes;
import com.george_vi.electroenergetics.CEERegistries;
import com.george_vi.electroenergetics.content.railway_electrification.ElectricTrainData;
import com.george_vi.electroenergetics.content.railway_electrification.sound_effects.TrainSoundModifier;
import com.george_vi.electroenergetics.content.railway_electrification.sound_effects.sound_types.ElectricTrainSoundType;
import com.george_vi.electroenergetics.mixin_interfaces.ICEETrainExtension;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.zurrtum.create.content.trains.entity.Train;
import com.zurrtum.create.content.trains.graph.DimensionPalette;
import com.zurrtum.create.content.trains.graph.TrackGraph;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mixin(Train.class)
public class TrainMixin implements ICEETrainExtension {
    @Unique
    ElectricTrainSoundType electroenergetics$soundType;

    @Unique
    ElectricTrainData electroenergetics$electricTrainData = new ElectricTrainData();

    @Unique
    public Set<TrainSoundModifier> electroEnergetics$soundModifyingBlocks = new HashSet<>();

    @Override
    public ElectricTrainSoundType getSoundType() {
        return electroenergetics$soundType;
    }

    @Override
    public void setSoundType(ElectricTrainSoundType type) {
        electroenergetics$soundType = type;
    }

    @Override
    public Set<TrainSoundModifier> getSoundModifyingBlocks() {
        return electroEnergetics$soundModifyingBlocks;
    }

    @Override
    public ElectricTrainData getElectricTrainData() {
        return electroenergetics$electricTrainData;
    }

    @org.spongepowered.asm.mixin.injection.Inject(method = "write", at = @org.spongepowered.asm.mixin.injection.At("TAIL"))
    public void electroEnergetics$write(net.minecraft.world.level.storage.ValueOutput view, DimensionPalette dimensions, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        Identifier id = CEERegistries.ELECTRIC_TRAIN_SOUND_TYPE.getKey(electroenergetics$soundType);
        if (id != null)
            view.putString("CEETrainSoundType", id.toString());
        view.putInt("CEEAccumulators", electroenergetics$electricTrainData.accumulators);
        view.putDouble("CEEAccumulatorCharge", electroenergetics$electricTrainData.accumulatorCharge);
        view.putBoolean("CEECreativeSource", electroenergetics$electricTrainData.hasCreativeSource);
        view.putDouble("CEELastVoltage", electroenergetics$electricTrainData.lastVoltage);
    }

    @WrapMethod(method = "read")
    private static Train electroEnergetics$read(net.minecraft.world.level.storage.ValueInput tag, Map<UUID, TrackGraph> trackNetworks, DimensionPalette dimensions, Operation<Train> original) {
        Train originalTrain = original.call(tag, trackNetworks, dimensions);
        String id = tag.getStringOr("CEETrainSoundType", "");
        Identifier location = Identifier.tryParse(id);
        ElectricTrainSoundType soundType = null;
        if (location != null)
            soundType = CEERegistries.ELECTRIC_TRAIN_SOUND_TYPE.getValue(location);
        if (soundType == null)
            soundType = CEEElectricTrainSoundTypes.MODERN.get();
        ICEETrainExtension train = (ICEETrainExtension) originalTrain;
        train.setSoundType(soundType);
        ElectricTrainData electricTrainData = train.getElectricTrainData();
        electricTrainData.accumulators = tag.getIntOr("CEEAccumulators", 0);
        electricTrainData.accumulatorCharge = tag.getDoubleOr("CEEAccumulatorCharge", 0.0);
        electricTrainData.hasCreativeSource = tag.getBooleanOr("CEECreativeSource", false);
        electricTrainData.lastVoltage = tag.getDoubleOr("CEELastVoltage", 0.0);
        return originalTrain;
    }
}
