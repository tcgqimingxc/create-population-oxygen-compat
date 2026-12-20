package dev.oxygenpopul.mixin;

import dev.oxygenpopul.MekanismOxidizerSupport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        targets = "dev.propulsionteam.propulsionsimulated.content.thruster.thruster.ThrusterBlockEntity",
        remap = false
)
public abstract class ThrusterBlockEntityMixin {
    @Inject(method = "addBehaviours", at = @At("TAIL"), remap = false)
    private void oxygenpopul$allowMekanismOxygen(CallbackInfo ci) {
        MekanismOxidizerSupport.installOxidizerValidator(this);
    }
}

