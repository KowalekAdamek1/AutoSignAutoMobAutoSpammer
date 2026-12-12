package pl.afk.lowfps.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import pl.afk.lowfps.AfkMod;

// Gra robi max 10 tickow na klatke, przy 1 FPS zwolnilaby o polowe
@Mixin(Minecraft.class)
public class TickCapMixin {
    @ModifyConstant(method = "runTick", constant = @Constant(intValue = 10), require = 0)
    private int afklowfps$moreTicks(int original) {
        return AfkMod.shouldLimit() ? 40 : original;
    }
}
