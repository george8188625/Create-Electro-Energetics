package com.george_vi.electroenergetics.mixins;

import com.george_vi.electroenergetics.content.railway_electrification.sound_effects.ElectricTrainSounds;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.api.behaviour.EntityBehaviour;
import com.zurrtum.create.client.foundation.entity.behaviour.CarriageAudioBehaviour;
import com.zurrtum.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Электропоезд не должен «выпускать пар»: пока у поезда включён электрический звук, ванильный звук пара подавляется.
 * (В оригинале это CarriageSounds, в Create Fly звук поездов живёт в CarriageAudioBehaviour на клиенте.)
 */
@Mixin(CarriageAudioBehaviour.class)
public abstract class CarriageAudioBehaviourMixin extends EntityBehaviour<CarriageContraptionEntity> {
    protected CarriageAudioBehaviourMixin(CarriageContraptionEntity entity) {
        super(entity);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lcom/zurrtum/create/AllSoundEvents$SoundEntry;playAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;FFZ)V"))
    private void electroEnergetics$cancelSteam(AllSoundEvents.SoundEntry instance, Level world, Vec3 pos, float volume, float pitch, boolean fade, Operation<Void> original) {
        if (instance != AllSoundEvents.STEAM || ElectricTrainSounds.soundProperties.keySet().stream().noneMatch(p -> p.getFirst().equals(entity.getCarriage().train.id)))
            original.call(instance, world, pos, volume, pitch, fade);
    }
}
