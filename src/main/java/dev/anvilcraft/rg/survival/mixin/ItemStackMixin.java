package dev.anvilcraft.rg.survival.mixin;

import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void survivalPlusPlus$stackableShulkerBoxes(CallbackInfoReturnable<Integer> cir) {
        if (!SurvivalPlusPlusServerRules.stackableShulkerBoxes) {
            return;
        }
        if (this.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            ItemStack self = (ItemStack) (Object) this;
            ItemContainerContents contents = self.get(DataComponents.CONTAINER);
            if (contents == null || !contents.nonEmptyItems().iterator().hasNext()) {
                cir.setReturnValue(64);
            }
        }
    }
}
