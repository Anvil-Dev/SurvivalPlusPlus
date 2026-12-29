package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PortalShape.class)
public abstract class PortalShapeMixin {
    @Inject(method = "lambda$static$0", at = @At("RETURN"), cancellable = true)
    private static void survivalPlusPlus$cryingObsidianNetherPortal(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && SurvivalPlusPlusServerRules.cryingObsidianNetherPortal && state.is(Blocks.CRYING_OBSIDIAN)) {
            cir.setReturnValue(true);
        }
    }

    @ModifyConstant(
        method = {
            "calculateBottomLeft",
            "calculateWidth",
            "getDistanceUntilEdgeAboveFrame",
            "calculateHeight",
            "getDistanceUntilTop",
            "isValid"
        },
        constant = @Constant(intValue = 21)
    )
    private static int survivalPlusPlus$netherPortalMaxSize(int original) {
        return Math.max(3, SurvivalPlusPlusServerRules.netherPortalMaxSize);
    }
}
