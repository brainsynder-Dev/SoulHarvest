package org.bsdevelopment.soul_harvest.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.bsdevelopment.soul_harvest.utilities.fakeplayer.CustomFakePlayer;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class LivingEntityDeathLogMixin {
    @WrapWithCondition(method = "die", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"))
    private boolean soul_harvest$skipAltarDeathLog(Logger logger, String message, Object entity, Object deathMessage, @Local(argsOnly = true) DamageSource source) {
        return !(source.getEntity() instanceof CustomFakePlayer);
    }
}
