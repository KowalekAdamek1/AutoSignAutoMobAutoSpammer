package pl.afk.lowfps.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.afk.lowfps.AfkMod;

@Mixin(FramerateLimitTracker.class)
public class FramerateMixin {
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void afklowfps$limit(CallbackInfoReturnable<Integer> cir) {
        if (AfkMod.shouldLimit()) {
            cir.setReturnValue(AfkMod.config.fps);
        }
    }
}
