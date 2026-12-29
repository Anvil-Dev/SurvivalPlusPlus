package dev.anvilcraft.rg.survival.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Unique;

public interface ILargeBarrel extends Container, ResourceHandler<ItemResource> {
    LevelAccessor rg$getLevel();

    BlockPos rg$getBlockPos();

    @Unique
    private @NotNull ResourceHandler<ItemResource> rg$delegateHandler() {
        LevelAccessor level = this.rg$getLevel();
        BlockPos pos = this.rg$getBlockPos();
        if (level != null && LargeBarrelUtil.isLargeBarrel(level, pos)) {
            BarrelBlockEntity first = LargeBarrelUtil.getFirstBarrel(level, pos);
            BarrelBlockEntity second = LargeBarrelUtil.getSecondBarrel(level, pos);
            if (first != null && second != null) {
                return new CombinedResourceHandler<>(
                    VanillaContainerWrapper.of(first),
                    VanillaContainerWrapper.of(second)
                );
            }
        }
        return VanillaContainerWrapper.of(this);
    }

    @Unique
    private void rg$markSlotContainerChanged(int index) {
        LevelAccessor level = this.rg$getLevel();
        BlockPos pos = this.rg$getBlockPos();
        if (level == null || !LargeBarrelUtil.isLargeBarrel(level, pos)) {
            this.setChanged();
            return;
        }
        if (index < this.getContainerSize()) {
            BarrelBlockEntity first = LargeBarrelUtil.getFirstBarrel(level, pos);
            if (first != null) first.setChanged();
        } else {
            BarrelBlockEntity second = LargeBarrelUtil.getSecondBarrel(level, pos);
            if (second != null) second.setChanged();
        }
    }

    default int getSlots() {
        int size = this.getContainerSize();
        if (this.rg$getLevel() != null && LargeBarrelUtil.isLargeBarrel(this.rg$getLevel(), this.rg$getBlockPos())) return size * 2;
        return size;
    }

    default @NotNull ItemStack getStackInSlot(int index) {
        if (this.rg$getLevel() == null || !LargeBarrelUtil.isLargeBarrel(this.rg$getLevel(), this.rg$getBlockPos())) {
            return this.getItem(index);
        }
        if (index < this.getContainerSize()) {
            return LargeBarrelUtil.getFirstBarrel(this.rg$getLevel(), this.rg$getBlockPos()).getItem(index);
        }
        return LargeBarrelUtil.getSecondBarrel(this.rg$getLevel(), this.rg$getBlockPos()).getItem(index - this.getContainerSize());
    }

    @Unique
    default void rg$setItem(int index, @NotNull ItemStack itemStack) {
        if (this.rg$getLevel() == null || !LargeBarrelUtil.isLargeBarrel(this.rg$getLevel(), this.rg$getBlockPos())) {
            this.setItem(index, itemStack);
            this.setChanged();
            return;
        }
        if (index < this.getContainerSize()) {
            BarrelBlockEntity first = LargeBarrelUtil.getFirstBarrel(this.rg$getLevel(), this.rg$getBlockPos());
            first.setItem(index, itemStack);
            first.setChanged();
        } else {
            BarrelBlockEntity second = LargeBarrelUtil.getSecondBarrel(this.rg$getLevel(), this.rg$getBlockPos());
            second.setItem(index - this.getContainerSize(), itemStack);
            second.setChanged();
        }
    }

    default @NotNull ItemStack insertItem(int index, @NotNull ItemStack itemStack, boolean simulate) {
        int slotLimit = this.getSlotLimit(index);
        ItemStack copy = itemStack.copy();
        if (!this.isItemValid(index, copy)) return copy;
        ItemStack stackInSlot = this.getStackInSlot(index);
        int count = stackInSlot.getCount();
        int insertedCount = Math.min(slotLimit, itemStack.getCount() + count);
        int inserted = insertedCount - count;
        copy.setCount(itemStack.getCount() - inserted);
        if (!simulate && inserted > 0) {
            if (stackInSlot.isEmpty()) {
                stackInSlot = itemStack.copy();
                stackInSlot.setCount(insertedCount);
                this.rg$setItem(index, stackInSlot);
            } else {
                stackInSlot.setCount(insertedCount);
                this.rg$markSlotContainerChanged(index);
            }
        }
        return copy;
    }

    default @NotNull ItemStack extractItem(int index, int count, boolean simulate) {
        ItemStack stackInSlot = this.getStackInSlot(index);
        ItemStack copy = stackInSlot.copy();
        int extractedCount = Math.min(stackInSlot.getCount(), count);
        copy.setCount(extractedCount);
        if (!simulate && extractedCount > 0) {
            int remaining = stackInSlot.getCount() - extractedCount;
            if (remaining <= 0) {
                this.rg$setItem(index, ItemStack.EMPTY);
            } else {
                stackInSlot.setCount(remaining);
                this.rg$markSlotContainerChanged(index);
            }
        }
        return copy;
    }

    default int getSlotLimit(int index) {
        ItemStack stackInSlot = this.getStackInSlot(index);
        return stackInSlot.isEmpty() ? this.getMaxStackSize() : this.getMaxStackSize(stackInSlot);
    }

    default boolean isItemValid(int index, @NotNull ItemStack itemStack) {
        ItemStack stackInSlot = this.getStackInSlot(index);
        if (stackInSlot.isEmpty()) return true;
        if (!ItemStack.isSameItemSameComponents(stackInSlot, itemStack)) return false;
        return stackInSlot.getCount() < this.getSlotLimit(index);
    }

    @Override
    default int size() {
        return this.rg$delegateHandler().size();
    }

    @Override
    default @NotNull ItemResource getResource(int index) {
        return this.rg$delegateHandler().getResource(index);
    }

    @Override
    default long getAmountAsLong(int index) {
        return this.rg$delegateHandler().getAmountAsLong(index);
    }

    @Override
    default long getCapacityAsLong(int index, @NotNull ItemResource resource) {
        return this.rg$delegateHandler().getCapacityAsLong(index, resource);
    }

    @Override
    default boolean isValid(int index, @NotNull ItemResource resource) {
        return this.rg$delegateHandler().isValid(index, resource);
    }

    @Override
    default int insert(int index, @NotNull ItemResource resource, int amount, @NotNull TransactionContext transaction) {
        return this.rg$delegateHandler().insert(index, resource, amount, transaction);
    }

    @Override
    default int extract(int index, @NotNull ItemResource resource, int amount, @NotNull TransactionContext transaction) {
        return this.rg$delegateHandler().extract(index, resource, amount, transaction);
    }
}
