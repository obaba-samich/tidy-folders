package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.selftest.SelfTest;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Runs the self-test one step per client tick; does nothing unless -Dtidyfolders.selftest=true
@Mixin(Minecraft.class)
public abstract class SelfTestMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void tidyfolders$selfTest(CallbackInfo ci) {
        if (SelfTest.ENABLED) {
            SelfTest.tick((Minecraft) (Object) this);
        }
    }
}
