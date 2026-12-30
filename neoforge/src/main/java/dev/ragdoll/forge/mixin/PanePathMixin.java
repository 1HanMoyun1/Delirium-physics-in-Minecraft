package dev.ragdoll.forge.mixin;

import dev.ragdoll.forge.body.BodyManager;
import dev.ragdoll.nm.NmSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
abstract class PanePathMixin {
    @Inject(method = "getPathTypeOfMob", at = @At("RETURN"), cancellable = true)
    private void avoidPaneTop(PathfindingContext level, int x, int y, int z, Mob mob,
                              CallbackInfoReturnable<PathType> result) {
        if (result.getReturnValue() == PathType.WALKABLE && NmSystem.ready()
                && level.getBlockState(new BlockPos(x, y - 1, z)).is(Tags.Blocks.GLASS_PANES)
                && BodyManager.isHost(mob) && !BodyManager.isAnimatedHost(mob)) {
            result.setReturnValue(PathType.FENCE);
        }
    }
}
