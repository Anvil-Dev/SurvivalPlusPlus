package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    @Inject(
        method = "getTotalCookTime(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void survivalPlusPlus$furnaceSmeltingTime(
        ServerLevel level,
        AbstractFurnaceBlockEntity blockEntity,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (SurvivalPlusPlusServerRules.furnaceSmeltingTimeController >= 1) {
            cir.setReturnValue(SurvivalPlusPlusServerRules.furnaceSmeltingTimeController);
        }
    }

    @Inject(
        method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void survivalPlusPlus$furnaceSmeltingTimeByRecipe(
        RecipeHolder<? extends AbstractCookingRecipe> recipe,
        AbstractFurnaceBlockEntity blockEntity,
        CallbackInfoReturnable<Integer> cir
    ) {
        if (SurvivalPlusPlusServerRules.furnaceSmeltingTimeController >= 1) {
            cir.setReturnValue(SurvivalPlusPlusServerRules.furnaceSmeltingTimeController);
        }
    }
}
