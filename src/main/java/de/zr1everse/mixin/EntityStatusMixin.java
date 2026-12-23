package de.zr1everse.mixin;

import de.zr1everse.effect.EffectManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityStatusMixin {
    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void zr1everse$status(byte status, CallbackInfo ci) {
        EffectManager.onPlayerStatus((Entity) (Object) this, status);
    }
}
