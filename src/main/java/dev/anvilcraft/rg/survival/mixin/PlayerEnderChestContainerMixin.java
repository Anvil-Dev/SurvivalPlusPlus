package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PlayerEnderChestContainer.class)
public abstract class PlayerEnderChestContainerMixin extends SimpleContainer {
    private PlayerEnderChestContainerMixin(int size) {
        super(size);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/SimpleContainer;<init>(I)V"), index = 0)
    private static int survivalPlusPlus$largeEnderChestSize(int originalSize) {
        return 54;
    }

    @Override
    public int getContainerSize() {
        return SurvivalPlusPlusServerRules.largeEnderChest ? 54 : 27;
    }
}
