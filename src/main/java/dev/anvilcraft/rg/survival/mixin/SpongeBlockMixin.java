package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.world.level.block.SpongeBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(SpongeBlock.class)
public abstract class SpongeBlockMixin {
    @ModifyConstant(method = "removeWaterBreadthFirstSearch", constant = @Constant(intValue = 6))
    private int survivalPlusPlus$maxSpongeRange(int original) {
        return Math.max(0, SurvivalPlusPlusServerRules.maxSpongeRange - 1);
    }

    @ModifyConstant(method = "removeWaterBreadthFirstSearch", constant = @Constant(intValue = 65))
    private int survivalPlusPlus$maxSpongeSuck(int original) {
        return Math.max(1, SurvivalPlusPlusServerRules.maxSpongeSuck + 1);
    }
}
