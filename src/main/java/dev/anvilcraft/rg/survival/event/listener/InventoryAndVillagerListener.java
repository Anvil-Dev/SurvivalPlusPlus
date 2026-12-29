package dev.anvilcraft.rg.survival.event.listener;

import dev.anvilcraft.rg.survival.SurvivalPlusPlus;
import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Pure-NeoForge event handlers for Inventory, Villager & Gear rules:
 * {@code flippinCactus}, {@code missingTools}, {@code infiniteTrades},
 * {@code stackableDiscounts}, {@code easyRefreshTrades}, {@code quickVillagerLevelUp},
 * {@code powerfulExpMending}, {@code itemAntiExplosion}, and {@code sneakToEditSign}.
 */
@EventBusSubscriber(modid = SurvivalPlusPlus.MOD_ID)
public class InventoryAndVillagerListener {

    @SubscribeEvent
    public static void onRightClickBlock(@NotNull PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        // flippinCactus
        if (SurvivalPlusPlusServerRules.flippinCactus && event.getItemStack().is(Items.CACTUS)) {
            BlockState rotated = flipOrRotate(state);
            if (rotated != null && !rotated.equals(state) && rotated.canSurvive(level, pos)) {
                if (!level.isClientSide()) {
                    level.setBlock(pos, rotated, 3);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                return;
            }
        }

        // sneakToEditSign
        if (SurvivalPlusPlusServerRules.sneakToEditSign
            && player.isSecondaryUseActive()
            && state.getBlock() instanceof SignBlock
            && level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            if (!level.isClientSide()) {
                sign.setAllowedPlayerEditor(player.getUUID());
                player.openTextEdit(sign, sign.getSlotPlayerIsFacing(player));
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private static boolean isUnsafeToRotate(BlockState state) {
        if (state.getBlock() instanceof BedBlock
            || state.getBlock() instanceof DoorBlock
            || state.getBlock() instanceof DoublePlantBlock
            || state.getBlock() instanceof PistonHeadBlock
            || state.getBlock() instanceof MovingPistonBlock) {
            return true;
        }
        if (state.hasProperty(BlockStateProperties.BED_PART)
            || state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return true;
        }
        if (state.getBlock() instanceof ChestBlock
            && state.hasProperty(BlockStateProperties.CHEST_TYPE)
            && state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE) {
            return true;
        }
        return state.getBlock() instanceof PistonBaseBlock
            && state.hasProperty(BlockStateProperties.EXTENDED)
            && state.getValue(BlockStateProperties.EXTENDED);
    }

    private static BlockState flipOrRotate(BlockState state) {
        if (isUnsafeToRotate(state)) {
            return null;
        }
        if (state.hasProperty(BlockStateProperties.FACING)) {
            Direction cur = state.getValue(BlockStateProperties.FACING);
            return state.setValue(BlockStateProperties.FACING, cur.getOpposite());
        }
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.rotate(Rotation.CLOCKWISE_90);
        }
        if (state.hasProperty(BlockStateProperties.SLAB_TYPE)) {
            SlabType type = state.getValue(BlockStateProperties.SLAB_TYPE);
            if (type == SlabType.TOP) return state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM);
            if (type == SlabType.BOTTOM) return state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP);
        }
        if (state.hasProperty(BlockStateProperties.HALF)) {
            Half half = state.getValue(BlockStateProperties.HALF);
            return state.setValue(BlockStateProperties.HALF, half == Half.TOP ? Half.BOTTOM : Half.TOP);
        }
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
            Direction.Axis next = switch (axis) {
                case X -> Direction.Axis.Y;
                case Y -> Direction.Axis.Z;
                case Z -> Direction.Axis.X;
            };
            return state.setValue(BlockStateProperties.AXIS, next);
        }
        if (state.hasProperty(BlockStateProperties.OPEN)) {
            return state.cycle(BlockStateProperties.OPEN);
        }
        return null;
    }

    @SubscribeEvent
    public static void onBreakSpeed(@NotNull PlayerEvent.BreakSpeed event) {
        if (!SurvivalPlusPlusServerRules.missingTools) {
            return;
        }
        ItemStack tool = event.getEntity().getMainHandItem();
        BlockState state = event.getState();
        if (tool.is(ItemTags.PICKAXES)) {
            if (state.getBlock() instanceof PistonBaseBlock
                || state.getBlock() instanceof PistonHeadBlock
                || state.getBlock() instanceof MovingPistonBlock
                || state.getBlock() instanceof net.minecraft.world.level.block.TransparentBlock
                || state.getBlock() instanceof net.minecraft.world.level.block.StainedGlassPaneBlock
                || state.is(Blocks.GLASS_PANE)
                || state.is(Blocks.GLOWSTONE)
                || state.is(Blocks.SEA_LANTERN)
                || state.is(Blocks.REDSTONE_LAMP)
                || state.is(Blocks.BEACON)) {
                event.setNewSpeed(Math.max(event.getNewSpeed(), event.getOriginalSpeed() * 4.0F));
            }
        } else if (tool.is(ItemTags.HOES)) {
            if (state.is(Blocks.SPONGE) || state.is(Blocks.WET_SPONGE) || state.is(BlockTags.LEAVES)) {
                event.setNewSpeed(Math.max(event.getNewSpeed(), event.getOriginalSpeed() * 4.0F));
            }
        }
    }

    @SubscribeEvent
    public static void onTradeWithVillager(@NotNull TradeWithVillagerEvent event) {
        if (SurvivalPlusPlusServerRules.infiniteTrades) {
            event.getMerchantOffer().resetUses();
        }
        if (SurvivalPlusPlusServerRules.quickVillagerLevelUp && event.getAbstractVillager() instanceof Villager villager) {
            VillagerData data = villager.getVillagerData();
            int level = data.level();
            if (level < 5) {
                int nextThreshold = VillagerData.getMaxXpPerLevel(level);
                if (villager.getVillagerXp() < nextThreshold) {
                    villager.setVillagerXp(nextThreshold);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingConversionPost(@NotNull LivingConversionEvent.Post event) {
        if (!SurvivalPlusPlusServerRules.stackableDiscounts) {
            return;
        }
        if (event.getOutcome() instanceof Villager villager && villager.level() instanceof ServerLevel serverLevel) {
            // Re-apply an extra curing gossip bonus to nearby players so curing discounts stack beyond vanilla cap
            for (Player player : serverLevel.players()) {
                if (player.distanceToSqr(villager) <= 64.0) {
                    villager.getGossips().add(player.getUUID(), net.minecraft.world.entity.ai.gossip.GossipType.MINOR_POSITIVE, 25);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(@NotNull PlayerInteractEvent.EntityInteract event) {
        if (!SurvivalPlusPlusServerRules.easyRefreshTrades) {
            return;
        }
        Player player = event.getEntity();
        if (player.level().isClientSide() || !player.isSecondaryUseActive()) {
            return;
        }
        if (event.getTarget() instanceof Villager villager && villager.getVillagerXp() == 0) {
            villager.setOffers(null);
            villager.level().playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_WORK_LIBRARIAN, SoundSource.NEUTRAL, 0.8F, 1.2F);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onPickupXp(@NotNull PlayerXpEvent.PickupXp event) {
        if (!SurvivalPlusPlusServerRules.powerfulExpMending) {
            return;
        }
        Player player = event.getEntity();
        ExperienceOrb orb = event.getOrb();
        int initialXp = orb.getValue();
        int xp = initialXp;
        if (xp <= 0) {
            return;
        }
        var enchRegistry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var mendingHolder = enchRegistry.get(Enchantments.MENDING);
        if (mendingHolder.isEmpty()) {
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize() && xp > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.isDamaged() && stack.getEnchantmentLevel(mendingHolder.get()) > 0) {
                int repair = Math.min(xp * 2, stack.getDamageValue());
                if (repair > 0) {
                    stack.setDamageValue(stack.getDamageValue() - repair);
                    xp -= (repair + 1) / 2;
                }
            }
        }
        if (xp != initialXp) {
            orb.setValue(Math.max(0, xp));
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(@NotNull ExplosionEvent.Detonate event) {
        if (!SurvivalPlusPlusServerRules.itemAntiExplosion) {
            return;
        }
        event.getAffectedEntities().removeIf(entity -> entity instanceof ItemEntity);
    }
}
