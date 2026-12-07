// SPDX-FileCopyrightText: 2026 MC Warfare
// SPDX-License-Identifier: LGPL-3.0-only

package net.mcwarfare.ntmextras.mixin;

import com.hbm.entity.projectile.EntityThrowableNT;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * EntityThrowableNT.tick keeps the motion from the start of the tick in a local, calls onImpact, then moves by that local.
 * A projectile that sticks in onImpact (the artillery cargo shell) is put on the hit point and then still moved a whole
 * tick of flight on, under the block it hit. In 1.7.10 getStuck zeroes the motion the move reads, so it stays put.
 */
@Mixin(value = EntityThrowableNT.class, remap = false)
public abstract class ThrowableStuckMixin {
    @Shadow
    protected boolean inGround;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/hbm/entity/projectile/EntityThrowableNT;setPos(DDD)V"), require = 0)
    private void ntmextras$stayStuck(EntityThrowableNT self, double x, double y, double z, Operation<Void> original) {
        if (!inGround) {
            original.call(self, x, y, z);
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/hbm/entity/projectile/EntityThrowableNT;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"),
            require = 0)
    private void ntmextras$stayStuckMove(EntityThrowableNT self, MoverType type, Vec3 motion, Operation<Void> original) {
        if (!inGround) {
            original.call(self, type, motion);
        }
    }
}
