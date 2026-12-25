package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.EnderChestBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnderChestBlock.class)
public abstract class EnderChestBlockMixin {
    @Redirect(
        method = "lambda$useWithoutItem$0",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ChestMenu;threeRows(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;)Lnet/minecraft/world/inventory/ChestMenu;"
        )
    )
    private static ChestMenu survivalPlusPlus$openLargeEnderChest(int containerId, Inventory playerInventory, Container container) {
        return SurvivalPlusPlusServerRules.largeEnderChest
            ? ChestMenu.sixRows(containerId, playerInventory, container)
            : ChestMenu.threeRows(containerId, playerInventory, container);
    }
}
