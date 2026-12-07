// SPDX-FileCopyrightText: 2026 MC Warfare
// SPDX-License-Identifier: LGPL-3.0-only

package net.mcwarfare.ntmextras.mixin;

import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.entity.projectile.EntityThrowableInterp;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * An entity on a throwable's path replaces the block hit, and an artillery shell ignores a hit on another shell. Shells
 * fired at one target land on one spot, so a later shell that meets a landed one ignores it, never sees the block and
 * flies on through the ground. A hit on another shell falls back to the block on the same step instead. A shell that
 * already went off or stuck is left alone, so an impact never runs twice.
 */
@Mixin(value = EntityArtilleryShell.class, remap = false)
public abstract class ArtilleryShellOnShellMixin extends EntityThrowableInterp {
    protected ArtilleryShellOnShellMixin(EntityType<? extends EntityThrowableInterp> type, Level level) {
        super(type, level);
    }

    @Inject(method = "onImpact", at = @At("HEAD"), cancellable = true, require = 0)
    private void ntmextras$blockBehindShell(HitResult mop, CallbackInfo ci) {
        if (this.level().isClientSide() || mop.getType() != HitResult.Type.ENTITY
                || !(((EntityHitResult) mop).getEntity() instanceof EntityArtilleryShell)) {
            return;
        }
        ci.cancel();
        if (this.isRemoved() || this.inGround) {
            return;
        }
        Vec3 from = this.position();
        BlockHitResult block = this.level().clip(new ClipContext(from, from.add(this.getDeltaMovement()),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (block.getType() != HitResult.Type.MISS) {
            EntityArtilleryShell self = (EntityArtilleryShell) (Object) this;
            self.getShell().onImpact(self, block);
        }
    }
}
