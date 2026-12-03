package com.george_vi.electroenergetics.mixins;

import com.george_vi.electroenergetics.foundation.CEEHoldInteractionHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @WrapOperation(method = "turnPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"),
            remap = false)
    private void electroenergetics$turnPlayer(LocalPlayer player, double x, double y, Operation<Void> original) {
        if (CEEHoldInteractionHandler.isInteracting()) {
            CEEHoldInteractionHandler.onPlayerMove(x, y);
            return;
        }
        original.call(player, x, y);
    }
}
