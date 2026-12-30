package dev.ragdoll.forge.mixin;

import dev.ragdoll.forge.body.BodyManager;
import dev.ragdoll.forge.compat.HundredYearsWar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "ydmsama.hundred_years_war.main.entity.entities.BaseCombatEntity", remap = false)
abstract class SoldierTargetMixin {
    // HYW 0.8.1 overrides maxUpStep(), bypassing the vanilla step-height attribute.
    // Only offer full steps while physics drives an active path. Keep its idle edge
    // guard and any larger commanded step height intact.
    @Inject(method = "maxUpStep", at = @At("RETURN"), cancellable = true, require = 0)
    private void activeragdoll$physicalStep(CallbackInfoReturnable<Float> result) {
        Mob soldier = (Mob) (Object) this;
        if (result.getReturnValueF() > 0 && result.getReturnValueF() < 1
                && BodyManager.usesPhysicalWalking(soldier) && !soldier.getNavigation().isDone()) {
            result.setReturnValue(1.0f);
        }
    }

    @Inject(method = "setHywTarget", at = @At("RETURN"), remap = false, require = 0)
    private void rememberAimTarget(LivingEntity target, CallbackInfo ci) {
        Mob soldier = (Mob)(Object)this;
        if (!soldier.level().isClientSide && target != null && HundredYearsWar.holdingGun(soldier))
            HundredYearsWar.rememberTarget(soldier, target);
    }
}
