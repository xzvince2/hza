package com.hanz.hza.mixin;

import com.hanz.hza.config.HZAModConfig;
import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Zombie.class)
public abstract class ZombieMixin {

    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void hza$disableSunBurn(CallbackInfoReturnable<Boolean> cir) {
        if (!HZAModConfig.zombiesBurnInSunlight.get()) {
            cir.setReturnValue(false);
        }
    }
}