package dev.anvilcraft.rg.survival.event.listener;

import dev.anvilcraft.rg.survival.SurvivalPlusPlus;
import dev.anvilcraft.rg.survival.SurvivalPlusPlusServerRules;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Pure-NeoForge event handlers for Creative & Movement QoL rules:
 * {@code creativeFlySpeed}, {@code creativeNoItemCooldown}, {@code creativeOpenContainerForcibly},
 * {@code safeFlight}, {@code fasterMovement}, {@code maxPlayerBlockInteractionRange},
 * and {@code maxPlayerEntityInteractionRange}.
 */
@EventBusSubscriber(modid = SurvivalPlusPlus.MOD_ID)
public class CreativeAndMovementListener {
    private static final Identifier FASTER_MOVEMENT_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "faster_movement");
    private static final Identifier BLOCK_RANGE_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "block_interaction_range");
    private static final Identifier ENTITY_RANGE_ID = Identifier.fromNamespaceAndPath(SurvivalPlusPlus.MOD_ID, "entity_interaction_range");
    private static final float VANILLA_FLY_SPEED = 0.05F;

    @SubscribeEvent
    public static void onPlayerTickPost(@NotNull PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // creativeFlySpeed
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.isCreative()) {
            float targetSpeed = (float) (VANILLA_FLY_SPEED * SurvivalPlusPlusServerRules.creativeFlySpeed);
            if (Math.abs(serverPlayer.getAbilities().getFlyingSpeed() - targetSpeed) > 1.0E-5F) {
                serverPlayer.getAbilities().setFlyingSpeed(targetSpeed);
                serverPlayer.onUpdateAbilities();
            }
        }

        // creativeNoItemCooldown
        if (SurvivalPlusPlusServerRules.creativeNoItemCooldown && player.isCreative()) {
            clearCooldown(player, player.getMainHandItem());
            clearCooldown(player, player.getOffhandItem());
        }

        // fasterMovement
        syncModifier(
            player.getAttribute(Attributes.MOVEMENT_SPEED),
            FASTER_MOVEMENT_ID,
            SurvivalPlusPlusServerRules.fasterMovement - 1.0,
            Math.abs(SurvivalPlusPlusServerRules.fasterMovement - 1.0) > 1.0E-5,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
        );

        // maxPlayerBlockInteractionRange
        double blockRange = SurvivalPlusPlusServerRules.maxPlayerBlockInteractionRange;
        AttributeInstance blockAttr = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        syncModifier(
            blockAttr,
            BLOCK_RANGE_ID,
            blockAttr != null ? blockRange - blockAttr.getBaseValue() : 0.0,
            blockRange >= 0.0,
            AttributeModifier.Operation.ADD_VALUE
        );

        // maxPlayerEntityInteractionRange
        double entityRange = SurvivalPlusPlusServerRules.maxPlayerEntityInteractionRange;
        AttributeInstance entityAttr = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        syncModifier(
            entityAttr,
            ENTITY_RANGE_ID,
            entityAttr != null ? entityRange - entityAttr.getBaseValue() : 0.0,
            entityRange >= 0.0,
            AttributeModifier.Operation.ADD_VALUE
        );
    }

    @SubscribeEvent
    public static void onRightClickItem(@NotNull PlayerInteractEvent.RightClickItem event) {
        if (SurvivalPlusPlusServerRules.creativeNoItemCooldown && event.getEntity().isCreative()) {
            clearCooldown(event.getEntity(), event.getItemStack());
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(@NotNull PlayerInteractEvent.RightClickBlock event) {
        if (!SurvivalPlusPlusServerRules.creativeOpenContainerForcibly) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        if (level.isClientSide() || !player.isCreative() || player.isSecondaryUseActive()) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock || state.getBlock() instanceof ShulkerBoxBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MenuProvider provider) {
                player.openMenu(provider);
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        } else if (state.getBlock() instanceof EnderChestBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof EnderChestBlockEntity enderChestBe) {
                var enderChest = player.getEnderChestInventory();
                enderChest.setActiveChest(enderChestBe);
                player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> SurvivalPlusPlusServerRules.largeEnderChest
                        ? ChestMenu.sixRows(id, inv, enderChest)
                        : ChestMenu.threeRows(id, inv, enderChest),
                    Component.translatable("container.enderchest")
                ));
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(@NotNull LivingIncomingDamageEvent event) {
        if (!SurvivalPlusPlusServerRules.safeFlight) {
            return;
        }
        if (event.getEntity() instanceof Player && event.getSource().is(DamageTypes.FLY_INTO_WALL)) {
            event.setCanceled(true);
        }
    }

    private static void clearCooldown(Player player, ItemStack stack) {
        if (!stack.isEmpty() && player.getCooldowns().isOnCooldown(stack)) {
            player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(stack));
        }
    }

    private static void syncModifier(
        AttributeInstance instance,
        Identifier id,
        double amount,
        boolean enabled,
        AttributeModifier.Operation operation
    ) {
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(id);
        if (!enabled) {
            if (existing != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (existing == null || Math.abs(existing.amount() - amount) > 1.0E-5 || existing.operation() != operation) {
            instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
